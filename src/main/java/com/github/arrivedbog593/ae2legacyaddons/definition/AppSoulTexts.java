package com.github.arrivedbog593.ae2legacyaddons.definition;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * The texts of the soul integration (our Applied Soul); their English is in en_us.json, under the Applied Soul
 * section.
 */
public enum AppSoulTexts {
    // Broadcast Connect Tool: its tooltip and what it tells the player.
    BroadcastTarget("gui.ae2legacyaddons.BroadcastTarget"),
    BroadcastDimension("gui.ae2legacyaddons.BroadcastDimension"),
    BroadcastSelected("gui.ae2legacyaddons.BroadcastSelected"),
    BroadcastCleared("gui.ae2legacyaddons.BroadcastCleared"),
    BroadcastNeeded("gui.ae2legacyaddons.BroadcastNeeded"),
    BroadcastMissing("gui.ae2legacyaddons.BroadcastMissing"),
    BroadcastOtherDimension("gui.ae2legacyaddons.BroadcastOtherDimension"),
    MachineConnected("gui.ae2legacyaddons.MachineConnected"),
    MachineDisconnected("gui.ae2legacyaddons.MachineDisconnected"),
    MachineTaken("gui.ae2legacyaddons.MachineTaken"),
    MachineOutOfRange("gui.ae2legacyaddons.MachineOutOfRange"),
    MachineCannotAccelerate("gui.ae2legacyaddons.MachineCannotAccelerate"),
    // Soul Broadcast screen.
    BroadcastLinkedMachines("gui.ae2legacyaddons.BroadcastLinkedMachines"),
    BroadcastRange("gui.ae2legacyaddons.BroadcastRange"),
    BroadcastSoulCost("gui.ae2legacyaddons.BroadcastSoulCost"),
    BroadcastMachineList("gui.ae2legacyaddons.BroadcastMachineList"),
    BroadcastMachineUnloaded("gui.ae2legacyaddons.BroadcastMachineUnloaded"),
    BroadcastMachineDistance("gui.ae2legacyaddons.BroadcastMachineDistance"),
    BroadcastMachineHighlightHint("gui.ae2legacyaddons.BroadcastMachineHighlightHint"),
    BroadcastMachineUnlinkHint("gui.ae2legacyaddons.BroadcastMachineUnlinkHint"),
    // Soul Collector screen.
    CollectorLasers("gui.ae2legacyaddons.CollectorLasers"),
    CollectorRange("gui.ae2legacyaddons.CollectorRange"),
    CollectorCollected("gui.ae2legacyaddons.CollectorCollected"),
    // Soul Card tooltip.
    SoulCardMultiplier("gui.ae2legacyaddons.SoulCardMultiplier"),
    SoulCardHint("gui.ae2legacyaddons.SoulCardHint");

    private final String key;

    AppSoulTexts(String key) {
        this.key = key;
    }

    public MutableComponent text(Object... args) {
        return Component.translatable(key, args);
    }
}
