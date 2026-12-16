package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAMolecularAssemblerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The MEGA Extended Molecular Assembler: MEGA's assembler running {@link ExtendedAEIntegration#ASSEMBLER_JOBS} jobs. */
public class MEGAExtendedMolecularAssemblerBlockEntity extends MEGAMolecularAssemblerBlockEntity {
    public MEGAExtendedMolecularAssemblerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, ExtendedAEIntegration.ASSEMBLER_JOBS);
    }

    @Override
    protected MenuType<?> getMenuType() {
        return ExtendedAEMenus.MEGA_EXTENDED_MOLECULAR_ASSEMBLER.get();
    }
}
