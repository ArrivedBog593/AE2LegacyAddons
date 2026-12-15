package com.github.arrivedbog593.ae2legacyaddons.integration.soul.client;

import appeng.client.render.AERenderTypes;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.BroadcastConnectToolItem;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulBroadcastBlockEntity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * While the player holds a Broadcast Connect Tool with a Soul Broadcast selected, boxes over: that broadcast (green), the
 * machines linked to it (yellow) and the machines linked to other broadcasts (red). And, for a while, tool or not, over
 * the machines picked in a Soul Broadcast's list (light blue: {@link #toggleFocus}). Drawn like AE2's area overlays
 * (its {@code AreaOverlayRenderer}), with its render types. As Applied Soul's {@code HighlightRendererEvent} (MIT,
 * Y_Xiao233).
 */
public final class BroadcastHighlightRenderer {
    private static final int SELECTED = 0x1AFF33;
    private static final int LINKED = 0xFFE60A;
    private static final int OTHERS = 0xFF140A;
    private static final int FOCUSED = 0x33CCFF;
    private static final long FOCUS_MILLIS = 30_000;
    private static final int FACE_ALPHA = 0x55;
    private static final float LINE_WIDTH = 3f;

    private record Highlight(AABB box, int color) {}

    // The machines picked in a Soul Broadcast's list, and until when they stay highlighted.
    private static final Map<GlobalPos, Long> FOCUS = new HashMap<>();

    /** Highlights the machine for a while, or stops highlighting it if it was. */
    public static void toggleFocus(GlobalPos machine) {
        if (FOCUS.remove(machine) == null) {
            FOCUS.put(machine, System.currentTimeMillis() + FOCUS_MILLIS);
        }
    }

    public static boolean isFocused(GlobalPos machine) {
        var until = FOCUS.get(machine);
        return until != null && until > System.currentTimeMillis();
    }

    @SubscribeEvent
    public void render(RenderLevelStageEvent.AfterWeather event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var level = minecraft.level;
        if (player == null || level == null) {
            return;
        }

        var highlights = new ArrayList<Highlight>();
        var target = BroadcastConnectToolItem.getTarget(player.getMainHandItem());
        if (target != null && target.dimension().equals(level.dimension())
                && level.getBlockEntity(target.pos()) instanceof SoulBroadcastBlockEntity selected) {
            highlights.add(new Highlight(box(target.pos()), SELECTED));
            for (var broadcast : SoulBroadcastBlockEntity.clientBroadcasts()) {
                if (broadcast.getLevel() != level || broadcast.isRemoved()) {
                    continue;
                }
                for (var machine : broadcast.getMachines()) {
                    highlights.add(new Highlight(box(machine), broadcast == selected ? LINKED : OTHERS));
                }
            }
        }

        var now = System.currentTimeMillis();
        FOCUS.values().removeIf(until -> until <= now);
        for (var machine : FOCUS.keySet()) {
            if (machine.dimension().equals(level.dimension())) {
                highlights.add(new Highlight(box(machine.pos()), FOCUSED));
            }
        }
        if (highlights.isEmpty()) {
            return;
        }

        var buffers = minecraft.renderBuffers().bufferSource();
        var poseStack = event.getPoseStack();
        poseStack.pushPose();
        var camera = minecraft.gameRenderer.getMainCamera().position();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        var pose = poseStack.last().pose();

        var faces = buffers.getBuffer(AERenderTypes.AREA_OVERLAY_FACE);
        for (var highlight : highlights) {
            faces(faces, pose, highlight.box(), highlight.color());
        }
        var lines = buffers.getBuffer(AERenderTypes.AREA_OVERLAY_LINE);
        for (var highlight : highlights) {
            edges(lines, pose, highlight.box(), highlight.color());
        }

        poseStack.popPose();
        buffers.endBatch(AERenderTypes.AREA_OVERLAY_FACE);
        buffers.endBatch(AERenderTypes.AREA_OVERLAY_LINE);
    }

    private static AABB box(BlockPos pos) {
        return new AABB(pos).inflate(0.01);
    }

    private static void faces(VertexConsumer buffer, Matrix4f pose, AABB box, int color) {
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;
        quad(buffer, pose, color, 0, -1, 0, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        quad(buffer, pose, color, 0, 1, 0, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        quad(buffer, pose, color, 0, 0, -1, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        quad(buffer, pose, color, 0, 0, 1, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        quad(buffer, pose, color, -1, 0, 0, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        quad(buffer, pose, color, 1, 0, 0, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
    }

    private static void quad(VertexConsumer buffer, Matrix4f pose, int color, float nx, float ny, float nz,
            float... corners) {
        for (var i = 0; i < corners.length; i += 3) {
            buffer.addVertex(pose, corners[i], corners[i + 1], corners[i + 2])
                    .setColor(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, FACE_ALPHA)
                    .setNormal(nx, ny, nz);
        }
    }

    private static void edges(VertexConsumer buffer, Matrix4f pose, AABB box, int color) {
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ;
        float x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;
        // Along X, Y and Z.
        for (var y : new float[] {y1, y2}) {
            for (var z : new float[] {z1, z2}) {
                line(buffer, pose, color, x1, y, z, x2, y, z);
            }
        }
        for (var x : new float[] {x1, x2}) {
            for (var z : new float[] {z1, z2}) {
                line(buffer, pose, color, x, y1, z, x, y2, z);
            }
        }
        for (var x : new float[] {x1, x2}) {
            for (var y : new float[] {y1, y2}) {
                line(buffer, pose, color, x, y, z1, x, y, z2);
            }
        }
    }

    private static void line(VertexConsumer buffer, Matrix4f pose, int color,
            float x1, float y1, float z1, float x2, float y2, float z2) {
        float nx = x2 - x1, ny = y2 - y1, nz = z2 - z1;
        var length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= length;
        ny /= length;
        nz /= length;
        for (var end = 0; end < 2; end++) {
            buffer.addVertex(pose, end == 0 ? x1 : x2, end == 0 ? y1 : y2, end == 0 ? z1 : z2)
                    .setColor(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, 0xFF)
                    .setNormal(nx, ny, nz)
                    .setLineWidth(LINE_WIDTH);
        }
    }
}
