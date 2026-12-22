---
navigation:
  title: MEGA Advanced Extended
  icon: mega_extended_pattern_provider
  parent: index.md
  position: 015
categories:
  - mega advanced extended
item_ids:
  - mega_extended_pattern_provider
  - cable_mega_extended_pattern_provider
  - mega_extended_interface
  - cable_mega_extended_interface
  - mega_oversize_interface
  - cable_mega_oversize_interface
  - mega_extended_molecular_assembler
  - extended_inscriber
  - mega_extended_inscriber
  - mega_advanced_extended_inscriber
  - mega_advanced_pattern_provider
  - cable_mega_advanced_pattern_provider
  - mega_extended_advanced_pattern_provider
  - cable_mega_extended_advanced_pattern_provider
  - mega_upgrade
  - mega_extended_pattern_provider_upgrade
  - mega_extended_interface_upgrade
---

# MEGA Advanced Extended

<Row>
  <BlockImage id="mega_extended_pattern_provider" scale="4" />
  <BlockImage id="mega_extended_interface" scale="4" />
  <BlockImage id="mega_extended_molecular_assembler" scale="4" />
  <BlockImage id="mega_advanced_pattern_provider" scale="4" />
  <BlockImage id="mega_extended_advanced_pattern_provider" scale="4" />
</Row>

With *ExtendedAE* installed, MEGA's pattern provider, interface and molecular assembler get bigger versions, built on
ExtendedAE's extended ones: **MEGA Extended**. With *AdvancedAE*, its advanced pattern providers get MEGA versions too:
**MEGA Advanced**. Each is as much bigger than ExtendedAE's or AdvancedAE's machine as MEGA's machines are than AE2's.

They have their own tab in the creative inventory, "MEGA Advanced Extended". Without ExtendedAE or AdvancedAE, the
machines that need it are unavailable and their recipes are not shown.

## MEGA Extended

These need ExtendedAE.

### MEGA Extended Pattern Provider

<Row>
  <BlockImage id="mega_extended_pattern_provider" scale="4" />
  <ItemImage id="cable_mega_extended_pattern_provider" scale="4" />
</Row>

The **MEGA Extended Pattern Provider** holds **72** patterns, twice as many as ExtendedAE's Extended Pattern Provider,
in two pages of 36: the buttons beside the patterns turn the page. Like the
<ItemLink id="mega_pattern_provider" />, it takes any kind of [pattern](ae2:items-blocks-machines/patterns.md), and it
comes as a block or as a part on a cable.

<Row>
  <Recipe id="network/mega_extended_pattern_provider" fallbackText="" />
  <Recipe id="network/mega_extended_pattern_provider_part" fallbackText="" />
</Row>

### MEGA Extended Interface

<Row>
  <BlockImage id="mega_extended_interface" scale="4" />
  <ItemImage id="cable_mega_extended_interface" scale="4" />
</Row>

The **MEGA Extended Interface** has **72** slots, twice as many as ExtendedAE's Extended Interface, in four pages of 18,
each config slot above the slot it keeps in stock. Like the <ItemLink id="mega_interface" />, it takes a
<ItemLink id="ae2:crafting_card" /> and a <ItemLink id="ae2:fuzzy_card" />.

<Row>
  <Recipe id="network/mega_extended_interface" fallbackText="" />
  <Recipe id="network/mega_extended_interface_part" fallbackText="" />
</Row>

### MEGA Oversize Interface

<Row>
  <BlockImage id="mega_oversize_interface" scale="4" />
  <ItemImage id="cable_mega_oversize_interface" scale="4" />
</Row>

The **MEGA Oversize Interface** is a MEGA Extended Interface whose slots hold as much as those of ExtendedAE's Oversize
Interface: 16 times as much by default, or what ExtendedAE's config sets.

<Row>
  <Recipe id="network/mega_oversize_interface" fallbackText="" />
  <Recipe id="network/mega_oversize_interface_part" fallbackText="" />
</Row>

### MEGA Extended Molecular Assembler

