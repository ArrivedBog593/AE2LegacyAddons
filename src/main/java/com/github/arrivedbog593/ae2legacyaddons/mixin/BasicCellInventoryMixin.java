package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.stacks.AEKeyType;
import appeng.api.storage.cells.CellState;
import appeng.me.cells.BasicCellInventory;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The LED of a mana cell (ours and MEGA's, portable ones too). A mana cell holds one type, so to AE2 it is "types
 * full" (orange) as soon as it holds any mana. Instead it follows the soul cells: blue up to half full, orange past
 * half, red when full. The key type is matched by id, so Botania's classes are never loaded.
 */
@Mixin(BasicCellInventory.class)
public abstract class BasicCellInventoryMixin {
    @Unique
    private static final Identifier ae2legacyaddons$MANA = AE2LegacyAddons.id("mana");

    @Shadow
    @Final
    private AEKeyType keyType;

    @Inject(method = "getStatus", at = @At("HEAD"), cancellable = true)
    private void manaStatus(CallbackInfoReturnable<CellState> cir) {
        if (!keyType.getId().equals(ae2legacyaddons$MANA)) {
            return;
        }

        var self = (BasicCellInventory) (Object) this;
        var stored = self.getStoredItemCount();
        var remaining = self.getRemainingItemCount();
        if (stored == 0) {
            cir.setReturnValue(CellState.EMPTY);
        } else if (remaining == 0) {
            cir.setReturnValue(CellState.FULL);
        } else if (stored > remaining) {
            cir.setReturnValue(CellState.TYPES_FULL);
        } else {
            cir.setReturnValue(CellState.NOT_EMPTY);
        }
    }
}
