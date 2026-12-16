package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.core.localization.LocalizationEnum;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;

public enum MEGATranslations implements LocalizationEnum {
    AcceleratorThreads("Provides 4 co-processing threads per block."),
    ALot("A lot."),
    ClassicCellColours("MEGA: Classic Cell Colours", "pack"),
    ClassicCellColoursDesc("Old red-purple colours for both AE2 and MEGA cell tiers.", "pack"),
    Compression("Compression: %s"),
    CompressionCutoff("Bulk Compression Cutoff"),
    ConfigPage("Config (%s/%s)"),
    Cutoff("Cutoff: %s"),
    CraftingJob("Crafting Job %s of %s"),
    Contains("Contains: %s"),
    ContainsTraceUnits("Contains trace units!"),
    Disabled("Disabled"),
    Empty("Empty"),
    Enabled("Enabled"),
    FilterChemicalUnsupported("Filter chemical unsupported!"),
    MismatchedFilter("Mismatched filter! (%s)"),
    NotInstalled("%s not installed."),
    NextCraftingJob("Next Crafting Job"),
    NextPage("Next Page"),
    NotYetAvailable("Not yet available."),
    PartitionedFor("Partitioned for: %s"),
    PatternProviderGroup("ME Pattern Provider"),
    PatternsPage("Patterns (%s/%s)"),
    PreviousCraftingJob("Previous Crafting Job"),
    PreviousPage("Previous Page"),
    Quantity("Quantity: %s"),
    NotPartitioned("Not Partitioned"),
    TraceUnits("Trace Units: %s (%s)"),
    UpgradeAlsoMega("Also upgrades MEGA pattern providers, keeping what they hold:"),
    UpgradeCount("Upgrades %s machines."),
    UpgradeEmptyFirst("Empty the machine first: its jobs would be lost."),
    UpgradeHint("Sneak and right-click the placed machine: it keeps what it holds."),
    UpgradeTitle("Upgrades:"),
    WorkbenchCell("Cell:"),
    WorkbenchConfig("Config:");

    private final String englishText;
    private final String root;

    MEGATranslations(String englishText, String root) {
        this.englishText = englishText;
        this.root = root;
    }

    MEGATranslations(String englishText) {
        this(englishText, "gui.tooltips");
    }

    @Override
    public String getEnglishText() {
        return englishText;
    }

    @Override
    public String getTranslationKey() {
        return String.format("%s.%s.%s", root, MEGACells.MODID, name());
    }
}
