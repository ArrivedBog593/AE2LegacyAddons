package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.upgrades.IUpgradeInventory;
import com.github.arrivedbog593.ae2legacyaddons.misc.LinkedUpgradeInventory;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets an AE2 upgrade inventory count another's cards as its own ({@link LinkedUpgradeInventory}): Applied Flux's slot
 * in a pattern provider counts ours, so its induction card works in either (see
 * {@link com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades}). The class is package-private, hence
 * the name.
 */
@Mixin(targets = "appeng.api.upgrades.UpgradeInventory")
public abstract class UpgradeInventoryMixin implements LinkedUpgradeInventory {
    @Unique
    private @Nullable IUpgradeInventory ae2legacyaddons$partner;

    @Override
    public void ae2legacyaddons$setPartner(IUpgradeInventory partner) {
        ae2legacyaddons$partner = partner;
    }

    @Inject(method = "getInstalledUpgrades", at = @At("RETURN"), cancellable = true)
    private void ae2legacyaddons$countPartner(ItemLike upgradeCard, CallbackInfoReturnable<Integer> cir) {
        if (ae2legacyaddons$partner != null) {
            cir.setReturnValue(cir.getReturnValue() + ae2legacyaddons$partner.getInstalledUpgrades(upgradeCard));
        }
    }
}
