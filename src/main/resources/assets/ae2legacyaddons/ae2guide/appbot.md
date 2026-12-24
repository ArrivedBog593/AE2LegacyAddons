---
navigation:
  title: Applied Botanics
  icon: mana_storage_cell_1k
  parent: index.md
  position: 050
categories:
  - applied botanics
item_ids:
  - mana_cell_housing
  - mana_storage_cell_1k
  - mana_storage_cell_4k
  - mana_storage_cell_16k
  - mana_storage_cell_64k
  - mana_storage_cell_256k
  - portable_mana_cell_1k
  - portable_mana_cell_4k
  - portable_mana_cell_16k
  - portable_mana_cell_64k
  - portable_mana_cell_256k
  - creative_mana_storage_cell
  - mana_p2p_tunnel
  - fluix_mana_pool
---

# Applied Botanics

<Row>
  <ItemImage id="mana_storage_cell_1k" scale="4" />
  <ItemImage id="portable_mana_cell_1k" scale="4" />
  <ItemImage id="mana_p2p_tunnel" scale="4" />
  <ItemImage id="fluix_mana_pool" scale="4" />
</Row>

With *Botania* installed, the ME network handles **mana**, as the *Applied Botanics* add-on did. Without Botania,
everything on this page is unavailable and its recipes are not shown.

Mana is counted in **pools**: one pool is the mana of a full Mana Pool, 1,000,000. It shows in terminals and in JEI,
and goes wherever AE2 moves resources:

* <ItemLink id="ae2:import_bus" /> and <ItemLink id="ae2:export_bus" /> draw mana out of Mana Pools and give it to
  whatever takes mana; a <ItemLink id="ae2:storage_bus" /> on a Mana Pool makes its mana part of the network. A creative
  Mana Pool shows endless mana.
* An <ItemLink id="ae2:interface" /> configured for mana keeps up to a pool of it in each slot. Mana Spreaders can fire
  at it, and a Spark on top of it trades mana with the Sparks around it, as a Mana Pool does.
* In a terminal, click mana with a Mana Tablet or another mana item to fill it, or click the terminal with one to empty
  it into the network.

To filter a bus or a cell for mana, drag it from JEI into its configuration slots. Pressing **U** on mana in JEI lists
every Botania recipe that uses it.

## Mana storage cells

<Row>
  <ItemImage id="mana_storage_cell_1k" scale="3" />
  <ItemImage id="mana_storage_cell_4k" scale="3" />
  <ItemImage id="mana_storage_cell_16k" scale="3" />
  <ItemImage id="mana_storage_cell_64k" scale="3" />
  <ItemImage id="mana_storage_cell_256k" scale="3" />
</Row>

Mana storage cells hold mana only, 500 for each byte: about half a pool in a 1k cell, four times more at each tier. Mana
being a single kind of resource, it takes no bytes of its own. With a <ItemLink id="ae2:void_card" />, mana that no
longer fits is destroyed instead of refused.

<Row>
  <RecipeFor id="mana_cell_housing" fallbackText="" />
  <RecipeFor id="mana_storage_cell_1k" fallbackText="" />
</Row>

The **portable mana cells** work like AE2's portable cells, with a terminal of their own. They are mana items too:
Botania's tools in your inventory draw mana from them, and a Mana Pool fills or drains them.

<Row>
  <ItemImage id="portable_mana_cell_1k" scale="3" />
  <RecipeFor id="portable_mana_cell_1k" fallbackText="" />
</Row>

Higher capacities come with MEGA's mana cells, from 1M to 256M. Their housing is made on a Terrestrial Agglomeration
Plate, from an ME Mana Cell Housing, a Mana Pearl, a Mana Diamond, Sky Stone Dust and Vibrant Quartz Glass, for two
pools of mana.

<Row>
  <ItemImage id="mega_mana_cell_housing" scale="3" />
  <ItemImage id="mana_storage_cell_1m" scale="3" />
  <ItemImage id="mana_storage_cell_256m" scale="3" />
