package com.github.arrivedbog593.ae2legacyaddons.integration.botania.client;

import appeng.client.api.AEKeyRenderer;
import appeng.client.gui.style.Blitter;
import appeng.util.Platform;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaKey;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Draws mana in ME terminals and on storage monitors: the water of a Mana Pool, drawn the way AE2 draws fluids.
 * Adapted from Applied Botanics' {@code ManaRenderer}.
 */
public final class ManaKeyRenderer implements AEKeyRenderer<ManaKey, ManaKeyRenderer.RenderState> {
    private static final Identifier MANA_WATER = Identifier.fromNamespaceAndPath("botania", "block/mana_water");

    private static TextureAtlasSprite sprite() {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(MANA_WATER);
    }

    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int x, int y, ManaKey what) {
        Blitter.sprite(sprite())
                // Like fluids: the water is see-through, but the slot should not be.
                .blending(false)
                .dest(x, y, 16, 16)
                .blit(guiGraphics);
    }

    @Override
    public Class<RenderState> stateClass() {
        return RenderState.class;
    }

    @Override
    public RenderState createState() {
        return new RenderState();
    }

    @Override
    public void extract(RenderState state, ManaKey what, @Nullable Level level, int seed) {
        state.sprite = sprite();
    }

    @Override
    public void submit(PoseStack poseStack, RenderState state, SubmitNodeCollector nodes, int lightCoords) {
        var sprite = state.sprite;
        if (sprite == null) {
            return;
        }
        poseStack.pushPose();
        // Out of the block face a bit, against z-fighting.
        poseStack.translate(0, 0, 0.01f);
        // y is flipped here.
        var x0 = -1 / 2f;
        var y0 = 1 / 2f;
        var x1 = 1 / 2f;
        var y1 = -1 / 2f;
        nodes.submitCustomGeometry(poseStack, RenderTypes.entitySolid(sprite.atlasLocation()), (pose, buffer) -> {
            buffer.addVertex(pose, x0, y1, 0)
                    .setColor(-1)
                    .setUv(sprite.getU0(), sprite.getV1())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x1, y1, 0)
                    .setColor(-1)
                    .setUv(sprite.getU1(), sprite.getV1())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x1, y0, 0)
                    .setColor(-1)
                    .setUv(sprite.getU1(), sprite.getV0())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x0, y0, 0)
                    .setColor(-1)
                    .setUv(sprite.getU0(), sprite.getV0())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
        });
        poseStack.popPose();
    }

    // Like AE2 for fluids: the name, then the mod's (Botania Revived), which JEI then does not add again.
    @Override
    public List<Component> getTooltip(ManaKey what) {
        return List.of(what.getDisplayName(), Component.literal(Platform.formatModName(what.getModId())));
    }

    public static final class RenderState {
        // Set by extract, which always runs before submit.
        private @Nullable TextureAtlasSprite sprite;
    }
}
