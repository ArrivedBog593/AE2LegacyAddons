package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.upgrades.MachineUpgradesChanged;
import com.github.arrivedbog593.ae2legacyaddons.misc.LinkedUpgradeInventory;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Lets others tell an AE2 machine upgrade inventory's machine that its cards changed
 * ({@link LinkedUpgradeInventory#ae2legacyaddons$notifyChanged()}): a card put into our slot of a pattern provider
 * must wake Applied Flux's induction card up as one put into its own slot does. The class is package-private, hence
 * the name. Its superclass gets {@link LinkedUpgradeInventory} from {@link UpgradeInventoryMixin}; this overrides the
 * interface's default.
 */
@Mixin(targets = "appeng.api.upgrades.MachineUpgradeInventory")
public abstract class MachineUpgradeInventoryMixin implements LinkedUpgradeInventory {
    @Shadow
    @Final
    private @Nullable MachineUpgradesChanged changeCallback;

    @Override
    public void ae2legacyaddons$notifyChanged() {
        if (changeCallback != null) {
            changeCallback.onUpgradesChanged();
        }
    }
}
