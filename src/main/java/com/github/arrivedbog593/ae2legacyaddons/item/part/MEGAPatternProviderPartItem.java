package com.github.arrivedbog593.ae2legacyaddons.item.part;

import appeng.items.parts.PartItem;
import com.github.arrivedbog593.ae2legacyaddons.block.MEGAPatternProviderBlockItem;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Consumer;

public class MEGAPatternProviderPartItem extends PartItem<MEGAPatternProviderPart> {
    public MEGAPatternProviderPartItem(Properties properties) {
        super(properties, MEGAPatternProviderPart.class, MEGAPatternProviderPart::new);
    }

    @ParametersAreNonnullByDefault
    @Override
    @SuppressWarnings("deprecation") // Item#appendHoverText: deprecated in 26.1 with no replacement; AE2 overrides it too
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        lines.accept(MEGATranslations.ProcessingOnly.text().withStyle(MEGAPatternProviderBlockItem.NOTICE));
    }
}
