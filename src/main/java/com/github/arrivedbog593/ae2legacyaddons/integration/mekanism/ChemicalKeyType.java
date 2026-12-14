package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekTexts;
import com.mojang.serialization.MapCodec;
import mekanism.api.MekanismAPI;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.tags.TagKey;

import java.util.stream.Stream;

/**
 * Chemicals as an ME network resource. Amounts are in millibuckets and move like fluids: 1 B per unit, 125 mB per
 * operation of an import or export bus, 8 B per byte of a storage cell.
 */
public final class ChemicalKeyType extends AEKeyType {
    public static final ChemicalKeyType TYPE = new ChemicalKeyType();

    private ChemicalKeyType() {
        super(AE2LegacyAddons.id("chemical"), ChemicalKey.class, AppMekTexts.Chemicals.text());
    }

    @Override
    public MapCodec<? extends AEKey> codec() {
        return ChemicalKey.MAP_CODEC;
    }

    @Override
    public int getAmountPerOperation() {
        return AEFluidKey.AMOUNT_BUCKET * 125 / 1000;
    }

    @Override
    public int getAmountPerByte() {
        return 8 * AEFluidKey.AMOUNT_BUCKET;
    }

    @Override
    public int getAmountPerUnit() {
        return AEFluidKey.AMOUNT_BUCKET;
    }

    @Override
    public String getUnitSymbol() {
        return "B";
    }

    @Override
    public ChemicalKey readFromPacket(RegistryFriendlyByteBuf input) {
        return ChemicalKey.fromPacket(input);
    }

    @Override
    public Stream<TagKey<?>> getTagNames() {
        return MekanismAPI.CHEMICAL_REGISTRY.listTagIds().map(tag -> tag);
    }
}
