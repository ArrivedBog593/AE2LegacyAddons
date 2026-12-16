package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.menu.AEBaseMenu;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogicHost;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shows the upgrade slots {@link AdvPatternProviderPartMixin} and {@link AdvPatternProviderEntityMixin} give
 * AdvancedAE's pattern providers, beside Applied Flux's. Pseudo: skipped without AdvancedAE.
 */
@Pseudo
@Mixin(AdvPatternProviderMenu.class)
public abstract class AdvPatternProviderMenuMixin extends AEBaseMenu {
    public AdvPatternProviderMenuMixin(MenuType<?> menuType, int id, Inventory playerInventory, Object host) {
        super(menuType, id, playerInventory, host);
    }

    // The constructor taking the menu type: the other one calls it.
    @Inject(
            method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;"
                    + "Lnet/pedroksl/advanced_ae/common/logic/AdvPatternProviderLogicHost;)V",
            at = @At("RETURN"))
    private void ae2legacyaddons$addUpgradeSlots(MenuType<? extends AdvPatternProviderMenu> menuType, int id,
            Inventory playerInventory, AdvPatternProviderLogicHost host, CallbackInfo ci) {
        if (host instanceof PatternProviderUpgradesHost upgradesHost) {
            setupUpgrades(upgradesHost.ae2legacyaddons$getProviderUpgrades());
        }
    }
}
