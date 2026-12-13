package com.github.arrivedbog593.ae2legacyaddons.item.cell;

import appeng.api.stacks.GenericStack;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record PortableCellWorkbenchTooltipComponent(List<GenericStack> config, ItemStack cell, boolean hasMoreConfig)
        implements TooltipComponent {}
