package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.stacks.AEKey;
import appeng.me.storage.MEInventoryHandler;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.ChemicalHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A Void Card destroys whatever its full cell cannot take. Radioactive chemicals must never just vanish (Mekanism makes
 * them pollute instead), so the card leaves them alone, as Applied Mekanistics did.
 */
@Mixin(MEInventoryHandler.class)
public abstract class MEInventoryHandlerMixin {
    @ModifyExpressionValue(
            method = "insert",
            at = @At(
                    value = "FIELD",
                    target = "Lappeng/me/storage/MEInventoryHandler;voidOverflow:Z",
                    opcode = Opcodes.GETFIELD))
    private boolean keepRadioactive(boolean voidOverflow, AEKey what) {
        return voidOverflow && !ChemicalHooks.isRadioactive(what);
    }
}
