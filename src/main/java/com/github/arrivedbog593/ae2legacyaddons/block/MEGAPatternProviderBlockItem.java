package com.github.arrivedbog593.ae2legacyaddons.block;

import appeng.block.AEBaseBlockItem;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class MEGAPatternProviderBlockItem extends AEBaseBlockItem {
    public static final Style NOTICE = Style.EMPTY.withColor(0xffde7d).withItalic(true);

    public MEGAPatternProviderBlockItem(Block id, Properties props) {
        super(id, props);
    }

    @Override
    public void addCheckedInformation(
            ItemStack stack, TooltipContext context, Consumer<Component> lines, TooltipFlag advTooltips) {
        lines.accept(MEGATranslations.ProcessingOnly.text().withStyle(NOTICE));
    }
}
