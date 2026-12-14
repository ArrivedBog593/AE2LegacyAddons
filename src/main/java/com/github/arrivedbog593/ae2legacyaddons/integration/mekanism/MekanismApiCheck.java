package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Whether the installed Mekanism has the chemical API this integration is written against: the 1.21.1 one, which
 * Modern Mekanism keeps on 26.1.2. Other 26.1.2 ports (Mekanism: Version Locked) carry the official Mekanism's new
 * chemical API instead, on NeoForge's transfer API, under the same mod id; with them the integration stays off rather
 * than crash.
 *
 * <p>Refers to no Mekanism class, so it can run whatever Mekanism is installed, if any.
 */
public final class MekanismApiCheck {
    private static final Logger LOG = LogUtils.getLogger();
    // Only in the new chemical API.
    private static final String NEW_API_CLASS = "mekanism.api.chemical.ChemicalResource";
    // Only in the 1.21.1 one.
    private static final String SUPPORTED_API_CLASS = "mekanism.api.chemical.IMekanismChemicalHandler";

    @Nullable
    private static volatile Boolean supported;

    private MekanismApiCheck() {}

    public static boolean isSupported() {
        var result = supported;
        if (result == null) {
            result = check();
            supported = result;
        }
        return result;
    }

    private static boolean check() {
        if (!ModList.get().isLoaded("mekanism")) {
            return false;
        }

        var supportedApi = exists(SUPPORTED_API_CLASS) && !exists(NEW_API_CLASS);
        if (!supportedApi) {
            var version = ModList.get()
                    .getModContainerById("mekanism")
                    .map(container -> container.getModInfo().getVersion().toString())
                    .orElse("?");
            LOG.warn(
                    "The installed Mekanism ({}) has a chemical API AE2 Legacy Addons does not support; chemicals stay "
                            + "out of the ME network. Use Modern Mekanism for chemical storage.",
                    version);
        }
        return supportedApi;
    }

    // Looks the class up without initializing it.
    private static boolean exists(String className) {
        try {
            Class.forName(className, false, MekanismApiCheck.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }
}
