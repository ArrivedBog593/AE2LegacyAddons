package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.core.definitions.BlockDefinition;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * The MEGA Advanced pattern providers' block entities. Registered only with AdvancedAE loaded (see
 * {@link AdvancedAEIntegration#init}): without it the blocks are placeholders, with no block entity.
 */
public final class AdvancedAEBlockEntities {
    static final DeferredRegister<BlockEntityType<?>> DR =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AE2LegacyAddons.MOD_ID);

    public static final Supplier<BlockEntityType<MEGAAdvancedPatternProviderBlockEntity>>
            MEGA_ADVANCED_PATTERN_PROVIDER = create(
                    MEGABlocks.MEGA_ADVANCED_PATTERN_PROVIDER,
                    AdvancedAEIntegration.MEGA_PATTERN_SLOTS,
                    AdvancedAEMenus.MEGA_ADVANCED_PATTERN_PROVIDER);
    public static final Supplier<BlockEntityType<MEGAAdvancedPatternProviderBlockEntity>>
            MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER = create(
                    MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER,
                    AdvancedAEIntegration.EXTENDED_PATTERN_SLOTS,
                    AdvancedAEMenus.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER);

    private AdvancedAEBlockEntities() {}

    // Like MEGABlockEntities#create, for one block, under the block's id. The blocks are AdvancedAE's provider block
    // class, typed for its block entity, which ours extends.
    @SuppressWarnings("unchecked")
    private static Supplier<BlockEntityType<MEGAAdvancedPatternProviderBlockEntity>> create(
            BlockDefinition<?> definition, int patternSlots, Supplier<MenuType<AdvPatternProviderMenu>> menu) {
        return DR.register(definition.id().getPath(), () -> {
            var block = (AEBaseEntityBlock<MEGAAdvancedPatternProviderBlockEntity>) definition.block();
            // Empty until the type exists; set before any block entity of it is created.
            var typeHolder = new AtomicReference<@Nullable BlockEntityType<MEGAAdvancedPatternProviderBlockEntity>>();
            var type = new BlockEntityType<>(
                    (pos, state) -> new MEGAAdvancedPatternProviderBlockEntity(
                            Objects.requireNonNull(typeHolder.get()), pos, state, patternSlots, menu),
                    block);
            typeHolder.set(type);
            AEBaseBlockEntity.registerBlockEntityItem(type, definition.asItem());
            block.setBlockEntity(MEGAAdvancedPatternProviderBlockEntity.class, type, null, null);
            return type;
        });
    }
}
