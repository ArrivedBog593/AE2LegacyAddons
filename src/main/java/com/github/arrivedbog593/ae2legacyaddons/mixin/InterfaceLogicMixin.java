package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.networking.IManagedGridNode;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.upgrades.Upgrades;
import appeng.helpers.InterfaceLogic;
import appeng.helpers.InterfaceLogicHost;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives every interface (AE2's, MEGA's, ExtendedAE's and ours, parts and blocks) as many upgrade slots as the cards it
 * takes, so that none costs another's place: AE2's has one slot for its crafting and fuzzy cards, Applied Flux makes it
 * two for its induction card, and the parts take the Soul Card too. Applied Flux replaces the inventory at the end of
 * the constructor; a higher priority than its mixins' (1000) runs this after it, and it only ever adds slots.
 */
@Mixin(value = InterfaceLogic.class, priority = 1100)
public abstract class InterfaceLogicMixin {
    @Shadow
    @Final
    @Mutable
    private IUpgradeInventory upgrades;

    @Shadow
    private void onUpgradesChanged() {}

    @Inject(
            method = "<init>(Lappeng/api/networking/IManagedGridNode;Lappeng/helpers/InterfaceLogicHost;"
                    + "Lnet/minecraft/world/item/Item;I)V",
            at = @At("TAIL"))
    private void ae2legacyaddons$slotPerCard(
            IManagedGridNode gridNode, InterfaceLogicHost host, Item is, int slots, CallbackInfo ci) {
        var cards = ae2legacyaddons$cardsFor(is);
        if (cards > upgrades.size()) {
            upgrades = UpgradeInventories.forMachine(is, cards, this::onUpgradesChanged);
        }
    }

    // How many cards the machine takes in all, each as many times as it may be installed.
    @Unique
    private static int ae2legacyaddons$cardsFor(Item machine) {
        synchronized (Upgrades.class) {
            var cards = 0;
            for (var card : UpgradesAccessor.ae2legacyaddons$getAssociations().keySet()) {
                cards += Upgrades.getMaxInstallable(card, machine);
            }
            return cards;
        }
    }
}
