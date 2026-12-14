---
navigation:
  title: Almacenamiento MEGA
  icon: item_storage_cell_256m
  parent: mega_cells.md
  position: 010
categories:
  - megacells
item_ids:
  - cell_component_1m
  - cell_component_4m
  - cell_component_16m
  - cell_component_64m
  - cell_component_256m
  - mega_item_cell_housing
  - mega_fluid_cell_housing
  - mega_chemical_cell_housing
  - mega_source_cell_housing
  - mega_mana_cell_housing
  - mega_experience_cell_housing
  - item_storage_cell_1m
  - item_storage_cell_4m
  - item_storage_cell_16m
  - item_storage_cell_64m
  - item_storage_cell_256m
  - fluid_storage_cell_1m
  - fluid_storage_cell_4m
  - fluid_storage_cell_16m
  - fluid_storage_cell_64m
  - fluid_storage_cell_256m
  - chemical_storage_cell_1m
  - chemical_storage_cell_4m
  - chemical_storage_cell_16m
  - chemical_storage_cell_64m
  - chemical_storage_cell_256m
  - source_storage_cell_1m
  - source_storage_cell_4m
  - source_storage_cell_16m
  - source_storage_cell_64m
  - source_storage_cell_256m
  - mana_storage_cell_1m
  - mana_storage_cell_4m
  - mana_storage_cell_16m
  - mana_storage_cell_64m
  - mana_storage_cell_256m
  - experience_storage_cell_1m
  - experience_storage_cell_4m
  - experience_storage_cell_16m
  - experience_storage_cell_64m
  - experience_storage_cell_256m
  - portable_item_cell_1m
  - portable_item_cell_4m
  - portable_item_cell_16m
  - portable_item_cell_64m
  - portable_item_cell_256m
  - portable_fluid_cell_1m
  - portable_fluid_cell_4m
  - portable_fluid_cell_16m
  - portable_fluid_cell_64m
  - portable_fluid_cell_256m
  - portable_chemical_cell_1m
  - portable_chemical_cell_4m
  - portable_chemical_cell_16m
  - portable_chemical_cell_64m
  - portable_chemical_cell_256m
  - portable_source_cell_1m
  - portable_source_cell_4m
  - portable_source_cell_16m
  - portable_source_cell_64m
  - portable_source_cell_256m
  - portable_mana_cell_1m
  - portable_mana_cell_4m
  - portable_mana_cell_16m
  - portable_mana_cell_64m
  - portable_mana_cell_256m
  - portable_experience_cell_1m
  - portable_experience_cell_4m
  - portable_experience_cell_16m
  - portable_experience_cell_64m
  - portable_experience_cell_256m
  - sky_bronze_ingot
  - sky_bronze_block
  - sky_osmium_ingot
  - sky_osmium_block
---

# MEGA Cells: Almacenamiento

<GameScene zoom="8" background="transparent">
  <ImportStructure src="assets/assemblies/drive_cells.snbt" />
  <IsometricCamera yaw="195" pitch="10" />
</GameScene>

## [Celdas de almacenamiento](ae2:items-blocks-machines/storage_cells.md) MEGA

<Row>
  <ItemImage id="mega_item_cell_housing" scale="4" />
  <ItemImage id="item_storage_cell_1m" scale="4" />
  <ItemImage id="item_storage_cell_4m" scale="4" />
  <ItemImage id="item_storage_cell_16m" scale="4" />
  <ItemImage id="item_storage_cell_64m" scale="4" />
  <ItemImage id="item_storage_cell_256m" scale="4" />
</Row>

Como se mencionó antes, el <ItemLink id="ae2legacyaddons:accumulation_processor" /> es el primer paso para montar
cualquier infraestructura MEGA, y eso incluye, para empezar, sus propios niveles superiores de celdas de almacenamiento.
Con este procesador, un <ItemLink id="ae2:cell_component_256k" /> puede llevarse *todavía más allá*, desde **1M**
(equivalente a "1024k") hasta el nivel M más alto de **256M**, más de *mil* veces la capacidad de 256k.

<RecipeFor id="cell_component_1m" />
<RecipeFor id="cell_component_4m" />
<RecipeFor id="cell_component_16m" />
<RecipeFor id="cell_component_64m" />
<RecipeFor id="cell_component_256m" />

Por supuesto, un almacenamiento más capaz también requiere una carcasa más capaz, y aquí es donde entra algo más de acero
del cielo para fabricar una carcasa de celda de objetos para tus nuevos componentes de nivel M.

<Row>
  <RecipeFor id="mega_item_cell_housing" />
  <Recipe id="cells/standard/item_storage_cell_1m" />
  <Recipe id="cells/standard/item_storage_cell_1m_with_housing" />
</Row>

Para los fluidos y todo lo demás, también hay carcasas dedicadas. Resulta que la piedra del cielo es lo bastante potente
como para alearse con otros metales y formar también las celdas correspondientes, como el cobre para fabricar carcasas
de celdas de fluidos de **bronce del cielo**. Incluso fuera de esta guía, cualquier cosa que se te ocurra puede estar
soportada por MEGA con una celda dedicada y su propio tipo de carcasa.

<Row>
  <ItemImage id="sky_bronze_ingot" scale="4" />
  <ItemImage id="mega_fluid_cell_housing" scale="4" />
  <ItemImage id="fluid_storage_cell_1m" scale="4" />
  <ItemImage id="fluid_storage_cell_4m" scale="4" />
  <ItemImage id="fluid_storage_cell_16m" scale="4" />
  <ItemImage id="fluid_storage_cell_64m" scale="4" />
  <ItemImage id="fluid_storage_cell_256m" scale="4" />
</Row>

<Row>
  <Recipe id="transform/sky_bronze_ingot" />
  <RecipeFor id="mega_fluid_cell_housing" />
</Row>

## [Celdas portátiles](ae2:items-blocks-machines/storage_cells.md#portable-item-storage) MEGA

MEGA también ofrece versiones portátiles de todas sus celdas, igual que el propio AE2, aunque la mayor capacidad de estas
celdas exige bastante más energía. Por ello, ten en cuenta que se fabrican con una <ItemLink id="ae2:dense_energy_cell" />
en lugar de una <ItemLink id="ae2:energy_cell" /> normal.

Aunque estas celdas portátiles también admiten toda la gama de [mejoras](ae2:items-blocks-machines/upgrade_cards.md) que
admiten las celdas portátiles ME normales, su batería más grande y su mayor consumo de energía hacen que la
<ItemLink id="ae2:energy_card" /> normal no sea *del todo* suficiente para ellas. Para esto, solo sirve la
<ItemLink id="ae2legacyaddons:greater_energy_card" />.

<Row>
  <RecipeFor id="portable_item_cell_1m" />
</Row>
