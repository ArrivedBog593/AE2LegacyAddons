package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.menu.implementations.MenuTypeBuilder;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.CrystalGrowthChamberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.menu.CrystalGrowthChamberMenu;
import com.github.arrivedbog593.ae2legacyaddons.menu.MultiInscriberMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** The menus of AE2 Things' machines: one type per machine, for its title and screen. */
public final class AE2ThingsMenus {
    static final DeferredRegister<MenuType<?>> DR = DeferredRegister.create(Registries.MENU, AE2LegacyAddons.MOD_ID);

    public static final Supplier<MenuType<MultiInscriberMenu>> ADVANCED_INSCRIBER = inscriber("advanced_inscriber");
    public static final Supplier<MenuType<MultiInscriberMenu>> MEGA_ADVANCED_INSCRIBER =
            inscriber("mega_advanced_inscriber");
    public static final Supplier<MenuType<CrystalGrowthChamberMenu>> CRYSTAL_GROWTH_CHAMBER =
            chamber("crystal_growth_chamber");
    public static final Supplier<MenuType<CrystalGrowthChamberMenu>> MEGA_CRYSTAL_GROWTH_CHAMBER =
            chamber("mega_crystal_growth_chamber");

    private AE2ThingsMenus() {}

    /** An inscriber menu type under this id. Also for the Extended Inscribers, in their own register. */
    public static MenuType<MultiInscriberMenu> inscriberType(String id) {
        return MenuTypeBuilder.create(
                        MultiInscriberMenu::new, MultiInscriberBlockEntity.class)
                .buildUnregistered(AE2LegacyAddons.id(id));
    }

    private static Supplier<MenuType<MultiInscriberMenu>> inscriber(String id) {
        return DR.register(id, () -> inscriberType(id));
    }

    private static Supplier<MenuType<CrystalGrowthChamberMenu>> chamber(String id) {
        return DR.register(
                id,
                () -> MenuTypeBuilder.create(
                                CrystalGrowthChamberMenu::new, CrystalGrowthChamberBlockEntity.class)
                        .buildUnregistered(AE2LegacyAddons.id(id)));
    }
}