<BlockImage id="mega_extended_molecular_assembler" scale="4" />

The **MEGA Extended Molecular Assembler** carries out **32** crafting jobs at once, where ExtendedAE's Extended
Molecular Assembler carries out 8 and the <ItemLink id="mega_molecular_assembler" /> 4. Like the latter, it only takes
jobs from an adjacent [pattern provider](ae2:items-blocks-machines/pattern_provider.md), its screen shows one job at a
time, and up to 5 <ItemLink id="ae2:speed_card" /> speed up every job.

<Recipe id="network/mega_extended_molecular_assembler" fallbackText="" />

### Extended and MEGA Extended Inscribers

<Row>
  <BlockImage id="extended_inscriber" scale="4" />
  <BlockImage id="mega_extended_inscriber" scale="4" />
  <BlockImage id="mega_advanced_extended_inscriber" scale="4" />
</Row>

The **Extended Inscriber** was ExtendedAE's own until version 1.21.1, and is back here: it runs **4** inscribing jobs at
once, each with its own presses, input and output, at the <ItemLink id="ae2:inscriber" />'s speed (up to 4
<ItemLink id="ae2:speed_card" />). The **MEGA Extended Inscriber** runs **16**: MEGA's 4 times ExtendedAE's 4. Their
screens show one job at a time.

They belong to the same family as the [Advanced Inscriber](ae2_things_machines.md), with its press locks and the
Inscriber's settings, and what automation queues is kept even between the inscribing jobs that hold the same item and
those with no input whose presses take it, so a pattern provider pushing a whole stack keeps every job busy. What you
put in by hand stays in its job.

The Extended Inscriber is made in ExtendedAE's Crystal Assembler from an <ItemLink id="ae2:inscriber" />, 3
<ItemLink id="ae2:capacity_card" /> and a Concurrent Processor, as it was in ExtendedAE; the MEGA one from it and an
<ItemLink id="accumulation_processor" />.

<Recipe id="network/mega_extended_inscriber" fallbackText="" />

The **MEGA Advanced Extended Inscriber** is the [MEGA Advanced Inscriber](ae2_things_machines.md) extended the same
way: **16** inscribing jobs at the Advanced Inscriber's speed, with up to 5 <ItemLink id="ae2:speed_card" /> (2 ticks a
job with all 5). It is made in the Crystal Assembler from a <ItemLink id="mega_advanced_inscriber" />, 3
<ItemLink id="ae2:capacity_card" /> and a Concurrent Processor.

<Recipe id="network/mega_advanced_extended_inscriber" fallbackText="" />

### Crafting them from MEGA's machines

Apart from the inscribers, each MEGA Extended machine above is ExtendedAE's machine plus an
<ItemLink id="accumulation_processor" />. They can also be made in ExtendedAE's **Crystal Assembler** from MEGA's
machine, with what ExtendedAE's own recipe adds to AE2's:

* MEGA Extended Pattern Provider: a <ItemLink id="mega_pattern_provider" />, 3 <ItemLink id="ae2:capacity_card" />,
  3 <ItemLink id="minecraft:crafting_table" />, a Concurrent Processor and 6 <ItemLink id="ae2:fluix_glass_cable" />.
* MEGA Extended Interface: a <ItemLink id="mega_interface" />, 3 <ItemLink id="ae2:capacity_card" />,
  3 <ItemLink id="minecraft:glass" />, a Concurrent Processor and 6 <ItemLink id="ae2:fluix_glass_cable" />.
* MEGA Oversize Interface: a MEGA Extended Interface, an ME Ingredient Buffer, 2 Concurrent Processors,
  2 <ItemLink id="ae2:annihilation_core" /> and 2 <ItemLink id="ae2:formation_core" />.
* MEGA Extended Molecular Assembler: a <ItemLink id="mega_molecular_assembler" />, 3
  <ItemLink id="ae2:molecular_assembler" />, 4 Concurrent Processors, 4 <ItemLink id="ae2:fluix_dust" />,
  3 <ItemLink id="ae2:engineering_processor" /> and an <ItemLink id="ae2:speed_card" />.

