package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.parts.IPartItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.parts.AEBasePart;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import com.glodblock.github.extendedae.common.parts.PartExPatternProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
 * Gives ExtendedAE's extended pattern provider part our upgrade slots, for the Soul Card, as
 * {@link PatternProviderPartMixin} does AE2's: it is not AE2's part, though it has the same logic. Its block, menu and
 * screen are AE2's, so our other mixins cover them. Pseudo: skipped without ExtendedAE.
 */
@Pseudo
@Mixin(PartExPatternProvider.class)
public abstract class ExPatternProviderPartMixin extends AEBasePart implements PatternProviderUpgradesHost {
    @Shadow
    @Final
    protected PatternProviderLogic logic;

    @Unique
    private IUpgradeInventory ae2legacyaddons$upgrades = UpgradeInventories.empty();

    public ExPatternProviderPartMixin(IPartItem<?> partItem) {
        super(partItem);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ae2legacyaddons$createUpgrades(IPartItem<?> partItem, CallbackInfo ci) {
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

    @Inject(method = "clearContent", at = @At("TAIL"))
    private void ae2legacyaddons$clearUpgrades(CallbackInfo ci) {
        ae2legacyaddons$upgrades.clear();
    }
}
