package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.ChemicalHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Matter Condenser destroys what it is given. Radioactive chemicals must never just vanish (Mekanism makes them
 * pollute instead), so it refuses them, as Applied Mekanistics did.
 */
@Mixin(targets = "appeng.blockentity.misc.CondenserMEStorage")
public abstract class CondenserMEStorageMixin {
    @Inject(method = "insert", at = @At("HEAD"), cancellable = true)
    private void refuseRadioactive(
            AEKey what, long amount, Actionable mode, IActionSource source, CallbackInfoReturnable<Long> cir) {
        if (ChemicalHooks.isRadioactive(what)) {
            cir.setReturnValue(0L);
        }
    }
}
