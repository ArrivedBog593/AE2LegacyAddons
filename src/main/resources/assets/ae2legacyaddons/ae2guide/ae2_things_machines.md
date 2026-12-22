---
navigation:
  title: AE2 Things Machines
  icon: advanced_inscriber
  parent: index.md
  position: 025
categories:
  - ae2 things
item_ids:
  - advanced_inscriber
  - mega_advanced_inscriber
  - crystal_growth_chamber
  - mega_crystal_growth_chamber
  - universal_press
---

# AE2 Things Machines

<Row>
  <BlockImage id="advanced_inscriber" scale="4" />
  <BlockImage id="mega_advanced_inscriber" scale="4" />
  <BlockImage id="crystal_growth_chamber" scale="4" />
  <BlockImage id="mega_crystal_growth_chamber" scale="4" />
</Row>

The original *AE2 Things* add-on had two machines besides its storage cells (the [Hard Drives](hard_drives.md)): the
**Advanced Inscriber** and the **Crystal Growth Chamber**. Its last version only kept the cells; both machines are back
here, along with MEGA versions of each. This page also has the **Universal Inscriber Press**, new
to this add-on.

## Advanced Inscriber

<BlockImage id="advanced_inscriber" scale="4" />

The **Advanced Inscriber** does what the <ItemLink id="ae2:inscriber" /> does, made for automation:

* **Faster**: it does not wait for its press to come down. It takes up to 5 <ItemLink id="ae2:speed_card" />, and spends
  20 AE per tick for each step it makes:

  | Acceleration Cards | Advanced Inscriber | Inscriber |
  |-------------------:|-------------------:|----------:|
  | 0                  | 51 ticks           | 116 ticks |
  | 1                  | 13 ticks           | 83 ticks  |
  | 2                  | 8 ticks            | 56 ticks  |
  | 3                  | 6 ticks            | 36 ticks  |
  | 4                  | 4 ticks            | 20 ticks  |
  | 5                  | 2 ticks            | -         |

* **Press locks.** The buttons beside the top and bottom press slots lock each press. While locked (the default), pipes
  and buses cannot take the press out. Unlocked, they can take it out from its own side with separate sides, or
  otherwise once the job has no input left, to swap presses between recipes.
* The same settings as the Inscriber: separate sides, auto-export and input capacity. Like it, it only takes the items
  that make a recipe with what it already holds, and a <ItemLink id="ae2:crank" /> can power it.

<RecipeFor id="advanced_inscriber" />

### MEGA Advanced Inscriber

<BlockImage id="mega_advanced_inscriber" scale="4" />

The **MEGA Advanced Inscriber** is four Advanced Inscribers in one block: it runs **4** inscribing jobs at once, each
with its own presses, input and output, so it can make four different things at the same time. Its screen shows one
job at a time, with buttons to page through them. The locks and settings apply to every job.

What automation queues is kept even between the inscribing jobs that hold the same item and those with no input whose
presses take it, so a [pattern provider](ae2:items-blocks-machines/pattern_provider.md) that pushes a whole stack into
the machine keeps every job busy. What you put in by hand through the screen stays in its job.

<RecipeFor id="mega_advanced_inscriber" />

The [Extended and MEGA Extended Inscribers](mega_advanced_extended.md) are the same family at the Inscriber's speed,
with more jobs, and the MEGA Advanced Extended Inscriber runs 16 jobs at this one's.

## Crystal Growth Chamber

<BlockImage id="crystal_growth_chamber" scale="4" />

The **Crystal Growth Chamber** grows <ItemLink id="ae2:certus_quartz_crystal" /> from budding certus quartz without
having to place it in the world. It has **3 rows**. Each row has a slot for a
<ItemLink id="ae2:flawless_budding_quartz" /> or <ItemLink id="ae2:flawed_budding_quartz" />, one for
<ItemLink id="ae2:chipped_budding_quartz" />, one for <ItemLink id="ae2:damaged_budding_quartz" />, one for the base
(a <ItemLink id="ae2:quartz_block" />) and an output, with the inscriber's progress bar beside it. Empty slots
show faintly what goes in them.

* Every 5 seconds, or every 1.25 seconds with the 3 <ItemLink id="ae2:speed_card" /> it takes, each row grows more
  crystals the more budding blocks it has, by less and less: 1 block grows 1 crystal, 2 grow 2, 4 grow 3, 8 grow 4,
  16 grow 5, 32 grow 6, 64 grow 7, and 128 or more grow 8. It spends 10 AE per tick per crystal, times the speed.