Glass cables of any colour will do, and so will the block or the part of a provider or interface.

## MEGA Advanced

These need AdvancedAE.

<Row>
  <BlockImage id="mega_advanced_pattern_provider" scale="4" />
  <ItemImage id="cable_mega_advanced_pattern_provider" scale="4" />
  <BlockImage id="mega_extended_advanced_pattern_provider" scale="4" />
  <ItemImage id="cable_mega_extended_advanced_pattern_provider" scale="4" />
</Row>

AdvancedAE's advanced pattern providers can push each input of a pattern into a face of its own, chosen in an
Advanced Processing Pattern from AdvancedAE's Advanced Pattern Encoder. Their MEGA versions do the same with twice the
patterns:

* The **MEGA Advanced Pattern Provider** holds **18** patterns, twice AdvancedAE's Advanced Pattern Provider.
* The **MEGA Extended Advanced Pattern Provider** holds **72**, twice AdvancedAE's Advanced Extended Pattern Provider,
  in two pages of 36.

Both come as a block or as a part on a cable, and have a slot for upgrade cards such as the Soul Card. Each is
AdvancedAE's provider plus an <ItemLink id="accumulation_processor" />, or MEGA's provider made advanced the way
AdvancedAE makes its own:

<ItemLink id="mega_advanced_pattern_provider" />:

<Row>
  <Recipe id="network/mega_advanced_pattern_provider" fallbackText="" />
  <Recipe id="network/mega_advanced_pattern_provider_crafting" fallbackText="" />
</Row>

<ItemLink id="mega_extended_advanced_pattern_provider" />:

<Row>
  <Recipe id="network/mega_extended_advanced_pattern_provider" fallbackText="" />
  <Recipe id="network/mega_extended_advanced_pattern_provider_crafting" fallbackText="" />
</Row>

With ExtendedAE installed too, the MEGA Extended Advanced Pattern Provider can also be made in the Crystal Assembler
from the MEGA Advanced one, with the same things as the MEGA Extended Pattern Provider above.

## Upgrading placed machines

Upgrade items turn a machine that is already placed into a bigger one, keeping its patterns, items, settings and
cards: sneak and right-click the machine, block or part, with the upgrade in hand. The upgrade is spent. Each costs only
what the bigger machine adds, so nothing is lost by upgrading instead of crafting the machine anew. Their tooltips list
what they upgrade.

<Row>
  <ItemImage id="mega_upgrade" scale="4" />
  <ItemImage id="mega_extended_pattern_provider_upgrade" scale="4" />
  <ItemImage id="mega_extended_interface_upgrade" scale="4" />
</Row>

The **MEGA Upgrade** turns a machine into its MEGA version: AE2's <ItemLink id="ae2:pattern_provider" />,
<ItemLink id="ae2:interface" /> and <ItemLink id="ae2:molecular_assembler" />, as well as ExtendedAE's and AdvancedAE's
pattern providers, interfaces and molecular assembler, and the Advanced and Extended Inscribers and the Crystal Growth
Chamber. A molecular assembler is only upgraded once it has finished its jobs.

<Recipe id="upgrade/mega_upgrade" />

The **MEGA Extended Pattern Provider Upgrade** and **MEGA Extended Interface Upgrade** turn MEGA's provider and
interface into MEGA Extended ones. They are made in the Crystal Assembler like the MEGA Extended machines above, with
an <ItemLink id="accumulation_processor" /> in place of MEGA's machine.

AdvancedAE's own **Advanced Pattern Provider Upgrade** and **Advanced Pattern Provider Capacity Upgrade** work on MEGA's
providers too: the first turns MEGA's and MEGA Extended's providers into MEGA Advanced and MEGA Extended Advanced ones,
the second turns the MEGA Advanced Pattern Provider into the MEGA Extended Advanced one.

## Credits

*ExtendedAE* is by GlodBlock, and *AdvancedAE* by Pedroksl: the machines on this page are built on theirs.
