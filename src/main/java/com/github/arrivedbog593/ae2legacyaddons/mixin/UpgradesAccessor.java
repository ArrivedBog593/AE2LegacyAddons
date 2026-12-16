package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.upgrades.Upgrades;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** AE2's registered upgrade cards (the keys), which its API does not list: see {@link InterfaceLogicMixin}. */
@Mixin(Upgrades.class)
public interface UpgradesAccessor {
    @Accessor("ASSOCIATIONS")
    static Map<Item, ?> ae2legacyaddons$getAssociations() {
        throw new AssertionError();
    }
}
