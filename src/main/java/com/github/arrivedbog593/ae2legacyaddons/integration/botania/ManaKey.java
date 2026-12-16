package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotTexts;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;
import velrondevs.botania.client.fx.WispParticleData;

import java.util.List;

/** Mana in the ME network: there is only one kind, so one key. Adapted from Applied Botanics' {@code ManaKey}. */
public final class ManaKey extends AEKey {
    public static final ManaKey INSTANCE = new ManaKey();

    private static final MapCodec<ManaKey> MAP_CODEC = MapCodec.unit(INSTANCE);
    private static final Identifier ID = Identifier.fromNamespaceAndPath("botania", "mana");

    private ManaKey() {}

    @Override
    public AEKeyType getType() {
        return ManaKeyType.TYPE;
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    // As AE2's own keys do (see ChemicalKey): nothing to store but the type.
    @SuppressWarnings("deprecation")
    @Override
    public void toTag(ValueOutput output) {
        output.store(MAP_CODEC, this);
    }

    @Override
    public Object getPrimaryKey() {
        return this;
    }

    @Override
    public Identifier getId() {
        return ID;
    }

    // A broken block's mana cannot drop as items: it goes up in Botania's wisps, as in Applied Botanics.
    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        var times = Math.min((amount + 999) / 1000, 10);
        for (var i = 0; i < times; i++) {
            var data = WispParticleData.wisp((float) Math.random() / 3F, (float) i / times, 0.5F, 0.2F, 2F);
            serverLevel.sendParticles(
                    data,
                    pos.getX() + 0.3 + Math.random() * 0.5,
                    pos.getY() + 0.6 + Math.random() * 0.25,
                    pos.getZ() + Math.random(),
                    8,
                    0.1,
                    0.1,
                    0.1,
                    0.04);
        }
    }

    @Override
    protected Component computeDisplayName() {
        return AppBotTexts.Mana.text();
    }

    @Override
    public boolean hasComponents() {
        return false;
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf data) {}

    @Override
    public String toString() {
        return "ManaKey";
    }
}
