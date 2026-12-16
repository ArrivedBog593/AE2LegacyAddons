package com.github.arrivedbog593.ae2legacyaddons.item;

import appeng.core.localization.GuiText;
import appeng.items.AEBaseItem;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

import javax.annotation.ParametersAreNonnullByDefault;

import java.util.Map;
import java.util.function.Consumer;

/** An upgrade item: a {@link MachineUpgrade}, spent on use. */
public class MachineUpgradeItem extends AEBaseItem {
    /** Up to this many machines are listed in the tooltip as they are; more only while Shift is held. */
    private static final int LISTED_WITHOUT_SHIFT = 3;

    private final MachineUpgrade upgrade;

    /**
     * @param blocks the blocks it upgrades, by id, to the block each becomes, in the order the tooltip lists them
     * @param parts  the part items it upgrades, by id, to the part item each becomes
     */
    public MachineUpgradeItem(Properties properties, Map<Identifier, Identifier> blocks, Map<Identifier, Identifier> parts) {
        super(properties);
        this.upgrade = new MachineUpgrade(blocks, parts);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return upgrade.useOn(context);
    }

    @ParametersAreNonnullByDefault
    @SuppressWarnings("deprecation") // No replacement in 26.1; AE2 uses it too
    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(MEGATranslations.UpgradeHint.text().withStyle(ChatFormatting.GRAY));
        var upgrades = upgrade.lines();
        if (upgrades.size() <= LISTED_WITHOUT_SHIFT || flag.hasShiftDown()) {
            lines.accept(MEGATranslations.UpgradeTitle.text().withStyle(ChatFormatting.GRAY));
            upgrades.forEach(lines);
        } else {
            lines.accept(MEGATranslations.UpgradeCount.text(upgrades.size()).withStyle(ChatFormatting.GRAY));
            lines.accept(GuiText.PressShiftForFullList.text().withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
