package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.core.definitions.BlockDefinition;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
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
 * The MEGA Extended blocks' block entities. Registered only with ExtendedAE loaded (see
 * {@link ExtendedAEIntegration#init}): without it the blocks are placeholders, with no block entity.
 */
public final class ExtendedAEBlockEntities {
    static final DeferredRegister<BlockEntityType<?>> DR =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AE2LegacyAddons.MOD_ID);

    public static final Supplier<BlockEntityType<MEGAExtendedInterfaceBlockEntity>> MEGA_EXTENDED_INTERFACE = create(
            MEGABlocks.MEGA_EXTENDED_INTERFACE,
            MEGAExtendedInterfaceBlockEntity.class,
            MEGAExtendedInterfaceBlockEntity::new);
    public static final Supplier<BlockEntityType<MEGAOversizeInterfaceBlockEntity>> MEGA_OVERSIZE_INTERFACE = create(
            MEGABlocks.MEGA_OVERSIZE_INTERFACE,
            MEGAOversizeInterfaceBlockEntity.class,
            MEGAOversizeInterfaceBlockEntity::new);
    public static final Supplier<BlockEntityType<MEGAExtendedPatternProviderBlockEntity>>
            MEGA_EXTENDED_PATTERN_PROVIDER = create(
                    MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER,
                    MEGAExtendedPatternProviderBlockEntity.class,
                    MEGAExtendedPatternProviderBlockEntity::new);
    public static final Supplier<BlockEntityType<MEGAExtendedMolecularAssemblerBlockEntity>>
            MEGA_EXTENDED_MOLECULAR_ASSEMBLER = create(
                    MEGABlocks.MEGA_EXTENDED_MOLECULAR_ASSEMBLER,
                    MEGAExtendedMolecularAssemblerBlockEntity.class,
                    MEGAExtendedMolecularAssemblerBlockEntity::new);
    public static final Supplier<BlockEntityType<MultiInscriberBlockEntity>> EXTENDED_INSCRIBER = create(
            MEGABlocks.EXTENDED_INSCRIBER,
            MultiInscriberBlockEntity.class,
            (type, pos, state) -> new MultiInscriberBlockEntity(
                    type,
                    pos,
                    state,
                    AE2ThingsBlocks.EXTENDED_INSCRIBER_JOBS,
                    MultiInscriberBlockEntity.Speed.STANDARD,
                    ExtendedAEMenus.EXTENDED_INSCRIBER));
    public static final Supplier<BlockEntityType<MultiInscriberBlockEntity>> MEGA_EXTENDED_INSCRIBER = create(
            MEGABlocks.MEGA_EXTENDED_INSCRIBER,
            MultiInscriberBlockEntity.class,
            (type, pos, state) -> new MultiInscriberBlockEntity(
                    type,
                    pos,
                    state,
                    AE2ThingsBlocks.MEGA_EXTENDED_INSCRIBER_JOBS,
                    MultiInscriberBlockEntity.Speed.STANDARD,
                    ExtendedAEMenus.MEGA_EXTENDED_INSCRIBER));
    public static final Supplier<BlockEntityType<MultiInscriberBlockEntity>> MEGA_ADVANCED_EXTENDED_INSCRIBER = create(
            MEGABlocks.MEGA_ADVANCED_EXTENDED_INSCRIBER,
            MultiInscriberBlockEntity.class,
            (type, pos, state) -> new MultiInscriberBlockEntity(
                    type,
                    pos,
                    state,
                    AE2ThingsBlocks.MEGA_EXTENDED_INSCRIBER_JOBS,
                    MultiInscriberBlockEntity.Speed.FAST,
                    ExtendedAEMenus.MEGA_ADVANCED_EXTENDED_INSCRIBER));

    private ExtendedAEBlockEntities() {}

    // Like MEGABlockEntities#create, for one block, under the block's id. The blocks are MEGA's own classes, typed for
    // MEGA's block entities, which ours extend.
    @SuppressWarnings("unchecked")
    private static <T extends AEBaseBlockEntity> Supplier<BlockEntityType<T>> create(
            BlockDefinition<?> definition, Class<T> entityClass, Factory<T> factory) {
        return DR.register(definition.id().getPath(), () -> {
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
