package com.github.arrivedbog593.ae2legacyaddons.storage;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The contents of every Hard Drive in the world, by drive id. Kept with the server's data (not in the items), so a
 * drive can hold any number of types without its item growing.
 */
public final class HardDriveStorage extends SavedData {
    // Fault tolerant: a key whose mod was removed is dropped instead of failing to load the whole storage.
    private static final Codec<Object2LongMap<AEKey>> CONTENTS_CODEC =
            GenericStack.FAULT_TOLERANT_LIST_CODEC.xmap(HardDriveStorage::fromStacks, HardDriveStorage::toStacks);

    private static final Codec<HardDriveStorage> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, CONTENTS_CODEC)
            .fieldOf("drives")
            .codec()
            .xmap(HardDriveStorage::new, storage -> storage.drives);

    private static final SavedDataType<HardDriveStorage> TYPE =
            new SavedDataType<>(AE2LegacyAddons.id("hard_drives"), HardDriveStorage::new, CODEC);

    private final Map<UUID, Object2LongMap<AEKey>> drives;

    private HardDriveStorage() {
        this.drives = new HashMap<>();
    }

    private HardDriveStorage(Map<UUID, Object2LongMap<AEKey>> drives) {
        // The decoded map is immutable, and so may be its values.
        this.drives = new HashMap<>();
        drives.forEach((id, contents) -> this.drives.put(id, new Object2LongOpenHashMap<>(contents)));
    }

    /**
     * The storage of the running server, or null when not called from the server thread: a client (tooltips, the
     * status LED) must only ever read what the item itself carries, even in single player.
     */
    @Nullable
    public static HardDriveStorage getIfOnServerThread() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || !server.isSameThread()) {
            return null;
        }
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean exists(UUID id) {
        return drives.containsKey(id);
    }

    /** The live contents of a drive, or null if there is no such drive. Changes must be followed by setDirty(). */
    @Nullable
    public Object2LongMap<AEKey> get(UUID id) {
        return drives.get(id);
    }

    /** Creates an empty drive under a new id. */
    public UUID create() {
        UUID id;
        do {
            id = UUID.randomUUID();
        } while (drives.containsKey(id));

        drives.put(id, new Object2LongOpenHashMap<>());
        setDirty();
        return id;
    }

    public void remove(UUID id) {
        if (drives.remove(id) != null) {
            setDirty();
        }
    }

    private static Object2LongMap<AEKey> fromStacks(List<GenericStack> stacks) {
        var contents = new Object2LongOpenHashMap<AEKey>(stacks.size());
        for (var stack : stacks) {
            if (stack.amount() > 0) {
                contents.addTo(stack.what(), stack.amount());
            }
        }
        return contents;
    }

    private static List<GenericStack> toStacks(Object2LongMap<AEKey> contents) {
        var stacks = new ArrayList<GenericStack>(contents.size());
        for (var entry : contents.object2LongEntrySet()) {
            if (entry.getLongValue() > 0) {
                stacks.add(new GenericStack(entry.getKey(), entry.getLongValue()));
            }
        }
        return stacks;
    }
}
