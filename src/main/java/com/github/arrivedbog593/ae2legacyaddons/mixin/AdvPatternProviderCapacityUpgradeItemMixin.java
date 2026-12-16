package com.github.arrivedbog593.ae2legacyaddons.mixin;

import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.MEGAAdvancedUpgrades;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.pedroksl.advanced_ae.common.items.AdvPatternProviderCapacityUpgradeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

/**
 * AdvancedAE's capacity upgrade also upgrades our MEGA providers ({@link MEGAAdvancedUpgrades#CAPACITY}), and says so in its
 * tooltip. Pseudo: skipped without AdvancedAE.
 */
@Pseudo
@Mixin(AdvPatternProviderCapacityUpgradeItem.class)
public abstract class AdvPatternProviderCapacityUpgradeItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void ae2legacyaddons$upgradeMega(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        var result = MEGAAdvancedUpgrades.CAPACITY.useOn(context);
        if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "appendHoverText", at = @At("TAIL"))
    private void ae2legacyaddons$megaLines(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag,
            CallbackInfo ci) {
        lines.accept(MEGATranslations.UpgradeAlsoMega.text().withStyle(ChatFormatting.GRAY));
        MEGAAdvancedUpgrades.CAPACITY.lines().forEach(lines);
    }
}
