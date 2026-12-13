package com.github.arrivedbog593.ae2legacyaddons.client.render;

import appeng.api.orientation.BlockOrientation;
import appeng.client.api.renderer.parts.PartDynamicRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.joml.Vector3f;

public class CellDockRenderState extends PartDynamicRenderState {
    public final ItemStackRenderState cell = new ItemStackRenderState();
    public BlockOrientation orientation;
    public Vector3f ledColor;
}
