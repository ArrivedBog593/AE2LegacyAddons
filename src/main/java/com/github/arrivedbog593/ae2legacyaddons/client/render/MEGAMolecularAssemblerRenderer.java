package com.github.arrivedbog593.ae2legacyaddons.client.render;

import appeng.core.AEConfig;
import appeng.core.particles.ParticleTypes;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAMolecularAssemblerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Renders the item the MEGA Molecular Assembler just crafted, floating inside it, with crafting particles.
 * Adapted from AE2's {@code MolecularAssemblerRenderer} (LGPL-3.0).
 */
@NullMarked
public class MEGAMolecularAssemblerRenderer
        implements BlockEntityRenderer<MEGAMolecularAssemblerBlockEntity, MEGAMolecularAssemblerRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public MEGAMolecularAssemblerRenderer(BlockEntityRendererProvider.Context context) {
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            MEGAMolecularAssemblerBlockEntity be,
            State state,
            float partialTicks,
            Vec3 cameraPos,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);
        state.item.clear();

        var status = be.getAnimationStatus();
        if (status == null) {
            return;
        }

        if (!Minecraft.getInstance().isPaused()) {
            if (status.isExpired()) {
                be.setAnimationStatus(null);
            }
            status.setAccumulatedTicks(status.getAccumulatedTicks() + partialTicks);
            status.setTicksUntilParticles(status.getTicksUntilParticles() - partialTicks);
        }

        var stack = status.getIs();
        var level = be.getLevel();
        if (level != null && AEConfig.instance().isEnableEffects() && status.getTicksUntilParticles() <= 0) {
            status.setTicksUntilParticles(4);
            var center = be.getBlockPos().getCenter();
            for (var i = 0; i < (int) Math.ceil(status.getSpeed() / 5.0); i++) {
                level.addParticle(
                        new ItemParticleOption(ParticleTypes.CRAFTING, ItemStackTemplate.fromNonEmptyStack(stack)),
                        center.x,
                        center.y,
                        center.z,
                        0,
                        0,
                        0);
            }
        }

        itemModelResolver.updateForTopItem(
                state.item, stack, ItemDisplayContext.FIXED, level, null, (int) be.getBlockPos().asLong());
        state.blockItem = stack.getItem() instanceof BlockItem;
    }

    @Override
    public void submit(
            State state, PoseStack poseStack, SubmitNodeCollector nodes, CameraRenderState cameraRenderState) {
        poseStack.pushPose();
        poseStack.translate(0.5, state.blockItem ? 0.3 : 0.2, 0.5);
        state.item.submit(poseStack, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        boolean blockItem;
    }
}
