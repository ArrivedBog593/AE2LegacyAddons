---
navigation:
  title: Applied Mekanistics
  icon: chemical_storage_cell_1k
  parent: index.md
  position: 030
categories:
  - applied mekanistics
item_ids:
  - chemical_cell_housing
  - chemical_storage_cell_1k
  - chemical_storage_cell_4k
  - chemical_storage_cell_16k
  - chemical_storage_cell_64k
  - chemical_storage_cell_256k
  - portable_chemical_cell_1k
  - portable_chemical_cell_4k
  - portable_chemical_cell_16k
  - portable_chemical_cell_64k
  - portable_chemical_cell_256k
  - chemical_p2p_tunnel
---

# Applied Mekanistics

<Row>
  <ItemImage id="chemical_storage_cell_1k" scale="4" />
  <ItemImage id="chemical_storage_cell_4k" scale="4" />
  <ItemImage id="chemical_storage_cell_16k" scale="4" />
  <ItemImage id="chemical_storage_cell_64k" scale="4" />
  <ItemImage id="chemical_storage_cell_256k" scale="4" />
</Row>

With *Mekanism* installed, the ME network handles its **chemicals** alongside items and fluids, as the *Applied
Mekanistics* add-on did. Without Mekanism, everything on this page is unavailable and its recipes are not shown.

Chemicals are measured like fluids, in buckets and millibuckets, and go everywhere fluids go:

* <ItemLink id="ae2:import_bus" />, <ItemLink id="ae2:export_bus" /> and <ItemLink id="ae2:storage_bus" /> move and
  reach the chemicals of the blocks they face.
* <ItemLink id="ae2:interface" /> and <ItemLink id="ae2:pattern_provider" /> keep chemicals in stock and push them into
  machines as pattern inputs; Mekanism's pipes can fill and drain them.
* In a terminal, click a chemical with a tank or canister to fill it, or click the terminal with one to empty it into
  the network.

Terminals placed before Mekanism was installed don't show chemicals at first: AE2 terminals remember which kinds of
resources they show, and chemicals were not among them yet. Turn them on once with the terminal's **Configure Visible
Types** button. Terminals placed afterwards show them from the start.

## Chemical storage cells

Chemical storage cells hold up to 5 different chemicals each, in the same tiers as AE2's cells. They do not take
*radioactive* chemicals, such as Nuclear Waste, Polonium or Plutonium: those go in MEGA's
[Radioactive Chemical Cell](radioactive_cell.md).

<Row>
  <RecipeFor id="chemical_cell_housing" fallbackText="" />
  <RecipeFor id="chemical_storage_cell_1k" fallbackText="" />
</Row>

The **portable chemical cells** work like AE2's portable cells, with a terminal of their own.

<Row>
  <ItemImage id="portable_chemical_cell_1k" scale="3" />
  <RecipeFor id="portable_chemical_cell_1k" fallbackText="" />
</Row>

Higher capacities come with MEGA's chemical cells, from 1M to 256M, and with the chemical
[Hard Drives](hard_drives.md), which hold any number of chemicals.

## Chemical P2P tunnel

<ItemImage id="chemical_p2p_tunnel" scale="3" />

The **Chemical P2P Tunnel** carries chemicals between the blocks at its input and its outputs, like the fluid tunnel
does for fluids. Attune a <ItemLink id="ae2:me_p2p_tunnel" /> to it by right-clicking it with one of Mekanism's chemical
tanks.

## QIO

A <ItemLink id="ae2:storage_bus" /> placed against any face of a Mekanism QIO Dashboard reaches the items of the
dashboard's QIO frequency. If the dashboard is not public, the player who placed the storage bus must be allowed to use
it.
