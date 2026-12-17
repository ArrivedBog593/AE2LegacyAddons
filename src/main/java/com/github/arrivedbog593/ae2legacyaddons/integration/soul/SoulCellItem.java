package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.config.FuzzyMode;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ICellWorkbenchItem;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.core.AEConfig;
import appeng.core.localization.PlayerMessages;
import appeng.core.localization.Tooltips;
import appeng.items.AEBaseItem;
import appeng.items.contents.CellConfig;
import appeng.items.storage.StorageCellTooltipComponent;
import appeng.items.storage.StorageTier;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.util.ConfigInventory;
import appeng.util.InteractionUtil;
import com.buuz135.soulplied_energistics.applied.SoulAEKeyType;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * A soul storage cell: Applied Soul's 1k-256k cells and MEGA's 1M-256M ones. It holds only souls, ten per byte of its
 * tier (a 1k cell holds 10,240), as Applied Soul's did. Adapted from Applied Soul's {@code SoulCellItem} (MIT,
 * Y_Xiao233).
 */
public class SoulCellItem extends AEBaseItem implements ICellWorkbenchItem {
    public static final Handler HANDLER = new Handler();

    private final StorageTier tier;

    public SoulCellItem(Properties properties, StorageTier tier) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public StorageTier getTier() {
        return tier;
    }

    /**
     * Souls in a byte of the cell. Soulplied's key type counts one soul a byte, which would show a 1k cell as 10,240
     * bytes; the cell counts its own bytes instead, so it shows its tier's.
     */
    public static final int SOULS_PER_BYTE = 10;

    /** The most souls the cell holds. */
    public long getCapacity() {
        return SOULS_PER_BYTE * (long) tier.bytes();
    }

    @Override
    public IUpgradeInventory getUpgrades(ItemStack stack) {
        return UpgradeInventories.forItem(stack, 1);
    }

    // One kind of soul: nothing to partition, but the Cell Workbench needs a config to install the void card.
    @Override
    public ConfigInventory getConfigInventory(ItemStack stack) {
        return CellConfig.create(Set.of(SoulAEKeyType.TYPE), stack, 1);
    }

    // Never null: the Cell Workbench menu syncs it to the client (see BulkCellItem).
    @Override
    public FuzzyMode getFuzzyMode(ItemStack stack) {
        return FuzzyMode.IGNORE_ALL;
    }

    @Override
    public void setFuzzyMode(ItemStack stack, FuzzyMode mode) {}

    @Override
    @SuppressWarnings("deprecation") // Item#appendHoverText: deprecated in 26.1 with no replacement; AE2 overrides it too
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        var inv = HANDLER.getCellInventory(stack, null);
        if (inv != null) {
            lines.accept(Tooltips.bytesUsed(inv.getUsedBytes(), inv.getTotalBytes()));
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        var inv = HANDLER.getCellInventory(stack, null);
        if (inv == null) {
            return Optional.empty();
        }

        var upgrades = new ArrayList<ItemStack>();
        if (AEConfig.instance().isTooltipShowCellUpgrades()) {
            getUpgrades(stack).forEach(upgrades::add);
        }
        List<GenericStack> content = AEConfig.instance().isTooltipShowCellContent() && inv.getSouls() > 0
                ? List.of(new GenericStack(SoulKey.INSTANCE, inv.getSouls()))
                : List.of();
        return Optional.of(new StorageCellTooltipComponent(upgrades, content, false, true));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            disassemble(player.getItemInHand(hand), serverLevel, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel
                && context.getPlayer() != null
                && disassemble(stack, serverLevel, context.getPlayer())) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    // Shift-use takes an empty cell apart, as with AE2's cells (see HardDriveItem).
    private boolean disassemble(ItemStack stack, ServerLevel level, Player player) {
        if (!InteractionUtil.isInAlternateUseMode(player)) {
            return false;
        }

        var parts = StorageCellDisassemblyRecipe.getDisassemblyResult(level, stack.getItem());
        var inventory = player.getInventory();
        if (parts.isEmpty() || inventory.getSelectedItem() != stack) {
            return false;
        }

        var cell = StorageCells.getCellInventory(stack, null);
        if (cell != null && !cell.getAvailableStacks().isEmpty()) {
            player.sendOverlayMessage(PlayerMessages.OnlyEmptyCellsCanBeDisassembled.text());
            return false;
        }

        inventory.setItem(inventory.getSelectedSlot(), ItemStack.EMPTY);
        for (var part : parts) {
            inventory.placeItemBackInInventory(part.copy());
        }
        getUpgrades(stack).forEach(inventory::placeItemBackInInventory);
        return true;
    }

    public static final class Handler implements ICellHandler {
        private Handler() {}

        @Override
        public boolean isCell(ItemStack stack) {
            return stack.getItem() instanceof SoulCellItem;
        }

        @Override
        public @Nullable SoulCellInventory getCellInventory(ItemStack stack, @Nullable ISaveProvider host) {
            return stack.getItem() instanceof SoulCellItem cell ? new SoulCellInventory(cell, stack, host) : null;
        }
    }
}
