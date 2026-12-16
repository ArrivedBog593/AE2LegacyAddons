package com.github.arrivedbog593.ae2legacyaddons.misc;

import appeng.api.stacks.AEKeyType;

import java.util.function.ToIntFunction;

/**
 * An AE2 generic inventory whose slots can hold more than usual (see the GenericStackInv mixin): its per-slot capacity
 * of each key type, and the stack size of items, times a multiplier. For oversize interfaces, like ExtendedAE's.
 */
public interface OversizeInventory {
    /** Multiplies every slot's capacity from now on, by the given multiplier of each key type (1 or more). */
    void ae2legacyaddons$setSlotMultiplier(ToIntFunction<AEKeyType> multiplier);
}
