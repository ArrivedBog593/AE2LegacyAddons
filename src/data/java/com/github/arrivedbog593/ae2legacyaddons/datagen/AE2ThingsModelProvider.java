package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.IOrientationStrategy;
import appeng.client.model.SpinnableVariant;
import appeng.client.render.model.SingleSpinnableVariant;
import appeng.datagen.providers.models.ModelSubProvider;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.block.CrystalGrowthChamberBlock;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import com.mojang.math.Quadrant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.blockstate.UnbakedMutator;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Models of AE2 Things' machines and the Extended Inscribers. The inscribers are AE2's inscriber model with a texture
 * of their own ({@code block/<id>}, laid out as AE2's), turned like AE2's; the chambers are columns, a top and sides
 * that light up while growing (textures under {@code block/<id>/}). And the Universal Inscriber Press's item.
 */
public class AE2ThingsModelProvider extends ModelProvider {
    private static final TextureSlot BASE = TextureSlot.create("base");
    private static final ModelTemplate INSCRIBER = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath("ae2", "block/inscriber")),
            Optional.empty(),
            BASE,
            TextureSlot.PARTICLE);

    public AE2ThingsModelProvider(PackOutput output) {
        super(output, AE2LegacyAddons.MOD_ID);
    }

    // Other providers share the namespace: each one generates only its own models, so none checks the others'.
    @NotNull
    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @NotNull
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(@NotNull BlockModelGenerators blockModels, @NotNull ItemModelGenerators itemModels) {
        inscriber(blockModels, AE2ThingsBlocks.ADVANCED_INSCRIBER.block());
        inscriber(blockModels, AE2ThingsBlocks.MEGA_ADVANCED_INSCRIBER.block());
        inscriber(blockModels, MEGABlocks.EXTENDED_INSCRIBER.block());
        inscriber(blockModels, MEGABlocks.MEGA_EXTENDED_INSCRIBER.block());
        inscriber(blockModels, MEGABlocks.MEGA_ADVANCED_EXTENDED_INSCRIBER.block());
        chamber(blockModels, AE2ThingsBlocks.CRYSTAL_GROWTH_CHAMBER.block());
        chamber(blockModels, AE2ThingsBlocks.MEGA_CRYSTAL_GROWTH_CHAMBER.block());
        itemModels.generateFlatItem(AE2ThingsBlocks.UNIVERSAL_PRESS.asItem(), ModelTemplates.FLAT_ITEM);
    }

    // AE2's inscriber with this block's texture, in each of AE2's 24 orientations (facing and spin), as AE2's.
    private static void inscriber(BlockModelGenerators blockModels, Block block) {
        var texture = new Material(AE2LegacyAddons.id("block/" + blockId(block)));
        var textures = new TextureMapping().put(BASE, texture).put(TextureSlot.PARTICLE, texture);
        var model = INSCRIBER.create(block, textures, blockModels.modelOutput);

        var orientations = PropertyDispatch.modifyUnbaked(BlockStateProperties.FACING, IOrientationStrategy.SPIN)
                .generate((facing, spin) -> {
                    var orientation = BlockOrientation.get(facing, spin);
                    return UnbakedMutator.builder()
                            .add(
                                    SingleSpinnableVariant.Unbaked.class,
                                    unbaked -> new SingleSpinnableVariant.Unbaked(
                                            orient(unbaked.variant(), orientation)))
                            .build();
                });
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block, ModelSubProvider.plainSpinnableVariant(model))
                        .withUnbaked(orientations));
        blockModels.registerSimpleItemModel(block, model);
    }

    // AE2's ModelSubProvider#applyOrientation (protected there).
    private static SpinnableVariant orient(SpinnableVariant variant, BlockOrientation orientation) {
        return variant
                .withXRot(quadrant(orientation.getAngleX()))
                .withYRot(quadrant(orientation.getAngleY()))
                .withZRot(quadrant(orientation.getAngleZ()));
    }

    private static Quadrant quadrant(int angle) {
        return switch (angle % 360) {
            case 0 -> Quadrant.R0;
            case 90 -> Quadrant.R90;
            case 180 -> Quadrant.R180;
            case 270 -> Quadrant.R270;
            default -> throw new IllegalArgumentException("Invalid angle: " + angle);
        };
    }

    // A column: the top above and below, the sides lit while growing (AE2 Things' models).
    private static void chamber(BlockModelGenerators blockModels, Block block) {
        var id = AE2LegacyAddons.id("block/" + blockId(block));
        var top = new Material(id.withSuffix("/top"));
        var off = ModelTemplates.CUBE_COLUMN.create(
                block, TextureMapping.column(new Material(id.withSuffix("/side_off")), top), blockModels.modelOutput);
        var on = ModelTemplates.CUBE_COLUMN.createWithSuffix(
                block,
                "_on",
                TextureMapping.column(new Material(id.withSuffix("/side_on")), top),
                blockModels.modelOutput);

        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(CrystalGrowthChamberBlock.WORKING)
                        .select(false, BlockModelGenerators.plainVariant(off))
                        .select(true, BlockModelGenerators.plainVariant(on))));
        blockModels.registerSimpleItemModel(block, off);
    }

    private static String blockId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    @NotNull
    @Override
    public String getName() {
        return "AE2 Things Machine Models";
    }
}
