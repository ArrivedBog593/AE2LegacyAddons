package com.github.arrivedbog593.ae2legacyaddons.definition;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Texts of AE2 Things' machines (the inscribers and the Crystal Growth Chambers) and the Universal Inscriber Press. */
public enum AE2ThingsTexts {
    InscribingJob("gui.ae2legacyaddons.InscribingJob"),
    PreviousInscribingJob("gui.ae2legacyaddons.PreviousInscribingJob"),
    NextInscribingJob("gui.ae2legacyaddons.NextInscribingJob"),
    TopPressLocked("gui.ae2legacyaddons.TopPressLocked"),
    TopPressUnlocked("gui.ae2legacyaddons.TopPressUnlocked"),
    BottomPressLocked("gui.ae2legacyaddons.BottomPressLocked"),
    BottomPressUnlocked("gui.ae2legacyaddons.BottomPressUnlocked"),
    PressLockedHint("gui.ae2legacyaddons.PressLockedHint"),
    PressUnlockedHint("gui.ae2legacyaddons.PressUnlockedHint"),
    InscribingJobs("gui.tooltips.ae2legacyaddons.InscribingJobs"),
    GrowthRows("gui.tooltips.ae2legacyaddons.GrowthRows"),
    CrystalGrowth("gui.ae2legacyaddons.CrystalGrowth"),
    NeverWearsOut("gui.ae2legacyaddons.NeverWearsOut"),
    UniversalPressHint("gui.tooltips.ae2legacyaddons.UniversalPressHint"),
    SlotBuddingBest("gui.tooltips.ae2legacyaddons.SlotBuddingBest"),
    SlotBase("gui.tooltips.ae2legacyaddons.SlotBase"),
    SlotBaseHint("gui.tooltips.ae2legacyaddons.SlotBaseHint"),
    SlotCatalyst("gui.tooltips.ae2legacyaddons.SlotCatalyst"),
    SlotCatalystHint("gui.tooltips.ae2legacyaddons.SlotCatalystHint"),
    Catalyst("gui.ae2legacyaddons.Catalyst"),
    DamagedRecycle("gui.tooltips.ae2legacyaddons.DamagedRecycle"),
    DamagedKeep("gui.tooltips.ae2legacyaddons.DamagedKeep"),
    DamagedConsume("gui.tooltips.ae2legacyaddons.DamagedConsume"),
    ChargeOutput("gui.ae2legacyaddons.ChargeOutput"),
    ChargeOutputOn("gui.tooltips.ae2legacyaddons.ChargeOutputOn"),
    ChargeOutputOff("gui.tooltips.ae2legacyaddons.ChargeOutputOff"),
    RefillCatalyst("gui.ae2legacyaddons.RefillCatalyst"),
    RefillCatalystOn("gui.tooltips.ae2legacyaddons.RefillCatalystOn"),
    RefillCatalystOff("gui.tooltips.ae2legacyaddons.RefillCatalystOff");

    private final String key;

    AE2ThingsTexts(String key) {
        this.key = key;
    }

    public String getTranslationKey() {
        return key;
    }

    public MutableComponent text(Object... args) {
        return Component.translatable(key, args);
    }
}
