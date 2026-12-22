package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.core.definitions.BlockDefinition;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class MEGALootProvider extends LootTableProvider {
    public MEGALootProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(new SubProviderEntry(BlockLoot::new, LootContextParamSets.BLOCK)), registries);
    }

    private static class BlockLoot extends BlockLootSubProvider {
        // MEGA's blocks, Applied Soul's, Applied Botanics' and AE2 Things' machines, which share the namespace.
        private static List<BlockDefinition<?>> blocks() {
            var blocks = new ArrayList<>(MEGABlocks.getBlocks());
            blocks.addAll(AppSoulBlocks.getBlocks());
            blocks.addAll(AppBotBlocks.getBlocks());
            blocks.addAll(AE2ThingsBlocks.getBlocks());
            return blocks;
        }

        protected BlockLoot(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.DEFAULT_FLAGS, registries);
        }

        @NotNull
        @Override
        protected Iterable<Block> getKnownBlocks() {
            return blocks().stream()
                    .<Block>map(BlockDefinition::block)
                    .toList();
        }

        @Override
        public void generate() {
            for (var block : blocks()) {
                add(
                        block.block(),
                        LootTable.lootTable()
                                .withPool(LootPool.lootPool()
                                        .setRolls(ConstantValue.exactly(1))
                                        .add(LootItem.lootTableItem(block))
                                        .when(ExplosionCondition.survivesExplosion())));
            }
        }
    }
}
