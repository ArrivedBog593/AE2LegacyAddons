package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.api.AECapabilities;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.AEBaseInvBlockEntity;
import appeng.core.definitions.BlockDefinition;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.CrystalGrowthChamberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/** The block entities of AE2 Things' machines. */
@NullMarked
public final class AE2ThingsBlockEntities {
    static final DeferredRegister<BlockEntityType<?>> DR =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AE2LegacyAddons.MOD_ID);

    public static final Supplier<BlockEntityType<MultiInscriberBlockEntity>> ADVANCED_INSCRIBER = create(
            AE2ThingsBlocks.ADVANCED_INSCRIBER,
            MultiInscriberBlockEntity.class,
            (type, pos, state) -> new MultiInscriberBlockEntity(
                    type, pos, state, 1, MultiInscriberBlockEntity.Speed.FAST, AE2ThingsMenus.ADVANCED_INSCRIBER));
    public static final Supplier<BlockEntityType<MultiInscriberBlockEntity>> MEGA_ADVANCED_INSCRIBER = create(
            AE2ThingsBlocks.MEGA_ADVANCED_INSCRIBER,
            MultiInscriberBlockEntity.class,
            (type, pos, state) -> new MultiInscriberBlockEntity(
                    type,
                    pos,
                    state,
                    AE2ThingsBlocks.MEGA_INSCRIBER_JOBS,
                    MultiInscriberBlockEntity.Speed.FAST,
                    AE2ThingsMenus.MEGA_ADVANCED_INSCRIBER));
    public static final Supplier<BlockEntityType<CrystalGrowthChamberBlockEntity>> CRYSTAL_GROWTH_CHAMBER = create(
            AE2ThingsBlocks.CRYSTAL_GROWTH_CHAMBER,
            CrystalGrowthChamberBlockEntity.class,
            (type, pos, state) -> new CrystalGrowthChamberBlockEntity(
                    type, pos, state, AE2ThingsBlocks.GROWTH_ROWS, AE2ThingsMenus.CRYSTAL_GROWTH_CHAMBER));
    public static final Supplier<BlockEntityType<CrystalGrowthChamberBlockEntity>> MEGA_CRYSTAL_GROWTH_CHAMBER =
            create(
                    AE2ThingsBlocks.MEGA_CRYSTAL_GROWTH_CHAMBER,
                    CrystalGrowthChamberBlockEntity.class,
                    (type, pos, state) -> new CrystalGrowthChamberBlockEntity(
                            type,
                            pos,
                            state,
                            AE2ThingsBlocks.MEGA_GROWTH_ROWS,
                            AE2ThingsMenus.MEGA_CRYSTAL_GROWTH_CHAMBER));

    private AE2ThingsBlockEntities() {}

    static void registerCapabilities(RegisterCapabilitiesEvent event) {
        registerMachine(event, ADVANCED_INSCRIBER.get());
        registerMachine(event, MEGA_ADVANCED_INSCRIBER.get());
        registerMachine(event, CRYSTAL_GROWTH_CHAMBER.get());
        registerMachine(event, MEGA_CRYSTAL_GROWTH_CHAMBER.get());
        registerInscriber(event, ADVANCED_INSCRIBER.get());
        registerInscriber(event, MEGA_ADVANCED_INSCRIBER.get());
        event.registerBlockEntity(
                AECapabilities.CRANKABLE,
                CRYSTAL_GROWTH_CHAMBER.get(),
                (be, _) -> be.getCrankable());
        event.registerBlockEntity(
                AECapabilities.CRANKABLE,
                MEGA_CRYSTAL_GROWTH_CHAMBER.get(),
                (be, _) -> be.getCrankable());
    }

    /** What every machine has: a grid node in the world, and pipes reach its inventory. Also for the Extended ones. */
    public static <T extends AEBaseInvBlockEntity & IInWorldGridNodeHost> void registerMachine(
            RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, type, (be, _) -> be);
        event.registerBlockEntity(Capabilities.Item.BLOCK, type, AEBaseInvBlockEntity::getExposedItemHandler);
    }

    /** What every inscriber of the family has: a crank turns it. Also for the Extended ones. */
    public static void registerInscriber(
            RegisterCapabilitiesEvent event, BlockEntityType<MultiInscriberBlockEntity> type) {
        event.registerBlockEntity(AECapabilities.CRANKABLE, type, (be, _) -> be.getCrankable());
    }

    // Like MEGABlockEntities#create, for one block, under the block's id.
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
