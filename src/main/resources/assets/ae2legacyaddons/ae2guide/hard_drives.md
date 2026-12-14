---
navigation:
  title: Hard Drives
  icon: item_hard_drive_1k
  parent: index.md
  position: 020
categories:
  - hard drives
item_ids:
  - item_hard_drive_housing
  - fluid_hard_drive_housing
  - chemical_hard_drive_housing
  - mega_item_hard_drive_housing
  - mega_fluid_hard_drive_housing
  - mega_chemical_hard_drive_housing
  - item_hard_drive_1k
  - item_hard_drive_4k
  - item_hard_drive_16k
  - item_hard_drive_64k
  - item_hard_drive_256k
  - fluid_hard_drive_1k
  - fluid_hard_drive_4k
  - fluid_hard_drive_16k
  - fluid_hard_drive_64k
  - fluid_hard_drive_256k
  - item_hard_drive_1m
  - item_hard_drive_4m
  - item_hard_drive_16m
  - item_hard_drive_64m
  - item_hard_drive_256m
  - fluid_hard_drive_1m
  - fluid_hard_drive_4m
  - fluid_hard_drive_16m
  - fluid_hard_drive_64m
  - fluid_hard_drive_256m
  - chemical_hard_drive_1k
  - chemical_hard_drive_4k
  - chemical_hard_drive_16k
  - chemical_hard_drive_64k
  - chemical_hard_drive_256k
  - chemical_hard_drive_1m
  - chemical_hard_drive_4m
  - chemical_hard_drive_16m
  - chemical_hard_drive_64m
  - chemical_hard_drive_256m
---

# Hard Drives

<Column>
  <Row>
    <ItemImage id="item_hard_drive_1k" scale="4" />
    <ItemImage id="item_hard_drive_4k" scale="4" />
    <ItemImage id="item_hard_drive_16k" scale="4" />
    <ItemImage id="item_hard_drive_64k" scale="4" />
    <ItemImage id="item_hard_drive_256k" scale="4" />
  </Row>
  <Row>
    <ItemImage id="item_hard_drive_1m" scale="4" />
    <ItemImage id="item_hard_drive_4m" scale="4" />
    <ItemImage id="item_hard_drive_16m" scale="4" />
    <ItemImage id="item_hard_drive_64m" scale="4" />
    <ItemImage id="item_hard_drive_256m" scale="4" />
  </Row>
</Column>

**Hard Drives** are storage cells that go in an <ItemLink id="ae2:drive" /> or an <ItemLink id="ae2:me_chest" /> like
any other, but without a limit on the number of types they can hold. A regular
[storage cell](ae2:items-blocks-machines/storage_cells.md) holds up to 63 types and spends part of its
[bytes](ae2:ae2-mechanics/bytes-and-types.md) on each one; a Hard Drive only counts how much it holds, whatever the
number of different items or fluids that make it up. They are the counterpart of the *AE2 Things* and *AE2 MEGA Things*
add-ons.

## Capacity

Each Hard Drive holds a fixed total amount, given by its tier: 1,000 units per "k" and 1,000,000 per "M". For item
drives a unit is one item; for fluid and chemical drives, one bucket.

| Hard Drive                                     | Capacity    |
|------------------------------------------------|------------:|
| <ItemLink id="item_hard_drive_1k" />           | 1,000       |
| <ItemLink id="item_hard_drive_4k" />           | 4,000       |
| <ItemLink id="item_hard_drive_16k" />          | 16,000      |
| <ItemLink id="item_hard_drive_64k" />          | 64,000      |
| <ItemLink id="item_hard_drive_256k" />         | 256,000     |
| <ItemLink id="item_hard_drive_1m" />           | 1,000,000   |
| <ItemLink id="item_hard_drive_4m" />           | 4,000,000   |
| <ItemLink id="item_hard_drive_16m" />          | 16,000,000  |
| <ItemLink id="item_hard_drive_64m" />          | 64,000,000  |
| <ItemLink id="item_hard_drive_256m" />         | 256,000,000 |

The fluid and chemical Hard Drives hold the same amounts, in buckets. Chemical drives need *Mekanism* and, like the
[chemical storage cells](appmek.md), do not take radioactive chemicals.

## Crafting

Hard Drives are built on their own housings, made from the housing of the matching storage cell: the ME housings come
from AE2's, and the MEGA housings from [MEGA's](mega_cells.md).

<Row>
  <RecipeFor id="item_hard_drive_housing" />
  <RecipeFor id="fluid_hard_drive_housing" />
</Row>

<Row>
  <RecipeFor id="mega_item_hard_drive_housing" />
  <RecipeFor id="mega_fluid_hard_drive_housing" />
</Row>

With *Mekanism*, the chemical housings come from the [chemical cell housings](appmek.md):

<Row>
  <RecipeFor id="chemical_hard_drive_housing" fallbackText="" />
  <RecipeFor id="mega_chemical_hard_drive_housing" fallbackText="" />
</Row>

As with storage cells, the drive itself can be crafted either from scratch or by adding a storage component to its
housing. The same storage components as for the storage cells of that tier are used.

<Row>
  <Recipe id="hard_drives/item_hard_drive_1k" />
  <Recipe id="hard_drives/item_hard_drive_1k_with_housing" />
</Row>

An empty Hard Drive can be taken apart back into its housing and component by using it while sneaking.

## Configuration

Hard Drives can be configured in a <ItemLink id="ae2:cell_workbench" /> like any other storage cell: they can be
partitioned, and accept the <ItemLink id="ae2:inverter_card" />, the <ItemLink id="ae2:void_card" /> and, on item
drives, the <ItemLink id="ae2:fuzzy_card" />.

To prevent storage from piling up inside storage, a Hard Drive does not accept storage cells that have something in
them, and can only be stored itself while empty.

## Where the contents are kept

A Hard Drive does not carry its contents on the item: they are kept in the world's data, and the item only holds an ID
that points to them. This keeps the item light no matter how much it stores. The ID is given the first time the drive
stores something, and is shown in its tooltip with advanced tooltips enabled (**F3 + H**). Hard Drives are fire
resistant and do not stack.

If a Hard Drive with contents is lost, its contents are not: the command `/ae2legacyaddons harddrive id`, used while
holding a drive, shows its ID, and an operator can get a drive back with those contents with
`/ae2legacyaddons harddrive recover <id>`. Keep the ID of your most important drives in mind.
