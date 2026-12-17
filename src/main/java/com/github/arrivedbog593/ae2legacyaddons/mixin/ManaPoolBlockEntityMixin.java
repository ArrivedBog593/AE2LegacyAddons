package com.github.arrivedbog593.ae2legacyaddons.mixin;

import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaCraftingTarget;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

/**
 * Ours: what a Mana Pool infuses from an item a pattern provider put into it goes back to that provider, instead of
 * being dropped in the pool (see {@link ManaCraftingTarget}). Botania is optional: without it this mixin is skipped.
 */
@Pseudo
@Mixin(ManaPoolBlockEntity.class)
public abstract class ManaPoolBlockEntityMixin {
    @WrapOperation(
            method = "collideEntityItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean returnToProvider(
            Level level, Entity result, Operation<Boolean> original, @Local(argsOnly = true) ItemEntity input) {
        if (result instanceof ItemEntity item
                && ManaCraftingTarget.returnInfusionResult((ManaPoolBlockEntity) (Object) this, input, item)) {
            return true;
        }
        return original.call(level, result);
    }
}
