package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotTexts;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

/**
 * Mana as an ME network resource, as in Applied Botanics: 500 mana per operation of an import or export bus and per
 * byte of a storage cell; shown in pools (a full Mana Pool, 1,000,000 mana).
 */
public final class ManaKeyType extends AEKeyType {
    public static final ManaKeyType TYPE = new ManaKeyType();

    private static final MapCodec<ManaKey> CODEC = MapCodec.unit(ManaKey.INSTANCE);

    private ManaKeyType() {
        super(AE2LegacyAddons.id("mana"), ManaKey.class, AppBotTexts.Mana.text());
    }

    @Override
    public MapCodec<? extends AEKey> codec() {
        return CODEC;
    }

    @Override
    public int getAmountPerOperation() {
        return 500;
    }

    @Override
    public int getAmountPerByte() {
        return 500;
    }

    @Override
    public int getAmountPerUnit() {
        return ManaPoolBlockEntity.MAX_MANA;
    }

    @Override
    public String getUnitSymbol() {
        return "pool";
    }

    @Override
    public ManaKey readFromPacket(RegistryFriendlyByteBuf input) {
        return ManaKey.INSTANCE;
    }
}