</Row>

<ItemImage id="creative_mana_storage_cell" scale="3" />

The **Creative ME Mana Storage Cell**, found only in the creative inventory, holds endless mana, and takes in and
destroys any mana given to it.

## Mana P2P tunnel

<ItemImage id="mana_p2p_tunnel" scale="3" />

The **Mana P2P Tunnel** carries mana from its input to its outputs, which give it to the blocks they face. Its input
takes mana as a Mana Pool does, from Mana Spreaders and Sparks, and draws it out of the Mana Pool or
<ItemLink id="ae2:interface" /> it faces. Attune a <ItemLink id="ae2:me_p2p_tunnel" /> to it by right-clicking it with
any of Botania's petals.

## Fluix Mana Pool

<Row>
  <ItemImage id="fluix_mana_pool" scale="3" />
  <RecipeFor id="fluix_mana_pool" fallbackText="" />
</Row>

The **Fluix Mana Pool** is a Mana Pool whose mana is the network's: whatever mana goes into it is stored in the
network, and whatever it gives out comes from there. Mana Spreaders fill it and draw from it, Sparks trade with it,
items thrown into it are infused with the network's mana, and the catalysts under it work as under any Mana Pool. Its
Wand of the Forest switch between charging and draining mana items works too. It takes a channel.

## Corporea

A **Corporea Spark** on top of an <ItemLink id="ae2:interface" /> puts the ME network's items within reach of the
Corporea network: a Corporea Index counts them and takes them out as it does with those of a chest. Leave the
interface's configuration slots empty: with something set in them, it only offers the items it holds itself.

A Corporea network needs one **Master Corporea Spark**, which never sees the block it sits on. Put it on a block with
nothing to offer, such as a Corporea Block, and a plain Corporea Spark on the interface.

To request items, stand next to a Corporea Index and write in the chat how many and which, such as `20 gold ingot`:

* In a single-player world, names are in the language of your game. On a dedicated server they are always in English,
  whatever your language is.
* Words for amounts, such as `stack of` or `all`, are always in English. `count gold ingot` only counts, and `20 this`
  asks for the item in your hand.
* With no names at all: open an inventory, point at an item and press **C**. It asks for one; with **Ctrl** for half a
  stack, with **Shift** for a whole one. The key can be changed in the controls.

## Botania's crafting with pattern providers

A <ItemLink id="ae2:pattern_provider" /> touching one of these blocks on a face, not diagonally, crafts with them, and
gets the result back in its return inventory, with no Annihilation Plane or hopper:

* **Terrestrial Agglomeration Plate**: the items are put on the plate, one craft at a time.
* **Runic Altar**: the items go into the altar, and it crafts by itself, with no Wand of the Forest. The Livingrock is
  one of the pattern's items. Runes the recipe keeps come back to the provider along with the result.
* **Mana Pool** (Fluix Mana Pools too): the items are put into the pool, which infuses them one each tick, many crafts
  at once. Only items the pool can infuse, with the catalyst under it, are sent.

Encoding one of these recipes with JEI's **+** in a <ItemLink id="ae2:pattern_encoding_terminal" /> also puts its mana
in the pattern, so the network plans for it and the provider sends it along with the items. Mana that does not fit in
the block yet waits in it until the recipe needs it; it is lost if the block is broken. A Mana Pool has mana of its
own, so you may remove the mana from the pattern of a pool fed by Mana Spreaders; a Fluix Mana Pool's mana is already
the network's.

There is no need for blocking mode with these blocks: the plate and the altar get one craft at a time anyway, and a
pool takes many. With mana in the pattern, blocking mode even keeps a provider from sending anything to a pool that has
mana left.

## Credits

*Applied Botanics* is an add-on by ramidzkh, rebuilt here. *Botania* is by Vazkii; this integration works with
*Botania Revived*, by VelronDevs.
