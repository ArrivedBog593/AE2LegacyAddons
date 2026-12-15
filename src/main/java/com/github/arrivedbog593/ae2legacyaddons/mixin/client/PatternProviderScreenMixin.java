package com.github.arrivedbog593.ae2legacyaddons.mixin.client;

import appeng.api.upgrades.Upgrades;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.implementations.PatternProviderScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.core.localization.GuiText;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.PatternProviderMenu;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws the upgrade panel for the slots {@link com.github.arrivedbog593.ae2legacyaddons.mixin.PatternProviderMenuMixin}
 * adds, where AE2's upgradeable screens draw theirs (the "upgrades" widget of its common screen style). Applied Flux
 * already adds that panel to every pattern provider screen, holding all its upgrade slots (ours too), and a second one
 * under the same id would fail.
 */
@Mixin(PatternProviderScreen.class)
public abstract class PatternProviderScreenMixin<C extends PatternProviderMenu> extends AEBaseScreen<C> {
    @Unique
    private static final String ae2legacyaddons$APPLIED_FLUX = "appflux";

    public PatternProviderScreenMixin(C menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ae2legacyaddons$addUpgradesPanel(C menu, Inventory playerInventory, Component title,
            ScreenStyle style, CallbackInfo ci) {
        var slots = menu.getSlots(SlotSemantics.UPGRADE);
        if (!slots.isEmpty()
                && !ModList.get().isLoaded(ae2legacyaddons$APPLIED_FLUX)
                && menu.getTarget() instanceof PatternProviderUpgradesHost host) {
            widgets.add("upgrades", new UpgradesPanel(slots, () -> {
                List<Component> lines = new ArrayList<>();
                lines.add(GuiText.CompatibleUpgrades.text());
                lines.addAll(Upgrades.getTooltipLinesForMachine(
                        host.ae2legacyaddons$getProviderUpgrades().getUpgradableItem()));
                return lines;
            }));
        }
    }
}
