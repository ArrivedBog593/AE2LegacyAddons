package com.github.arrivedbog593.ae2legacyaddons.mixin.client;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.implementations.PatternProviderScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.implementations.PatternProviderMenu;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.ProviderUpgradesPanel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws the upgrade panel for the slots {@link com.github.arrivedbog593.ae2legacyaddons.mixin.PatternProviderMenuMixin}
 * adds (see {@link ProviderUpgradesPanel}).
 */
@Mixin(PatternProviderScreen.class)
public abstract class PatternProviderScreenMixin<C extends PatternProviderMenu> extends AEBaseScreen<C> {
    public PatternProviderScreenMixin(C menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ae2legacyaddons$addUpgradesPanel(C menu, Inventory playerInventory, Component title,
            ScreenStyle style, CallbackInfo ci) {
        ProviderUpgradesPanel.addTo(widgets, menu);
    }
}
