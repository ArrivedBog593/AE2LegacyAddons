package com.github.arrivedbog593.ae2legacyaddons.item;

import appeng.api.implementations.blockentities.ICraftingMachine;
import appeng.api.inventories.InternalInventory;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.api.parts.PartHelper;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.AEBaseInvBlockEntity;
import appeng.blockentity.networking.CableBusBlockEntity;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.parts.AEBasePart;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationBlock;
import com.github.arrivedbog593.ae2legacyaddons.misc.UpgradedPart;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns a machine already in the world into a bigger one, keeping what it holds and how it is set up (patterns,
 * config, cards, name, side), like ExtendedAE's and AdvancedAE's upgrade items: used on a block, or on a part of a
 * cable. Used by our upgrade items ({@link MachineUpgradeItem}) and, through mixins, by AdvancedAE's on our providers.
 * <p>
 * What it upgrades is given by registry ids, block to block and part item to part item, so that it can name other
 * mods' machines without their classes: an id that is not registered (its mod is not installed) is never matched.
 * Machines that craft (molecular assemblers) are only upgraded empty: their jobs are not kept across kinds.
 */
@NullMarked
public final class MachineUpgrade {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final Map<Identifier, Identifier> blocks;
    private final Map<Identifier, Identifier> parts;

    /**
     * @param blocks the blocks it upgrades, by id, to the block each becomes, in the order the tooltip lists them
     * @param parts  the part items it upgrades, by id, to the part item each becomes
     */
    public MachineUpgrade(Map<Identifier, Identifier> blocks, Map<Identifier, Identifier> parts) {
        this.blocks = Collections.unmodifiableMap(new LinkedHashMap<>(blocks));
        this.parts = Map.copyOf(parts);
    }

    /** Pairs of ids, from and to, as a map that keeps their order (for the tooltip). */
    public static Map<Identifier, Identifier> upgrades(Identifier... fromTo) {
        var map = new LinkedHashMap<Identifier, Identifier>();
        for (int i = 0; i < fromTo.length; i += 2) {
            map.put(fromTo[i], fromTo[i + 1]);
        }
        return map;
    }

    /** An id of this mod's, for the maps. */
    public static Identifier ours(String path) {
        return AE2LegacyAddons.id(path);
    }

