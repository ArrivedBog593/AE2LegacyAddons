package com.github.arrivedbog593.ae2legacyaddons.mixin.client;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.ProviderUpgradesPanel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.pedroksl.advanced_ae.client.gui.SmallAdvPatternProviderScreen;
import net.pedroksl.advanced_ae.gui.advpatternprovider.SmallAdvPatternProviderMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws the upgrade panel for the slots {@link com.github.arrivedbog593.ae2legacyaddons.mixin.AdvPatternProviderMenuMixin}
 * adds to AdvancedAE's small pattern provider screen (see {@link ProviderUpgradesPanel}). Pseudo: skipped without
 * AdvancedAE.
 */
@Pseudo
@Mixin(SmallAdvPatternProviderScreen.class)
public abstract class SmallAdvPatternProviderScreenMixin extends AEBaseScreen<SmallAdvPatternProviderMenu> {
    public SmallAdvPatternProviderScreenMixin(SmallAdvPatternProviderMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ae2legacyaddons$addUpgradesPanel(SmallAdvPatternProviderMenu menu, Inventory playerInventory, Component title,
            ScreenStyle style, CallbackInfo ci) {
        ProviderUpgradesPanel.addTo(widgets, menu);
    }
}
