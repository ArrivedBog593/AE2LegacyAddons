package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import appeng.helpers.patternprovider.PatternProviderLogic;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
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
 * Gives AE2's pattern provider block (and so MEGA's) our upgrade slots, for the Soul Card (see
 * {@link PatternProviderUpgrades}): it accelerates the machines the provider pushes to, the one side it is wrenched to
 * or all six.
 */
@Mixin(PatternProviderBlockEntity.class)
public abstract class PatternProviderBlockEntityMixin extends AENetworkedBlockEntity
        implements PatternProviderUpgradesHost {
    @Shadow
    @Final
    protected PatternProviderLogic logic;

    @Unique
    private IUpgradeInventory ae2legacyaddons$upgrades = UpgradeInventories.empty();

    public PatternProviderBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ae2legacyaddons$createUpgrades(
            BlockEntityType<?> type, BlockPos pos, BlockState state, CallbackInfo ci) {
        ae2legacyaddons$upgrades = PatternProviderUpgrades.create(state.getBlock(), logic, this::saveChanges);
    }

    @Override
    public IUpgradeInventory ae2legacyaddons$getProviderUpgrades() {
        return ae2legacyaddons$upgrades;
    }

    @Inject(method = "loadTag", at = @At("TAIL"))
    private void ae2legacyaddons$readUpgrades(ValueInput input, CallbackInfo ci) {
        ae2legacyaddons$upgrades.readFromNBT(input, PatternProviderUpgrades.TAG);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void ae2legacyaddons$writeUpgrades(ValueOutput output, CallbackInfo ci) {
        ae2legacyaddons$upgrades.writeToNBT(output, PatternProviderUpgrades.TAG);
    }

    @Inject(method = "addAdditionalDrops", at = @At("TAIL"))
    private void ae2legacyaddons$dropUpgrades(Level level, BlockPos pos, List<ItemStack> drops, CallbackInfo ci) {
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
