package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.items.materials.UpgradeCardItem;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulTexts;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * The Soul Card: in a part (import or export bus, interface, pattern provider), it accelerates the block the part faces
 * with souls from the network, as 1 to 6 Soul Surges on that block would, and pays as many surges' souls (see
 * {@link SoulCardService}). The multiplier is the card's own: right-click it in hand to raise it, sneak to lower it.
 * Our own take on ME Soul Card's idea (yrley): none of its code.
 */
public class SoulCardItem extends UpgradeCardItem {
    public static final int MAX_MULTIPLIER = 6;

    public SoulCardItem(Properties properties) {
        super(properties);
    }

    public static int getMultiplier(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(MEGAComponents.SOUL_CARD_MULTIPLIER, 1), 1, MAX_MULTIPLIER);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            var step = player.isShiftKeyDown() ? -1 : 1;
            var multiplier = Math.floorMod(getMultiplier(stack) - 1 + step, MAX_MULTIPLIER) + 1;
            stack.set(MEGAComponents.SOUL_CARD_MULTIPLIER, multiplier);
            player.sendOverlayMessage(
                    AppSoulTexts.SoulCardMultiplier.text(multiplier).withStyle(ChatFormatting.GREEN));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(AppSoulTexts.SoulCardMultiplier.text(getMultiplier(stack)).withStyle(ChatFormatting.GOLD));
        lines.accept(AppSoulTexts.SoulCardHint.text().withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, lines, flag);
    }
}
