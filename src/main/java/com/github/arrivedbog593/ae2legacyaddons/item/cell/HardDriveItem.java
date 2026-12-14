package com.github.arrivedbog593.ae2legacyaddons.item.cell;

import appeng.api.config.FuzzyMode;
import appeng.api.ids.AEComponents;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.ICellWorkbenchItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.core.localization.PlayerMessages;
import appeng.hooks.AEToolItem;
import appeng.items.AEBaseItem;
import appeng.items.contents.CellConfig;
import appeng.items.storage.StorageTier;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.util.ConfigInventory;
import appeng.util.InteractionUtil;
import appeng.util.Platform;
import com.github.arrivedbog593.ae2legacyaddons.storage.HardDriveCellHandler;
import com.github.arrivedbog593.ae2legacyaddons.storage.HardDriveStorage;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * A Hard Drive: a storage cell that keeps its contents in the world ({@link HardDriveStorage}) instead of on the
 * item, with no limit of types. Its capacity is the tier's size counted in units (items, buckets...): a 1K drive
 * holds 1,000 of them, whatever they are.
 */
public class HardDriveItem extends AEBaseItem implements ICellWorkbenchItem, AEToolItem {
    private final AEKeyType keyType;
    private final StorageTier tier;

    public HardDriveItem(Properties properties, AEKeyType keyType, StorageTier tier) {
        super(properties.stacksTo(1).fireResistant());
        this.keyType = keyType;
        this.tier = tier;
    }

    public AEKeyType getKeyType() {
        return keyType;
    }

    /** Whether the drive refuses a key of its type: none by default, radioactive chemicals in chemical drives. */
    public boolean isBlackListed(AEKey what) {
        return false;
    }

    public StorageTier getTier() {
        return tier;
    }

    /**
     * The most the drive holds, in AE2 amounts (mB for fluids): the tier's nominal size in units, as AE2 Things and
     * AE2 MEGA Things counted it (a 1K drive holds 1,000 items or buckets, a 1M drive 1,000,000). Less than a regular
     * cell of the same tier holds of one type: the drive's point is having no limit of types.
     */
    public long getCapacity() {
        return getCapacityUnits(tier) * keyType.getAmountPerUnit();
    }

    // From the tier's name ("1k", "256m") rather than its bytes, which count in powers of 2.
    private static long getCapacityUnits(StorageTier tier) {
        var name = tier.namePrefix().toLowerCase(Locale.ROOT);
        var size = Long.parseLong(name.substring(0, name.length() - 1));
        return switch (name.charAt(name.length() - 1)) {
            case 'k' -> size * 1_000L;
            case 'm' -> size * 1_000_000L;
            default -> throw new IllegalArgumentException("Unknown storage tier size: " + tier.namePrefix());
        };
    }

    public double getIdleDrain() {
        return tier.idleDrain();
    }

    @Override
    public IUpgradeInventory getUpgrades(ItemStack stack) {
        // Inverter and void cards, plus the fuzzy card for the key types that support it.
        return UpgradeInventories.forItem(stack, keyType.supportsFuzzyRangeSearch() ? 3 : 2);
    }

    @Override
    public ConfigInventory getConfigInventory(ItemStack stack) {
        return CellConfig.create(Set.of(keyType), stack);
    }

    @Override
    public FuzzyMode getFuzzyMode(ItemStack stack) {
        return stack.getOrDefault(AEComponents.STORAGE_CELL_FUZZY_MODE, FuzzyMode.IGNORE_ALL);
    }

    @Override
    public void setFuzzyMode(ItemStack stack, FuzzyMode mode) {
        stack.set(AEComponents.STORAGE_CELL_FUZZY_MODE, mode);
    }

    @SuppressWarnings("deprecation") // Item#appendHoverText: deprecated in 26.1 with no replacement; AE2 overrides it too
    @Override
    public void appendHoverText(
            @NonNull ItemStack stack,
            @NonNull TooltipContext context,
            @NonNull TooltipDisplay display,
            @NonNull Consumer<Component> lines,
            @NonNull TooltipFlag flag) {
        if (Platform.isClient()) {
            HardDriveCellHandler.INSTANCE.addTooltip(stack, lines, flag);
        }
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            disassemble(player.getItemInHand(hand), serverLevel, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public @NonNull InteractionResult onItemUseFirst(@NonNull ItemStack stack, UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel
                && context.getPlayer() != null
                && disassemble(stack, serverLevel, context.getPlayer())) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    /**
     * Shift-use takes an empty drive apart, as with AE2's cells: the parts come from its disassembly recipe, plus any
     * installed upgrades.
     */
    private boolean disassemble(ItemStack stack, ServerLevel level, Player player) {
        if (!InteractionUtil.isInAlternateUseMode(player)) {
            return false;
        }

        var parts = StorageCellDisassemblyRecipe.getDisassemblyResult(level, stack.getItem());
        if (parts.isEmpty()) {
            return false;
        }

        var inventory = player.getInventory();
        if (inventory.getSelectedItem() != stack) {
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
}
