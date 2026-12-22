package com.github.arrivedbog593.ae2legacyaddons.client.render;

import appeng.api.orientation.BlockOrientation;
import appeng.recipes.handlers.InscriberProcessType;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.InscriberJob;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;

/**
 * The inside of the inscriber family's blocks: the presses coming down and the items of the jobs, as AE2's inscriber
 * shows them. Adapted from AE2's {@code InscriberRenderer} (LGPL-3.0); the grid of jobs from ExtendedAE 1.21.1's
 * {@code ExInscriberTESR} (GlodBlock, LGPL-3.0).
 * <ul>
 * <li>One job: as AE2's.</li>
 * <li>Several: up to four jobs at half size in a 2x2 grid, as ExtendedAE's Extended Inscriber did. The 16-job ones
 * show the first four jobs that have something to make (ours), the others the first four that hold anything.</li>
 * <li>The presses are one pair for the whole block. At AE2's speed they come down when a shown job finishes, as
 * AE2's; the fast ones (AE2 Things had no animation) when a shown job makes an item, over no more than an item takes,
 * so that they keep pace when the jobs work on and come down once a finished item when cranked (ours).</li>
 * </ul>
 */
@NullMarked
public class MultiInscriberRenderer
        implements BlockEntityRenderer<MultiInscriberBlockEntity, MultiInscriberRenderer.State> {
    private static final float ITEM_RENDER_SCALE = 1.0f / 1.2f;
    // ExtendedAE's grid: the four jobs in the corners, at half size.
    private static final float GRID_OFFSET = 0.1875f;
    private static final float GRID_SCALE = 0.5f;
    private static final float[][] GRID = {
        {-GRID_OFFSET, -GRID_OFFSET}, {GRID_OFFSET, -GRID_OFFSET},
        {-GRID_OFFSET, GRID_OFFSET}, {GRID_OFFSET, GRID_OFFSET}
    };
    // AE2's press: 800 ms, the item made half way.
    private static final long SMASH_MILLIS = 800;
    private static final SpriteId TEXTURE_INSIDE =
            Sheets.BLOCKS_MAPPER.apply(Identifier.fromNamespaceAndPath("ae2", "inscriber_inside"));

    private final ItemModelResolver itemModelResolver;
    private final SpriteGetter sprites;

    public MultiInscriberRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
        sprites = context.sprites();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            MultiInscriberBlockEntity be,
            State state,
            float partialTicks,
            Vec3 cameraPos,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);
        var level = be.getLevel();
        state.frontLightCoords = level != null
                ? LevelRenderer.getLightCoords(level, be.getBlockPos().relative(be.getFront()))
                : LightCoordsUtil.FULL_BRIGHT;
        state.orientation = BlockOrientation.get(be);
        state.grid = be.getJobCount() > 1;

        var shown = shownJobs(be);
        var fast = be.getSpeed() == MultiInscriberBlockEntity.Speed.FAST;
        var millis = fast ? fastSmashMillis(be) : SMASH_MILLIS;
        var press = 0.0f;
        long latestSmash = -1;
        for (var i = 0; i < state.jobs.length; i++) {
            var items = state.jobs[i];
            if (i >= shown.length) {
                items.clear();
                continue;
            }
            var job = be.getJob(shown[i]);
            var relative = smashProgress(job, fast, millis);
            if (relative > 0 && job.getSmashStart() > latestSmash) {
                latestSmash = job.getSmashStart();
                press = relative;
            }
            extractJob(job, relative, items, level);
        }
        state.progress = ease(press);
    }

    // The jobs to show: the only one, the four of a 4-job one, or the first four of a 16-job one with something to
    // make (then with anything at all, to fill the grid).
    private static int[] shownJobs(MultiInscriberBlockEntity be) {
        var count = be.getJobCount();
        if (count <= 4) {
            var all = new int[count];
            for (var i = 0; i < count; i++) {
                all[i] = i;
            }
            return all;
        }
        var shown = new int[4];
        var found = 0;
        for (var i = 0; i < count && found < 4; i++) {
            if (!be.getJob(i).getInput().isEmpty()) {
                shown[found++] = i;
            }
        }
        for (var i = 0; i < count && found < 4; i++) {
            if (be.getJob(i).getInput().isEmpty() && holdsAnything(be.getJob(i))) {
                shown[found++] = i;
            }
        }
        return Arrays.copyOf(shown, found);
    }

    private static boolean holdsAnything(InscriberJob job) {
        var inv = job.getInventory();
        for (var i = 0; i < inv.size(); i++) {
            if (!inv.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // The fast ones bring the press down after each item, as AE2's after its processing, but over no more than the
    // time an item takes, so that it is back up for the next one: 50 ms a tick.
    private static long fastSmashMillis(MultiInscriberBlockEntity be) {
        var cycle = be.getAnimationCycle();
        return cycle <= 0 ? SMASH_MILLIS : Math.min(SMASH_MILLIS, cycle * 50L);
    }

    // 0 to 2 over the given time after the press started coming down (down, then up), 0 otherwise. The fast ones make
    // the item at once and have no smashing state: only the time tells.
    private static float smashProgress(InscriberJob job, boolean fast, long millis) {
        if (!fast && !job.isSmashing()) {
            return 0;
        }
        var elapsed = System.currentTimeMillis() - job.getSmashStart();
        return elapsed >= millis ? 0 : elapsed / (millis / 2.0f);
    }

    // AE2's: down with an overshoot, then back up slowly.
    private static float ease(float relative) {
        return relative > 1.0f ? 1.0f - easeDecompressMotion(relative - 1.0f) : easeCompressMotion(relative);
    }

    // As AE2's: the input and presses while the press comes down, the result once it goes back up (the presses go
    // with it when a pressing recipe uses them up).
    private void extractJob(InscriberJob job, float relative, JobItems items, @Nullable Level level) {
        var inv = job.getInventory();
        var held = (job.getTop().isEmpty() ? 0 : 1) + (job.getBottom().isEmpty() ? 0 : 1)
                + (job.getInput().isEmpty() ? 0 : 1);

        boolean renderPresses;
        ItemStack middle;
        if (relative > 1.0f || held == 0) {
            renderPresses = false;
            middle = inv.getStackInSlot(3);
            if (middle.isEmpty()) {
                var task = job.findDisplayedTask();
                if (task != null) {
                    renderPresses = task.getProcessType() == InscriberProcessType.INSCRIBE;
                    middle = task.result().create();
                }
            }
        } else {
            renderPresses = true;
            middle = job.getInput();
        }

        itemModelResolver.updateForTopItem(items.middle, middle, ItemDisplayContext.ON_SHELF, level, null, 0);
        if (renderPresses) {
            itemModelResolver.updateForTopItem(
                    items.top, job.getTop(), ItemDisplayContext.ON_SHELF, level, null, 0);
            itemModelResolver.updateForTopItem(
                    items.bottom, job.getBottom(), ItemDisplayContext.ON_SHELF, level, null, 0);
        } else {
            items.top.clear();
            items.bottom.clear();
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector nodes, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(state.orientation.getQuaternion());
        poseStack.translate(-0.5F, -0.5F, -0.5F);

        var sprite = sprites.get(TEXTURE_INSIDE);
        var light = state.frontLightCoords;
        var press = 0.2f - state.progress / 5.0f;

        nodes.submitCustomGeometry(
                poseStack,
                Sheets.translucentBlockItemSheet(),
                (pose, buffer) -> stamps(buffer, pose, sprite, press, light));

        for (var i = 0; i < state.jobs.length; i++) {
            var items = state.jobs[i];
            var x = state.grid ? GRID[i][0] : 0;
            var z = state.grid ? GRID[i][1] : 0;
            var scale = state.grid ? GRID_SCALE : 1;
            item(poseStack, items.middle, x, 0, z, scale, light, nodes);
            item(poseStack, items.top, x, press, z, scale, light, nodes);
            item(poseStack, items.bottom, x, -press, z, scale, light, nodes);
        }

        poseStack.popPose();
    }

    // AE2's two stamps, the top one press above the middle and the bottom one press below.
    private static void stamps(
            VertexConsumer buffer, PoseStack.Pose pose, TextureAtlasSprite sprite, float press, int light) {
        var overlay = OverlayTexture.NO_OVERLAY;
        var middle = 0.5f + 0.02f;
        final var twoPx = 2.0f / 16.0f;
        final var base = 0.4f;

        // Bottom of the top stamp
        addVertex(buffer, pose, sprite, twoPx, middle + press, twoPx, 0.875f, 0.125f, overlay, light, Direction.DOWN);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle + press, twoPx, 0.125f, 0.125f, overlay, light,
                Direction.DOWN);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle + press, 1 - twoPx, 0.125f, 0.875f, overlay, light,
                Direction.DOWN);
        addVertex(buffer, pose, sprite, twoPx, middle + press, 1 - twoPx, 0.875f, 0.875f, overlay, light,
                Direction.DOWN);

        // Front of the top stamp
        addVertex(buffer, pose, sprite, twoPx, middle + base, twoPx, 0.125f, 0.125f - (press - base), overlay, light,
                Direction.NORTH);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle + base, twoPx, 0.875f, 0.125f - (press - base), overlay,
                light, Direction.NORTH);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle + press, twoPx, 0.875f, 0.125f, overlay, light,
                Direction.NORTH);
        addVertex(buffer, pose, sprite, twoPx, middle + press, twoPx, 0.125f, 0.125f, overlay, light,
                Direction.NORTH);

        // Rear of the top stamp
        addVertex(buffer, pose, sprite, twoPx, middle + base, 1 - twoPx, 0.125f, 0.125f - (press - base), overlay,
                light, Direction.SOUTH);
        addVertex(buffer, pose, sprite, twoPx, middle + press, 1 - twoPx, 0.125f, 0.125f, overlay, light,
                Direction.SOUTH);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle + press, 1 - twoPx, 0.875f, 0.125f, overlay, light,
                Direction.SOUTH);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle + base, 1 - twoPx, 0.875f, 0.125f - (press - base), overlay,
                light, Direction.SOUTH);

        // Top of the bottom stamp
        middle -= 2.0f * 0.02f;
        addVertex(buffer, pose, sprite, 1 - twoPx, middle - press, twoPx, 0.875f, 0.125f, overlay, light,
                Direction.UP);
        addVertex(buffer, pose, sprite, twoPx, middle - press, twoPx, 0.125f, 0.125f, overlay, light, Direction.UP);
        addVertex(buffer, pose, sprite, twoPx, middle - press, 1 - twoPx, 0.125f, 0.875f, overlay, light,
                Direction.UP);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle - press, 1 - twoPx, 0.875f, 0.875f, overlay, light,
                Direction.UP);

        // Front of the bottom stamp
        addVertex(buffer, pose, sprite, 1 - twoPx, middle - base, twoPx, 0.125f, 0.125f - (press - base), overlay,
                light, Direction.NORTH);
        addVertex(buffer, pose, sprite, twoPx, middle - base, twoPx, 0.875f, 0.125f - (press - base), overlay, light,
                Direction.NORTH);
        addVertex(buffer, pose, sprite, twoPx, middle - press, twoPx, 0.875f, 0.125f, overlay, light,
                Direction.NORTH);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle - press, twoPx, 0.125f, 0.125f, overlay, light,
                Direction.NORTH);

        // Rear of the bottom stamp
        addVertex(buffer, pose, sprite, twoPx, middle - press, 1 - twoPx, 0.875f, 0.125f, overlay, light,
                Direction.SOUTH);
        addVertex(buffer, pose, sprite, twoPx, middle - base, 1 - twoPx, 0.875f, 0.125f - (press - base), overlay,
                light, Direction.SOUTH);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle - base, 1 - twoPx, 0.125f, 0.125f - (press - base), overlay,
                light, Direction.SOUTH);
        addVertex(buffer, pose, sprite, 1 - twoPx, middle - press, 1 - twoPx, 0.125f, 0.125f, overlay, light,
                Direction.SOUTH);
    }

    private static void addVertex(
            VertexConsumer buffer,
            PoseStack.Pose pose,
            TextureAtlasSprite sprite,
            float x,
            float y,
            float z,
            float u,
            float v,
            int overlay,
            int light,
            Direction front) {
        buffer.addVertex(pose, x, y, z);
        buffer.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        buffer.setUv(sprite.getU(u), sprite.getV(v));
        buffer.setOverlay(overlay);
        buffer.setLight(light);
        buffer.setNormal(pose, front.getStepX(), front.getStepY(), front.getStepZ());
    }

    // An item lying flat in the middle, as AE2's (half the size of a block's model), moved for the grid.
    private static void item(
            PoseStack poseStack,
            ItemStackRenderState stack,
            float x,
            float y,
            float z,
            float scale,
            int light,
            SubmitNodeCollector nodes) {
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5f + x, 0.5f + y, 0.5f + z);
        poseStack.mulPose(new Quaternionf().rotationX(Mth.DEG_TO_RAD * 90));
        poseStack.scale(ITEM_RENDER_SCALE * scale, ITEM_RENDER_SCALE * scale, ITEM_RENDER_SCALE * scale);
        poseStack.scale(0.5f, 0.5f, 0.5f);
        stack.submit(poseStack, nodes, light, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    // See https://easings.net/#easeOutBack
    private static float easeCompressMotion(float x) {
        var c1 = 1.70158f;
        var c3 = c1 + 1;
        return (float) (1 + c3 * Math.pow(x - 1, 3) + c1 * Math.pow(x - 1, 2));
    }

    // See https://easings.net/#easeInQuint
    private static float easeDecompressMotion(float x) {
        return x * x * x * x * x;
    }

    public static class State extends BlockEntityRenderState {
        BlockOrientation orientation = BlockOrientation.NORTH_UP;
        float progress;
        int frontLightCoords;
        boolean grid;
        final JobItems[] jobs = {new JobItems(), new JobItems(), new JobItems(), new JobItems()};
    }

    static class JobItems {
        final ItemStackRenderState top = new ItemStackRenderState();
        final ItemStackRenderState middle = new ItemStackRenderState();
        final ItemStackRenderState bottom = new ItemStackRenderState();

        void clear() {
            top.clear();
            middle.clear();
            bottom.clear();
        }
    }
}
