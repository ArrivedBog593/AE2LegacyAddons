package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.parts.IPartItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.parts.AEBasePart;
import appeng.parts.crafting.PatternProviderPart;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Gives AE2's pattern provider part (and so MEGA's) our upgrade slots, for the Soul Card (see
 * {@link PatternProviderUpgrades}). These are not the provider's {@code getUpgrades()}: Applied Flux makes every
 * pattern provider upgradeable with an inventory of its own, and ours sits beside it.
 */
@Mixin(PatternProviderPart.class)
public abstract class PatternProviderPartMixin extends AEBasePart implements PatternProviderUpgradesHost {
    @Shadow
    @Final
    protected PatternProviderLogic logic;

    @Unique
    private IUpgradeInventory ae2legacyaddons$upgrades = UpgradeInventories.empty();

    public PatternProviderPartMixin(IPartItem<?> partItem) {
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
