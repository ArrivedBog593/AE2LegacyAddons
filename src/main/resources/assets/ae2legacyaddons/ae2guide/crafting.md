---
navigation:
  title: MEGA Auto-Crafting
  icon: 256m_crafting_storage
  parent: mega_cells.md
  position: 020
categories:
  - megacells
item_ids:
  - mega_crafting_unit
  - 1m_crafting_storage
  - 4m_crafting_storage
  - 16m_crafting_storage
  - 64m_crafting_storage
  - 256m_crafting_storage
  - mega_crafting_accelerator
  - mega_crafting_monitor
  - mega_pattern_provider
  - cable_mega_pattern_provider
  - mega_molecular_assembler
---

# MEGA Cells: Auto-Crafting

<GameScene zoom="6" background="transparent">
  <ImportStructure src="assets/assemblies/crafting_cpu.snbt" />
  <IsometricCamera yaw="195" pitch="10" />
</GameScene>

## MEGA [Crafting CPUs](ae2:items-blocks-machines/crafting_cpu_multiblock.md)

<Row>
  <BlockImage id="mega_crafting_unit" scale="4" />
  <BlockImage id="1m_crafting_storage" scale="4" />
  <BlockImage id="4m_crafting_storage" scale="4" />
  <BlockImage id="16m_crafting_storage" scale="4" />
  <BlockImage id="64m_crafting_storage" scale="4" />
  <BlockImage id="256m_crafting_storage" scale="4" />
</Row>

As with storage cells, MEGA also provides its larger tiers of storage for crafting CPUs. Although these, too, require
their own dedicated version of the <ItemLink id="ae2:crafting_unit" /> to accommodate for their increase in power, they
will still handle even the biggest crafting jobs easily with more memory, while also looking *pretty damn cool* in
black.

<RecipeFor id="mega_crafting_unit" />
<RecipeFor id="1m_crafting_storage" />
<RecipeFor id="4m_crafting_storage" />
<RecipeFor id="16m_crafting_storage" />
<RecipeFor id="64m_crafting_storage" />
<RecipeFor id="256m_crafting_storage" />

As an added bonus, MEGA also provides its own equivalent to the <ItemLink id="ae2:crafting_accelerator" />, though with
the advantage of providing not one, but *FOUR* coprocessing threads in the space of each single added coprocessor block.

<BlockImage id="mega_crafting_accelerator" scale="4" />
<RecipeFor id="mega_crafting_accelerator" />

And just for the sake of a full package, there is also a MEGA equivalent to the <ItemLink id="ae2:crafting_monitor" />.
This one doesn't actually function any differently to the regular monitor at all, but it does serve as a complement to
the aforementioned units for users looking to maintain some aesthetic consistency and retain the same sleek, dark
look across their whole CPU multiblock.

<BlockImage id="mega_crafting_monitor" scale="4" />
<RecipeFor id="mega_crafting_monitor" />

## MEGA Pattern Provider

<Row>
  <BlockImage id="mega_pattern_provider" scale="4" />
  <GameScene zoom="4" background="transparent">
    <ImportStructure src="assets/assemblies/cable_mega_pattern_provider.snbt" />
  </GameScene>
</Row>

Serving as a companion to the <ItemLink id="ae2:pattern_provider" />, the **MEGA Pattern Provider** maintains the
trend of providing larger variants of appropriate AE2 devices by doubling the pattern capacity, allowing for a total of
18 patterns to be held within and handled by it. Like the regular one, it takes any kind of
[pattern](ae2:items-blocks-machines/patterns.md), including crafting patterns for the
<ItemLink id="ae2:molecular_assembler" />.

<Row>
  <RecipeFor id="mega_pattern_provider" />
  <RecipeFor id="cable_mega_pattern_provider" />
</Row>

## MEGA Molecular Assembler

<BlockImage id="mega_molecular_assembler" scale="4" />

The **MEGA Molecular Assembler** works like the <ItemLink id="ae2:molecular_assembler" />, but carries out *four*
crafting jobs at once, each at the speed of a regular assembler. It only takes jobs from an adjacent
[pattern provider](ae2:items-blocks-machines/pattern_provider.md), so it has no slot for a pattern of its own; its
screen shows one job at a time, with buttons to go through them. Up to 5 <ItemLink id="ae2:speed_card" /> speed up
every job, and each job uses as much power as a regular assembler.

<RecipeFor id="mega_molecular_assembler" />
