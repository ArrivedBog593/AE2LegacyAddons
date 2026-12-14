package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.client;

import appeng.client.api.AEKeyRenderer;
import appeng.client.gui.style.Blitter;
import appeng.util.Platform;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.ChemicalKey;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws chemicals in ME terminals and on storage monitors: the chemical's own texture in its tint, like Mekanism shows
 * it, and drawn the way AE2 draws fluids.
 */
public final class ChemicalKeyRenderer implements AEKeyRenderer<ChemicalKey, ChemicalKeyRenderer.RenderState> {
    private static TextureAtlasSprite sprite(ChemicalKey key) {
        return Minecraft.getInstance()
                .getAtlasManager()
                .getAtlasOrThrow(AtlasIds.BLOCKS)
                .getSprite(key.getChemical().getIcon());
    }

    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphicsExtractor guiGraphics, int x, int y, ChemicalKey what) {
        Blitter.sprite(sprite(what))
                .colorRgb(what.getChemical().getTint())
                // Like fluids: most chemical textures are see-through, but the slot should not be.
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
    public void extract(RenderState state, ChemicalKey what, @Nullable Level level, int seed) {
        state.sprite = sprite(what);
        state.color = what.getChemical().getTint();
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
        var color = ARGB.opaque(state.color);

        // Solid, as for fluids: the see-through texture should not blend onto the monitor's screen.
        nodes.submitCustomGeometry(poseStack, RenderTypes.entitySolid(sprite.atlasLocation()), (pose, buffer) -> {
            buffer.addVertex(pose, x0, y1, 0)
                    .setColor(color)
                    .setUv(sprite.getU0(), sprite.getV1())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x1, y1, 0)
                    .setColor(color)
                    .setUv(sprite.getU1(), sprite.getV1())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x1, y0, 0)
                    .setColor(color)
                    .setUv(sprite.getU1(), sprite.getV0())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
            buffer.addVertex(pose, x0, y0, 0)
                    .setColor(color)
                    .setUv(sprite.getU0(), sprite.getV0())
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(lightCoords)
                    .setNormal(0, 0, 1);
        });

        poseStack.popPose();
    }

    @Override
    public List<Component> getTooltip(ChemicalKey what) {
        var tooltip = new ArrayList<Component>();
        tooltip.add(what.getDisplayName());
        // Mekanism's own lines: radioactivity, coolant, fuel...
        what.toStack(1).appendHoverText(Item.TooltipContext.EMPTY, tooltip, TooltipFlag.NORMAL);

        // Like AE2 for fluids: name the mod, unless the last line already does.
        var modName = Platform.formatModName(what.getModId());
        if (!tooltip.getLast().getString().equals(modName)) {
            tooltip.add(Component.literal(modName));
        }
        return tooltip;
    }

    public static final class RenderState {
        private int color;
        // Set by extract, which always runs before submit.
        @Nullable
        private TextureAtlasSprite sprite;
    }
}
