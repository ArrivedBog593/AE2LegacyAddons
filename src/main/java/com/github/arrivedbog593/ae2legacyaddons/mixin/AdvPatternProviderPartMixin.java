package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.parts.IPartItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.parts.AEBasePart;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogic;
import net.pedroksl.advanced_ae.common.parts.AdvPatternProviderPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Gives AdvancedAE's pattern provider parts (small and large, and so our MEGA Advanced ones) our upgrade slots, for the
 * Soul Card, as {@link PatternProviderPartMixin} does AE2's: AdvancedAE's providers are not AE2's. AdvancedAE 26.1.7's
 * part has no clearContent of its own to empty them in (later versions do); our MEGA Advanced part empties them itself.
 * Pseudo: skipped without AdvancedAE.
 */
@Pseudo
@Mixin(AdvPatternProviderPart.class)
public abstract class AdvPatternProviderPartMixin extends AEBasePart implements PatternProviderUpgradesHost {
    @Shadow
    @Final
    protected AdvPatternProviderLogic logic;

    @Unique
    private IUpgradeInventory ae2legacyaddons$upgrades = UpgradeInventories.empty();

    public AdvPatternProviderPartMixin(IPartItem<?> partItem) {
        super(partItem);
    }

    // The constructor taking the number of patterns: the other one calls it.
    @Inject(method = "<init>(Lappeng/api/parts/IPartItem;I)V", at = @At("RETURN"))
    private void ae2legacyaddons$createUpgrades(IPartItem<?> partItem, int slots, CallbackInfo ci) {
        ae2legacyaddons$upgrades = PatternProviderUpgrades.create(partItem, logic, () -> {
            if (getHost() != null) {
                getHost().markForSave();
            }
        });
    }

    @Override
    public IUpgradeInventory ae2legacyaddons$getProviderUpgrades() {
        return ae2legacyaddons$upgrades;
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void ae2legacyaddons$readUpgrades(ValueInput input, CallbackInfo ci) {
        ae2legacyaddons$upgrades.readFromNBT(input, PatternProviderUpgrades.TAG);
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void ae2legacyaddons$writeUpgrades(ValueOutput output, CallbackInfo ci) {
        ae2legacyaddons$upgrades.writeToNBT(output, PatternProviderUpgrades.TAG);
    }

    @Inject(method = "addAdditionalDrops", at = @At("TAIL"))
    private void ae2legacyaddons$dropUpgrades(List<ItemStack> drops, boolean wrenched, CallbackInfo ci) {
        for (var stack : ae2legacyaddons$upgrades) {
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }
}
