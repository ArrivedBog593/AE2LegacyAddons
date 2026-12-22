# AE2 Legacy Addons

**AE2 Legacy Addons** brings the [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) add-ons that stayed behind on Minecraft 1.21.1 or earlier to **NeoForge 26.1.2**, rebuilt as a single mod. It only needs AE2: everything that depends on another mod turns on when that mod is installed.

*[Español](README_ES.md)* · [Changelog](CHANGELOG.md)

---

## What it brings back

| Section | From | Needs |
|---|---|---|
| [MEGA Cells](#mega-cells) | MEGA Cells | — |
| [Hard Drives](#hard-drives) | AE2 Things, AE2 MEGA Things | — |
| [AE2 Things Machines](#ae2-things-machines) | AE2 Things | — |
| [MEGA Advanced Extended](#mega-advanced-extended) | New here | ExtendedAE or AdvancedAE |
| [Applied Mekanistics](#applied-mekanistics) | Applied Mekanistics | Modern Mekanism |
| [Applied Botanics](#applied-botanics) | Applied Botanics | Botania Revived |
| [Applied Soul](#applied-soul) | Applied Soul | Industrial Foregoing Souls and Soulplied Energistics |

These are not one-to-one ports: the originals are improved where it made sense, and every section has its page in AE2's in-game guide.

### MEGA Cells

A maintained fork of MEGA Cells, merged into the mod.

- **Storage from 1M to 256M**: item and fluid cells, and their portable versions
- **Bigger crafting CPUs**: crafting units, co-processing units, monitors and storage from 1M to 256M
- **MEGA Pattern Provider and MEGA Interface**, with twice the slots of AE2's, as a block or a cable part
- **MEGA Molecular Assembler** (new here): four crafting jobs at once
- **Bulk Item Cell**: an unlimited amount of one item, with compression between its ingots, blocks and nuggets
- **Superdense Energy Cell**, **ME Cell Dock**, **Portable Cell Workbench**, and the bundled Classic Cell Colours resource pack

### Hard Drives

Storage cells with **no limit on the number of types**: item and fluid drives from 1k to 256M, and chemical ones with Mekanism. Their contents are kept in the world's data instead of on the item, so a lost drive can be recovered by its ID with `/ae2legacyaddons harddrive recover <id>`.

### AE2 Things Machines

- **Advanced Inscriber**: a faster inscriber with up to 5 Acceleration Cards and locks for its presses. The **MEGA** one runs 4 jobs at once
- **Crystal Growth Chamber**: grows certus quartz from budding blocks without placing them in the world. New here: it renews its budding blocks, charges its crystals, sends them to the ME network and takes redstone control. The **MEGA** one has twice the rows
- **Universal Inscriber Press**: stands in for any press that prints a circuit, whichever mod it comes from, in AE2's Inscriber too

### MEGA Advanced Extended

- With **ExtendedAE**: MEGA Extended Pattern Provider (72 patterns), Extended Interface (72 slots), Oversize Interface and Extended Molecular Assembler (32 jobs), plus the **Extended Inscriber**, back from ExtendedAE 1.21.1, and its MEGA versions
- With **AdvancedAE**: MEGA Advanced Pattern Provider (18 patterns) and MEGA Extended Advanced Pattern Provider (72)

The **MEGA Upgrade** turns a machine that is already placed into its MEGA version, keeping its contents, settings and cards. It works on AE2's machines too, with no other mod.

### Applied Mekanistics

Mekanism's **chemicals** in the ME network: buses, interfaces, pattern providers and terminals, storage cells from 1k to 256M, portable cells, a P2P tunnel, a cell for radioactive chemicals, and storage buses on QIO Dashboards.

### Applied Botanics

Botania's **mana** in the ME network: storage cells from 1k to 256M, portable cells, a P2P tunnel and the **Fluix Mana Pool**, whose mana is the network's. New here: pattern providers craft with Mana Pools, the Runic Altar and the Terrestrial Agglomeration Plate and get the results back, and JEI encodes the mana into the pattern.

### Applied Soul

Industrial Foregoing Souls' **souls** in the ME network: storage cells from 1k to 256M, the **Soul Collector**, and two ways to speed machines up with souls: the **Soul Broadcast**, linked to machines at a distance, and the **Soul Card**, for buses, interfaces and pattern providers. New here: idle machines are skipped and cost nothing.

## Install

1. Install [NeoForge](https://neoforged.net/) 26.1.2.71 or newer for Minecraft 26.1.2
2. Put Applied Energistics 2 **26.1.15-beta** or newer, with whatever it requires, in your `mods/` folder
3. Put `ae2legacyaddons-<version>+mc26.1.2.jar` next to it

The mod goes on both the server and the clients.

## Compatibility

Every one of these is optional. The versions are the ones the mod is developed and tested with; for Mekanism and Botania, older ones than those in brackets are refused.

| Mod | Version | Brings |
|---|---|---|
| [Modern Mekanism](https://www.curseforge.com/minecraft/mc-mods/modern-mekanism) | 10.8.7 (10.8.0) | Applied Mekanistics |
| [Botania Revived](https://www.curseforge.com/minecraft/mc-mods/botania-revived) | 3.0.9 (3.0.7) | Applied Botanics |
| [Industrial Foregoing Souls](https://modrinth.com/mod/industrial-foregoing-souls) and [Soulplied Energistics](https://www.curseforge.com/minecraft/mc-mods/soulplied-energistics) | 1.10.7 and 1.0.3 | Applied Soul |
| [ExtendedAE](https://www.curseforge.com/minecraft/mc-mods/ex-pattern-provider) | 26.1-1.1.3 | MEGA Extended |
| [AdvancedAE](https://modrinth.com/mod/advancedae) | 26.1.7 | MEGA Advanced |
| Applied Experienced | 2.0.0 | MEGA experience cells |
| Applied Flux | 26.1-1.1.1 | Its card in MEGA's machines |
| AE2 Wireless Terminals (AE2WTLib) | 26.1.4-beta | MEGA's Greater Energy Card in its terminals |
| JEI | 29.54.0.123 | Chemicals, mana, souls and the new recipes |

- **Mekanism**: only Modern Mekanism works. With a port that uses Mekanism's newer chemical API, such as Mekanism: Version Locked, the game starts but the chemical features stay off
- **ExtendedAE next to Modern Mekanism** needs ExtendedAE 26.1-1.1.3 or newer: older versions crash the client
- **Not compatible with other ports of Applied Mekanistics (`appmek`) or Applied Botanics (`appbot`)**: this mod already includes them, and the game refuses to start with both
- **Worlds** made with the original add-ons, or with MEGA Cells on its own, are not converted: everything here has new IDs
- Ars Énergistique and AppliedE have no version for Minecraft 26.1.2 yet, so MEGA's cells for them are not available

### Known issues

- **Corporea does not work with the ME network**. Botania Revived 3.0.9's Corporea finds no items even in a plain chest, so requests come back empty with or without this mod

## Languages

English and Spanish (Spain and Mexico), in-game guide included. MEGA Cells' own translations by its contributors are kept; whatever is new shows in English in those languages.

## Building

`./gradlew build` leaves the jar in `build/libs`. It needs Java 25. `./gradlew runData` regenerates the recipes, models, loot tables and tags in `src/generated`.

## Credits

This mod exists thanks to the authors of the originals:

- **MEGA Cells**, by 90 and contributors
- **AE2 Things**, by ProjectET, and its Forge port by Technici4n; **AE2 MEGA Things**, by Lapis256
- **Applied Mekanistics** and **Applied Botanics**, by ramidzkh and contributors
- **Applied Soul**, by Y_Xiao233, with art by MHanHanBing
- **ExtendedAE**, by GlodBlock with art by Sea_Kerman, and **AdvancedAE**, by Pedroksl, which the MEGA Extended and MEGA Advanced machines build on
- **Soulplied Energistics** and **Industrial Foregoing Souls**, by Buuz135
- **Modern Mekanism** and **Botania Revived**, by VelronDevs; **Botania**, by Vazkii
- The ideas of the **ME Soul Card**, by yrley, and **AE2 Universal Press**, by Aidenboss434_OFFICIAL, rebuilt here from scratch
- The **Applied Energistics 2** team

It is not affiliated with any of them: please report problems with this mod [here](https://github.com/ArrivedBog593/AE2LegacyAddons/issues), not to them.

## License

The code is under the [LGPL-3.0-only](LICENSE). Many textures come from Applied Energistics 2 and its add-ons, mostly under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/), which does not allow commercial use. [Third-party licenses](THIRD_PARTY_LICENSES.md) lists what comes from each project and under which license.