* Like in the world, each crystal has a 1 in 12 chance to wear the most worn block of its row down a stage: flawed to
  chipped, chipped to damaged. **A flawless one never wears out**, so a row with one grows forever. A row stops while
  its output is full (64 crystals), or while what its block would wear into has no room.
* **Damaged budding blocks** (the button on the left): by default they **break into a certus quartz block** in the base
  slot. They can instead be **kept**: nothing grows from them, so they never break and wait to be renewed. Or they can
  be **used up**, as in AE2 Things.
* **Renewal**: put <ItemLink id="ae2:charged_certus_quartz_crystal" /> in the catalyst slot on the right. Every 20
  seconds (faster with the cards), each row renews its most worn block a stage, for one charged crystal: the base
  into a damaged block, damaged into chipped, chipped into flawed, as AE2 renews budding certus in water. Never into
  a flawless one. It works beside growing, even in a row that has only damaged or base blocks left, and makes budding
  blocks from plain certus quartz blocks. Renewal is slower than wear: it keeps a row of up to 7 budding blocks going
  for good, while a fuller row grows more and wears down slowly.
* **Charged output** (the crystal button): the crystals come out charged, as from a <ItemLink id="ae2:charger" />,
  for 1600 AE more each. Charged certus fills the catalyst slot first, so the chamber feeds its own renewal.
* **Auto-Export** (AE2's button): the crystals go straight into the ME network the chamber is connected to.
* **Refill catalyst** (the export bus button): the chamber keeps its catalyst slot full of charged certus from the ME
  network. A chamber charging its output and exporting it can so keep every other chamber renewing.
* Pipes and buses can put budding blocks, certus quartz blocks and charged crystals in from any side (each goes to its
  own slot) and take the crystals out; the base blocks stay. The budding blocks they put in are kept even between the
  rows that hold the same block and those with nothing to grow, so filling the first row keeps every row busy. What you
  put in by hand through the screen stays in its row.
* **Redstone**: with a <ItemLink id="ae2:redstone_card" />, a button sets whether the chamber works with or without a
  redstone signal. A <ItemLink id="ae2:level_emitter" /> next to it that emits once the network has enough crystals can
  so stop it, set to work without a signal. The emitter does not connect the chamber to the network: leave another side
  for a cable.

The chamber is not made for patterns: a pattern would use up its budding blocks with every crystal. Put them in once,
let the crystals go into the network, and other patterns take them from there.

The base slot, renewal, charged output, the network buttons and redstone control are new to this add-on.

<RecipeFor id="crystal_growth_chamber" />

### MEGA Crystal Growth Chamber

<BlockImage id="mega_crystal_growth_chamber" scale="4" />

The **MEGA Crystal Growth Chamber** has **6 rows**, twice as many crystals per block.

<RecipeFor id="mega_crystal_growth_chamber" />

## Universal Inscriber Press

<ItemImage id="universal_press" scale="4" />

The **Universal Inscriber Press** works as any inscriber press that prints a circuit. Put it in the top or bottom slot
of the <ItemLink id="ae2:inscriber" /> or of any inscriber on this page, and it prints the silicon, logic, calculation
and engineering circuits, the [accumulation circuit](mega_cells.md), and those of other add-ons (ExtendedAE, AdvancedAE,
Applied Flux...), without their presses. It works in every inscribing recipe, whichever add-on adds it, so it also
stands in for the presses of add-ons that come later.

* It does not copy other presses: in an inscriber with an <ItemLink id="minecraft:iron_block" />, it makes another
  Universal Inscriber Press.
* Recipe viewers show the recipes it works in next to the originals.

<RecipeFor id="universal_press" />

## Upgrading placed machines

The [MEGA Upgrade](mega_advanced_extended.md) also turns a placed Advanced Inscriber or Crystal Growth Chamber into its
MEGA version, keeping its contents and cards.

## Credits

*AE2 Things* is by ProjectET, ported to Forge by Technici4n; the machines on this page are rebuilt from theirs. Their
MEGA versions are new to this add-on. The idea of the Universal Inscriber Press comes from the *AE2 Universal
Press* add-on by Aidenboss434_OFFICIAL; it is rebuilt here to work with any press.