    /** Upgrades the machine clicked, spending the item in hand; PASS if it is not one this upgrades. */
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.PASS;
        }
        var pos = context.getClickedPos();
        var blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CableBusBlockEntity cable) {
            return upgradePart(context, level, pos, cable);
        }
        if (blockEntity != null) {
            return upgradeBlock(context, level, pos, blockEntity);
        }
        return InteractionResult.PASS;
    }

    private InteractionResult upgradeBlock(UseOnContext context, ServerLevel level, BlockPos pos, BlockEntity old) {
        var oldState = level.getBlockState(pos);
        var target = blocks.get(BuiltInRegistries.BLOCK.getKey(oldState.getBlock()));
        var block = target != null ? BuiltInRegistries.BLOCK.getOptional(target).orElse(null) : null;
        if (!(block instanceof EntityBlock entityBlock)) {
            return InteractionResult.PASS;
        }
        if (isBusy(old)) {
            tellBusy(context);
            return InteractionResult.FAIL;
        }

        var state = block.getStateForPlacement(new BlockPlaceContext(context));
        if (state == null) {
            return InteractionResult.PASS;
        }
        // Keep the old block's facing, push direction and the like, where the new block has them.
        for (var property : oldState.getProperties()) {
            if (state.hasProperty(property)) {
                state = copy(oldState, state, property);
            }
        }
        var replacement = entityBlock.newBlockEntity(pos, state);
        if (replacement == null) {
            return InteractionResult.PASS;
        }

        replaceBlockEntity(level, pos, old, replacement, state);
        context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    // Like ExtendedAE's FCUtil#replaceTile: the old block entity goes first, so that breaking its block drops nothing.
    private static void replaceBlockEntity(
            Level level, BlockPos pos, BlockEntity old, BlockEntity replacement, BlockState state) {
        var contents = old.saveWithFullMetadata(level.registryAccess());
        level.removeBlockEntity(pos);
        level.removeBlock(pos, false);
        level.setBlock(pos, state, 3);
        level.setBlockEntity(replacement);
        try (var reporter = new ProblemReporter.ScopedCollector(replacement.problemPath(), LOGGER)) {
            replacement.loadWithComponents(TagValueInput.create(reporter, level.registryAccess(), contents));
        }
        if (replacement instanceof AEBaseBlockEntity aeBlockEntity) {
            aeBlockEntity.markForUpdate();
        } else {
            replacement.setChanged();
        }
    }

    private InteractionResult upgradePart(UseOnContext context, ServerLevel level, BlockPos pos, CableBusBlockEntity cable) {
        var hit = context.getClickLocation();
        var part = cable.getCableBus()
                .selectPartLocal(new Vec3(hit.x - pos.getX(), hit.y - pos.getY(), hit.z - pos.getZ()))
                .part;
        if (!(part instanceof AEBasePart basePart)) {
            return InteractionResult.PASS;
        }
        var target = parts.get(BuiltInRegistries.ITEM.getKey(part.getPartItem().asItem()));
        var item = target != null ? BuiltInRegistries.ITEM.getOptional(target).orElse(null) : null;
        if (!(item instanceof IPartItem<?> partItem)) {
            return InteractionResult.PASS;
        }

        try (var reporter = new ProblemReporter.ScopedCollector(LOGGER)) {
            var contents = TagValueOutput.createWithContext(reporter, level.registryAccess());
            part.writeToNBT(contents);
            var replacement = PartHelper.setPart(level, pos, basePart.getSide(), context.getPlayer(), partItem);
            if (replacement == null) {
                return InteractionResult.PASS;
            }
            // The new part is already in the world, its grid node made: the old one's settings load into it.
            replacement.readFromNBT(TagValueInput.create(reporter, level.registryAccess(), contents.buildResult()));
            afterUpgrade(replacement);
        }
        context.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }

    // What a part does when it is added to the world, past its grid node (which the new part already has).
    private static void afterUpgrade(IPart part) {
        if (part instanceof PatternProviderLogicHost provider) {
            provider.getLogic().updatePatterns();
        }
        if (part instanceof UpgradedPart upgraded) {
            upgraded.ae2legacyaddons$afterUpgrade();
        }
    }

    // A crafting machine with anything in it: the new kind would not know its jobs.
    private static boolean isBusy(BlockEntity blockEntity) {
        if (blockEntity instanceof ICraftingMachine && blockEntity instanceof AEBaseInvBlockEntity inventoryHolder) {
            return !isEmpty(inventoryHolder.getInternalInventory());
        }
        return false;
    }

    private static boolean isEmpty(InternalInventory inventory) {
        for (var stack : inventory) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static void tellBusy(UseOnContext context) {
        var player = context.getPlayer();
        if (player != null) {
            player.sendOverlayMessage(MEGATranslations.UpgradeEmptyFirst.text().withStyle(ChatFormatting.RED));
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState copy(BlockState from, BlockState to, Property property) {
        return to.setValue(property, from.getValue(property));
    }

    /**
     * One line per machine it upgrades, by the blocks' names ("from → to"): parts upgrade the same way. Machines of
     * mods not installed are left out.
     */
    public List<Component> lines() {
        var lines = new ArrayList<Component>();
        blocks.forEach((fromId, toId) -> {
            var from = realBlock(fromId);
            var to = realBlock(toId);
            if (from != null && to != null) {
                lines.add(Component.literal(" ")
                        .append(from.getName())
                        .append(Component.literal(" → ").withStyle(ChatFormatting.DARK_GRAY))
                        .append(to.getName())
                        .withStyle(ChatFormatting.GRAY));
            }
        });
        return lines;
    }

    // The block with that id, if registered and not the stand-in of a mod that is not installed.
    private static @Nullable Block realBlock(Identifier id) {
        var block = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
        return block instanceof DummyIntegrationBlock ? null : block;
    }
}
