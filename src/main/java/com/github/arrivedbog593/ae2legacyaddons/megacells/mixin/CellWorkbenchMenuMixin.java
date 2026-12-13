package com.github.arrivedbog593.ae2legacyaddons.megacells.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import appeng.api.storage.StorageCells;
import appeng.blockentity.misc.CellWorkbenchBlockEntity;
import appeng.menu.implementations.CellWorkbenchMenu;
import appeng.menu.implementations.UpgradeableMenu;

import com.github.arrivedbog593.ae2legacyaddons.megacells.item.cell.BulkCellInventory;
import com.github.arrivedbog593.ae2legacyaddons.megacells.menu.CompressionCutoffHost;
import com.github.arrivedbog593.ae2legacyaddons.megacells.misc.CellWorkbenchHost;

@Mixin(CellWorkbenchMenu.class)
public abstract class CellWorkbenchMenuMixin extends UpgradeableMenu<CellWorkbenchBlockEntity>
        implements CompressionCutoffHost {
    public CellWorkbenchMenuMixin(MenuType<?> menuType, int id, Inventory ip, CellWorkbenchBlockEntity host) {
        super(menuType, id, ip, host);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void registerAction(int id, Inventory ip, CellWorkbenchBlockEntity te, CallbackInfo ci) {
        registerClientAction(ACTION_SET_COMPRESSION_LIMIT, ByteBufCodecs.BOOL, this::mega$nextCompressionLimit);
    }

    @Override
    public void mega$nextCompressionLimit(boolean backwards) {
        if (isClientSide()) {
            sendClientAction(ACTION_SET_COMPRESSION_LIMIT, backwards);
        } else {
            if (StorageCells.getCellInventory(((CellWorkbenchHost) getHost()).mega$getContainedStack(), null)
                    instanceof BulkCellInventory bulkCell) {
                bulkCell.switchCompressionCutoff(backwards);
                getHost().saveChanges();
            }
        }
    }
}
