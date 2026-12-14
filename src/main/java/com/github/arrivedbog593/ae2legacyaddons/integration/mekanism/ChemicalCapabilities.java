package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import mekanism.api.MekanismAPI;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import org.jetbrains.annotations.Nullable;

/**
 * Mekanism's chemical handler capabilities. NeoForge hands out one capability per name and type, so these are the very
 * ones Mekanism registers (mekanism.common.capabilities.Capabilities#CHEMICAL) without reaching into Mekanism's
 * internals, which is all its API leaves out.
 */
public final class ChemicalCapabilities {
    private static final Identifier NAME =
            Identifier.fromNamespaceAndPath(MekanismAPI.MEKANISM_MODID, "chemical_handler");

    public static final BlockCapability<IChemicalHandler, @Nullable Direction> BLOCK =
            BlockCapability.createSided(NAME, IChemicalHandler.class);
    public static final ItemCapability<IChemicalHandler, Void> ITEM =
            ItemCapability.createVoid(NAME, IChemicalHandler.class);

    private ChemicalCapabilities() {}
}
