package com.github.arrivedbog593.ae2legacyaddons.misc;

import appeng.api.stacks.AEKey;
import appeng.blockentity.crafting.MolecularAssemblerAnimationStatus;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAMolecularAssemblerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * Shows the item a {@link MEGAMolecularAssemblerBlockEntity} just crafted floating inside it, like AE2's
 * {@code MolecularAssemblerAnimationPacket} does for its own assembler.
 */
public record AssemblerAnimationPacket(BlockPos pos, byte speed, AEKey what) implements CustomPacketPayload {
    public static final Type<AssemblerAnimationPacket> TYPE = new Type<>(MEGACells.makeId("assembler_animation"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AssemblerAnimationPacket> STREAM_CODEC =
            StreamCodec.of(AssemblerAnimationPacket::write, AssemblerAnimationPacket::read);

    private static void write(RegistryFriendlyByteBuf data, AssemblerAnimationPacket packet) {
        data.writeBlockPos(packet.pos);
        data.writeByte(packet.speed);
        AEKey.writeKey(data, packet.what);
    }

    private static AssemblerAnimationPacket read(RegistryFriendlyByteBuf data) {
        return new AssemblerAnimationPacket(data.readBlockPos(), data.readByte(), AEKey.readKey(data));
    }

    /** Client side. */
    @SuppressWarnings("resource")
    public static void handle(AssemblerAnimationPacket packet, IPayloadContext context) {
        if (context.player().level().getBlockEntity(packet.pos)
                instanceof MEGAMolecularAssemblerBlockEntity assembler) {
            assembler.setAnimationStatus(
                    new MolecularAssemblerAnimationStatus(packet.speed, packet.what.wrapForDisplayOrFilter()));
        }
    }

    @NotNull
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
