---
navigation:
  title: Applied Soul
  icon: soul_storage_cell_1k
  parent: index.md
  position: 040
categories:
  - applied soul
item_ids:
  - soul_cell_housing
  - soul_storage_cell_1k
  - soul_storage_cell_4k
  - soul_storage_cell_16k
  - soul_storage_cell_64k
  - soul_storage_cell_256k
  - mega_soul_cell_housing
  - soul_storage_cell_1m
  - soul_storage_cell_4m
  - soul_storage_cell_16m
  - soul_storage_cell_64m
  - soul_storage_cell_256m
  - soul_collector
  - range_card
  - soul_broadcast
  - broadcast_connect_tool
  - ender_star
  - soul_card
---

# Applied Soul

<Row>
  <ItemImage id="soul_storage_cell_1k" scale="4" />
  <ItemImage id="soul_collector" scale="4" />
  <ItemImage id="soul_broadcast" scale="4" />
  <ItemImage id="soul_card" scale="4" />
</Row>

With *Industrial Foregoing Souls* and *Soulplied Energistics* installed, the ME network handles **souls**, the resource
Industrial Foregoing Souls' machines run on, as the *Applied Soul* add-on did. Without both mods, everything on this
page is unavailable and its recipes are not shown.

Souls are counted one by one. They show in terminals and in JEI, and go wherever AE2 moves resources:
<ItemLink id="ae2:import_bus" /> and <ItemLink id="ae2:export_bus" /> move them, and an <ItemLink id="ae2:interface" />
keeps them in stock for the soul pipes next to it. To filter a bus or a cell for souls, drag them from JEI into its
configuration slots.

## Getting souls

Industrial Foregoing Souls' **Soul Laser Base** draws souls out of a Warden held above it, with Laser Drills aimed at it
and a Blue Laser Lens as its catalyst.

<Row>
  <ItemImage id="soul_collector" scale="3" />
  <RecipeFor id="soul_collector" fallbackText="" />
</Row>

The **Soul Collector** moves the souls of every Soul Laser Base in its chunk into the network, on its own, without
buses. Each **Range Card** in it reaches one more ring of chunks around it: 3×3 chunks with one, 5×5 with two. Only
loaded chunks are reached. Its screen shows the Laser Bases it reaches, its range and the souls it collected in the
last minute. It takes a channel.

<RecipeFor id="range_card" fallbackText="" />

An <ItemLink id="ae2:import_bus" /> on a Soul Laser Base pulls its souls too, once it is filtered for souls: without a
filter it would also pull the lens out of the base.

## Soul storage cells

<Row>
  <ItemImage id="soul_storage_cell_1k" scale="3" />
  <ItemImage id="soul_storage_cell_4k" scale="3" />
  <ItemImage id="soul_storage_cell_16k" scale="3" />
  <ItemImage id="soul_storage_cell_64k" scale="3" />
  <ItemImage id="soul_storage_cell_256k" scale="3" />
</Row>

Soul storage cells hold souls only, ten for each byte: 10,240 in a 1k cell, four times more at each tier. With a
<ItemLink id="ae2:void_card" />, souls that no longer fit are destroyed instead of refused.

<Row>
  <RecipeFor id="soul_cell_housing" fallbackText="" />
  <RecipeFor id="soul_storage_cell_1k" fallbackText="" />
</Row>

MEGA's soul cells, from 1M to 256M, are built on their own housing, made in Industrial Foregoing's Dissolution Chamber.

<Row>
  <ItemImage id="mega_soul_cell_housing" scale="3" />
  <ItemImage id="soul_storage_cell_1m" scale="3" />
  <ItemImage id="soul_storage_cell_256m" scale="3" />
</Row>

## Speeding machines up

Industrial Foregoing Souls' **Soul Surge** spends souls to speed up the block it faces. The ME network can do the same,
from its own soul storage, in two ways.

### Soul Broadcast

<Row>
  <ItemImage id="soul_broadcast" scale="3" />
  <RecipeFor id="soul_broadcast" fallbackText="" />
</Row>

The **Soul Broadcast** speeds up every machine linked to it as six Soul Surges would, for the souls of one: one soul
every 15 seconds for each machine. It reaches machines up to 8 blocks away horizontally, 16 more for each Range Card in
it (up to 40), at any height, in its own dimension. Its screen shows how many of its machines work right now, its range
and the souls it spends a minute. It takes a channel.

<Row>
  <ItemImage id="broadcast_connect_tool" scale="3" />
  <RecipeFor id="broadcast_connect_tool" fallbackText="" />
</Row>

Machines are linked with the **Broadcast Connect Tool**:

* Right-click a Soul Broadcast to select it; right-click it again to clear the selection.
* Right-click a machine to link it to the selected Broadcast, or to unlink it.
* Sneak and right-click in the air to clear the selection.

While held, the tool highlights the selected Broadcast in green, its machines in yellow and the machines of other
Broadcasts in red.

Both the Broadcast and the tool are made with an **Ender Star**, pressed in an <ItemLink id="ae2:inscriber" />.

<RecipeFor id="ender_star" fallbackText="" />

### Soul Card

<Row>
  <ItemImage id="soul_card" scale="3" />
  <RecipeFor id="soul_card" fallbackText="" />
</Row>

The **Soul Card** is an upgrade that speeds up the block in front of what it is installed in: an
<ItemLink id="ae2:import_bus" />, an <ItemLink id="ae2:export_bus" />, an <ItemLink id="ae2:interface" /> or MEGA's
interface. Pattern providers take it too, in a slot of their own beside Applied Flux's induction card:

* <ItemLink id="ae2:cable_pattern_provider" />, AE2's and MEGA's: the block it faces.
* <ItemLink id="ae2:pattern_provider" />, AE2's and MEGA's: every machine it pushes to. That is the side it is wrenched
  to, or all six when it is not, such as a provider surrounded by <ItemLink id="ae2:molecular_assembler" />s.

The interfaces and pattern providers of [MEGA Advanced Extended](mega_advanced_extended.md) take it the same way.

Its speed goes from one to six Soul Surges: right-click the card to raise it, sneak and right-click to lower it. Each
machine it speeds up costs as many souls as its speed every 15 seconds.

### What both have in common

* A machine is sped up by one of them at a time: one that a Broadcast, a card or a Soul Surge already speeds up is left
  alone.
* Machines that show they are idle, such as an unlit furnace or a Mekanism machine that is not running, are skipped and
  cost no souls until they start working again. Other machines are sped up, and paid for, all the time.
* AE2's own machines, such as the <ItemLink id="ae2:molecular_assembler" /> and the <ItemLink id="ae2:inscriber" />,
  are sped up too, and cost souls only while they have work.
* Blocks tagged `c:tick_acceleration_disallowed` are never sped up.

## Credits

*Applied Soul* is an add-on by Y_Xiao233, rebuilt here. Souls reach the ME network through *Soulplied Energistics*, by
Buuz135. The Soul Card follows the idea of the *ME Soul Card* add-on, by yrley.
