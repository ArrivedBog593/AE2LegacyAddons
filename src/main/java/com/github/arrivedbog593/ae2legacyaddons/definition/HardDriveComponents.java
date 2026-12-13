package com.github.arrivedbog593.ae2legacyaddons.definition;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.storage.HardDriveStorage;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;

/**
 * What a Hard Drive keeps on the item itself. Its contents live in {@link HardDriveStorage}; the item only points at
 * them, and mirrors the stored amount so that clients (tooltips, the status LED) can show it.
 */
public final class HardDriveComponents {
    public static final DeferredRegister<DataComponentType<?>> DR =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, AE2LegacyAddons.MOD_ID);

    /** The id of the drive's contents in {@link HardDriveStorage}. Absent while the drive is empty. */
    public static final DataComponentType<UUID> DRIVE_ID =
            register("hard_drive_id", UUIDUtil.CODEC, UUIDUtil.STREAM_CODEC);

    /** The total amount stored, in AE2 amounts (mB for fluids). Absent while the drive is empty. */
    public static final DataComponentType<Long> STORED_AMOUNT =
            register("hard_drive_stored_amount", Codec.LONG, ByteBufCodecs.VAR_LONG);

    private HardDriveComponents() {}

    private static <T> DataComponentType<T> register(
            String name, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        var type = DataComponentType.<T>builder()
                .persistent(codec)
                .networkSynchronized(streamCodec)
                .build();
        DR.register(name, () -> type);
        return type;
    }
}
