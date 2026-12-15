package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * The soul blocks' block entities. Registered only with the soul mods loaded (see {@link SoulIntegration#init}): without
 * them the blocks are placeholders, with no block entity.
 */
public final class SoulBlockEntities {
    static final DeferredRegister<BlockEntityType<?>> DR =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AE2LegacyAddons.MOD_ID);

    public static final Supplier<BlockEntityType<SoulCollectorBlockEntity>> SOUL_COLLECTOR =
            create("soul_collector", SoulCollectorBlockEntity.class, SoulCollectorBlockEntity::new);
    public static final Supplier<BlockEntityType<SoulBroadcastBlockEntity>> SOUL_BROADCAST =
            create("soul_broadcast", SoulBroadcastBlockEntity.class, SoulBroadcastBlockEntity::new);

    private SoulBlockEntities() {}

    // Like MEGABlockEntities#create, for one block of AppSoulBlocks with the same id.
    @SuppressWarnings("unchecked")
    private static <T extends AEBaseBlockEntity> Supplier<BlockEntityType<T>> create(
            String id, Class<T> entityClass, Factory<T> factory) {
        return DR.register(id, () -> {
            var definition = AppSoulBlocks.get(id);
            var block = (AEBaseEntityBlock<T>) definition.block();
            // Empty until the type exists; set before any block entity of it is created.
            var typeHolder = new AtomicReference<@Nullable BlockEntityType<T>>();
            var type = new BlockEntityType<>(
                    (pos, state) -> factory.create(Objects.requireNonNull(typeHolder.get()), pos, state), block);
            typeHolder.set(type);
            AEBaseBlockEntity.registerBlockEntityItem(type, definition.asItem());
            block.setBlockEntity(entityClass, type, null, null);
            return type;
        });
    }

    private interface Factory<T extends AEBaseBlockEntity> {
        T create(BlockEntityType<T> type, BlockPos pos, BlockState state);
    }
}
