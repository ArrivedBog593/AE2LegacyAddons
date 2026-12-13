package com.github.arrivedbog593.ae2legacyaddons.storage;

import appeng.api.config.IncludeExclude;
import appeng.api.stacks.AmountFormat;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.core.localization.GuiText;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDriveTexts;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDrives;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.HardDriveItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Lets AE2 treat Hard Drives as storage cells (registered in {@link HardDrives#commonSetup}). */
public final class HardDriveCellHandler implements ICellHandler {
    public static final HardDriveCellHandler INSTANCE = new HardDriveCellHandler();

    private HardDriveCellHandler() {}

    @Override
    public boolean isCell(ItemStack stack) {
        return stack.getItem() instanceof HardDriveItem;
    }

    @Nullable
    @Override
    public HardDriveInventory getCellInventory(ItemStack stack, @Nullable ISaveProvider host) {
        if (!(stack.getItem() instanceof HardDriveItem drive)) {
            return null;
        }
        return new HardDriveInventory(drive, stack, host, HardDriveStorage.getIfOnServerThread());
    }

    public void addTooltip(ItemStack stack, Consumer<Component> lines, TooltipFlag flag) {
        if (!(stack.getItem() instanceof HardDriveItem drive)) {
            return;
        }

        // Without a storage: only what the item itself carries, which is all a client has.
        var inventory = new HardDriveInventory(drive, stack, null, null);
        var keyType = drive.getKeyType();

        lines.accept(HardDriveTexts.NoTypeLimit.text().withStyle(ChatFormatting.GRAY));
        lines.accept(HardDriveTexts.Stored.text(
                        Component.literal(keyType.formatAmount(inventory.getStoredAmount(), AmountFormat.FULL))
                                .withStyle(ChatFormatting.AQUA),
                        Component.literal(keyType.formatAmount(inventory.getCapacity(), AmountFormat.FULL))
                                .withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY));

        if (inventory.isPartitioned()) {
            var list = inventory.getPartitionListMode() == IncludeExclude.WHITELIST ? GuiText.Included : GuiText.Excluded;
            var match = inventory.isFuzzy() ? GuiText.Fuzzy : GuiText.Precise;
            lines.accept(GuiText.Partitioned.withSuffix(" - ")
                    .append(list.text())
                    .append(" ")
                    .append(match.text())
                    .withStyle(ChatFormatting.GRAY));
        }

        var id = inventory.getDriveId();
        if (id != null && flag.isAdvanced()) {
            lines.accept(HardDriveTexts.DriveId.text(id.toString()).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
