package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Which machines something of ours accelerates with souls (a Soul Broadcast, a Soul Card), and what: one owner per
 * machine, so two of them never accelerate the same block, and a Soul Surge leaves a claimed block alone (see
 * {@code SoulSurgeBlockEntityMixin}). Acceleration therefore never goes beyond what Soul Surges alone could reach.
 * Saved with the world. Refers to no class of the soul mods: the Surge mixin asks it.
 */
public final class SoulClaims extends SavedData {
    private record Claim(GlobalPos machine, GlobalPos owner) {
        static final Codec<Claim> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                        GlobalPos.CODEC.fieldOf("machine").forGetter(Claim::machine),
                        GlobalPos.CODEC.fieldOf("owner").forGetter(Claim::owner))
                .apply(builder, Claim::new));
    }

    private static final Codec<SoulClaims> CODEC =
            Claim.CODEC.listOf().xmap(SoulClaims::new, claims -> claims.owners.entrySet().stream()
                    .map(entry -> new Claim(entry.getKey(), entry.getValue()))
                    .toList());

    private static final SavedDataType<SoulClaims> TYPE =
            new SavedDataType<>(AE2LegacyAddons.id("soul_claims"), SoulClaims::new, CODEC);

    private final Map<GlobalPos, GlobalPos> owners = new HashMap<>();
    // Soul Cards' claims: not saved, their parts claim again each tick they accelerate.
    private final Map<GlobalPos, GlobalPos> transientOwners = new HashMap<>();

    private SoulClaims() {}

    private SoulClaims(List<Claim> claims) {
        for (var claim : claims) {
            owners.put(claim.machine(), claim.owner());
        }
    }

    public static SoulClaims get(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static SoulClaims get(ServerLevel level) {
        return get(level.getServer());
    }

    /** Whether something of ours accelerates the block at this position. */
    public static boolean isClaimed(ServerLevel level, BlockPos machine) {
        var claims = get(level);
        var key = GlobalPos.of(level.dimension(), machine);
        return claims.owners.containsKey(key) || claims.transientOwners.containsKey(key);
    }

    /** Claims the machine for this owner, saved with the world; false if another owner has it. */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted") // Its callers act on a refusal; the name says what it does
    public boolean claim(GlobalPos machine, GlobalPos owner) {
        if (transientOwners.containsKey(machine)) {
            return false;
        }
        var previous = owners.putIfAbsent(machine, owner);
        if (previous == null) {
            setDirty();
            return true;
        }
        return previous.equals(owner);
    }

    /** Gives the machine up, if this owner has it. */
    public void release(GlobalPos machine, GlobalPos owner) {
        if (owners.remove(machine, owner)) {
            setDirty();
        }
    }

    /** Claims the machine for this owner until released or the server stops; false if another owner has it. */
    public boolean claimTransient(GlobalPos machine, GlobalPos owner) {
        if (owners.containsKey(machine)) {
            return false;
        }
        var previous = transientOwners.putIfAbsent(machine, owner);
        return previous == null || previous.equals(owner);
    }

    public void releaseTransient(GlobalPos machine, GlobalPos owner) {
        transientOwners.remove(machine, owner);
    }
}
