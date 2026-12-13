package com.github.arrivedbog593.ae2legacyaddons.megacells.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import appeng.api.storage.StorageCells;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.implementations.CellWorkbenchScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.implementations.CellWorkbenchMenu;

import com.github.arrivedbog593.ae2legacyaddons.megacells.client.screen.CompressionCutoffButton;
import com.github.arrivedbog593.ae2legacyaddons.megacells.item.cell.BulkCellInventory;
import com.github.arrivedbog593.ae2legacyaddons.megacells.menu.CompressionCutoffHost;
import com.github.arrivedbog593.ae2legacyaddons.megacells.misc.CellWorkbenchHost;

@Mixin(CellWorkbenchScreen.class)
public abstract class CellWorkbenchScreenMixin extends AEBaseScreen<CellWorkbenchMenu> {
    @Unique
    private CompressionCutoffButton mega$compressionCutoff;

    public CellWorkbenchScreenMixin(
            CellWorkbenchMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void initCutoffButton(
            CellWorkbenchMenu menu, Inventory playerInventory, Component title, ScreenStyle style, CallbackInfo ci) {
        mega$compressionCutoff = addToLeftToolbar(new CompressionCutoffButton(
                _ -> ((CompressionCutoffHost) menu).mega$nextCompressionLimit(isHandlingRightClick())));
    }

    @Inject(method = "updateBeforeRender", at = @At("RETURN"))
    private void updateCutoffButton(CallbackInfo ci) {
        if (StorageCells.getCellInventory(((CellWorkbenchHost) menu.getHost()).mega$getContainedStack(), null)
                        instanceof BulkCellInventory bulkCell
                && bulkCell.hasCompressionChain()) {
            mega$compressionCutoff.setVisibility(bulkCell.isCompressionEnabled());
            mega$compressionCutoff.setItem(bulkCell.getCutoffItem());
        } else {
            mega$compressionCutoff.setVisibility(false);
        }
    }
}
