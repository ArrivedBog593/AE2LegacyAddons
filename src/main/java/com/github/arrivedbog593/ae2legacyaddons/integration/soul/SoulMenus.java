package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.menu.implementations.MenuTypeBuilder;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** The soul blocks' menus. Registered only with the soul mods loaded (see {@link SoulIntegration#init}). */
public final class SoulMenus {
    static final DeferredRegister<MenuType<?>> DR = DeferredRegister.create(Registries.MENU, AE2LegacyAddons.MOD_ID);

    public static final Supplier<MenuType<SoulCollectorMenu>> SOUL_COLLECTOR = DR.register(
            "soul_collector",
            () -> MenuTypeBuilder.create(SoulCollectorMenu::new, SoulCollectorBlockEntity.class)
                    .buildUnregistered(AE2LegacyAddons.id("soul_collector")));

    public static final Supplier<MenuType<SoulBroadcastMenu>> SOUL_BROADCAST = DR.register(
            "soul_broadcast",
            () -> MenuTypeBuilder.create(SoulBroadcastMenu::new, SoulBroadcastBlockEntity.class)
                    .buildUnregistered(AE2LegacyAddons.id("soul_broadcast")));

    private SoulMenus() {}
}
