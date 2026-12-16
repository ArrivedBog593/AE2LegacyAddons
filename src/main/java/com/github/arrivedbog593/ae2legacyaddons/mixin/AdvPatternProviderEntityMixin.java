package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.pedroksl.advanced_ae.common.entities.AdvPatternProviderEntity;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogic;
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
 * Gives AdvancedAE's pattern provider blocks (small and large, and so our MEGA Advanced ones) our upgrade slots, for
 * the Soul Card, as {@link PatternProviderBlockEntityMixin} does AE2's: it accelerates the machines the provider pushes
 * to. Pseudo: skipped without AdvancedAE.
 */
@Pseudo
@Mixin(AdvPatternProviderEntity.class)
public abstract class AdvPatternProviderEntityMixin extends AENetworkedBlockEntity
        implements PatternProviderUpgradesHost {
    @Shadow
    @Final
    protected AdvPatternProviderLogic logic;

    @Unique
    private IUpgradeInventory ae2legacyaddons$upgrades = UpgradeInventories.empty();

    public AdvPatternProviderEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // Both constructors build the logic themselves, so both get the slots.
    @Inject(
            method = {
                "<init>(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/core/BlockPos;"
                        + "Lnet/minecraft/world/level/block/state/BlockState;)V",
                "<init>(Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/minecraft/core/BlockPos;"
                        + "Lnet/minecraft/world/level/block/state/BlockState;I)V"
            },
            at = @At("RETURN"))
    private void ae2legacyaddons$createUpgrades(CallbackInfo ci) {
        ae2legacyaddons$upgrades =
                PatternProviderUpgrades.create(getBlockState().getBlock(), logic, this::saveChanges);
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
