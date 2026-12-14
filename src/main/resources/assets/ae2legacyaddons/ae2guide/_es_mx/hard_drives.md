---
navigation:
  title: Discos duros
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

# Discos duros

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

Los **discos duros** son celdas de almacenamiento que van en una <ItemLink id="ae2:drive" /> o en un
<ItemLink id="ae2:me_chest" /> como cualquier otra, pero sin límite en la cantidad de tipos que pueden contener. Una
[celda de almacenamiento](ae2:items-blocks-machines/storage_cells.md) normal contiene hasta 63 tipos y gasta parte de sus
[bytes](ae2:ae2-mechanics/bytes-and-types.md) en cada uno; un disco duro solo cuenta cuánto contiene, sin importar
cuántos objetos o fluidos distintos lo formen. Son el equivalente de los complementos *AE2 Things* y *AE2 MEGA Things*.

## Capacidad

Cada disco duro contiene una cantidad total fija, que depende de su nivel: 1,000 unidades por cada "k" y 1,000,000 por
cada "M". En los discos de objetos una unidad es un objeto; en los de fluidos y químicos, una cubeta.

| Disco duro                                     | Capacidad   |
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

Los discos duros de fluidos y de químicos contienen las mismas cantidades, en cubetas. Los de químicos requieren
*Mekanism* y, como las [celdas de almacenamiento de químicos](appmek.md), no admiten químicos radiactivos.

## Fabricación

Los discos duros se construyen sobre sus propias carcasas, que se fabrican a partir de la carcasa de la celda de
almacenamiento correspondiente: las carcasas ME parten de las de AE2, y las carcasas MEGA, de las de
[MEGA](mega_cells.md).

<Row>
  <RecipeFor id="item_hard_drive_housing" />
  <RecipeFor id="fluid_hard_drive_housing" />
</Row>

<Row>
  <RecipeFor id="mega_item_hard_drive_housing" />
  <RecipeFor id="mega_fluid_hard_drive_housing" />
</Row>

Con *Mekanism*, las carcasas de químicos parten de las [carcasas de celda de químicos](appmek.md):

<Row>
  <RecipeFor id="chemical_hard_drive_housing" fallbackText="" />
  <RecipeFor id="mega_chemical_hard_drive_housing" fallbackText="" />
</Row>

Al igual que las celdas de almacenamiento, el disco se puede fabricar desde cero o añadiendo un componente de
almacenamiento a su carcasa. Se usan los mismos componentes de almacenamiento que las celdas de ese nivel.

<Row>
  <Recipe id="hard_drives/item_hard_drive_1k" />
  <Recipe id="hard_drives/item_hard_drive_1k_with_housing" />
</Row>

Un disco duro vacío se puede desmontar en su carcasa y su componente usándolo mientras te agachas.

## Configuración

Los discos duros se pueden configurar en un <ItemLink id="ae2:cell_workbench" /> como cualquier otra celda de
almacenamiento: se pueden particionar y admiten la <ItemLink id="ae2:inverter_card" />, la
<ItemLink id="ae2:void_card" /> y, en los discos de objetos, la <ItemLink id="ae2:fuzzy_card" />.

Para evitar que se acumule almacenamiento dentro del almacenamiento, un disco duro no acepta celdas de almacenamiento que
tengan algo dentro, y él mismo solo se puede almacenar mientras está vacío.

## Dónde se guarda el contenido

Un disco duro no lleva su contenido en el objeto: este se guarda en los datos del mundo, y el objeto solo contiene un ID
que apunta a él. Así el objeto sigue siendo ligero sin importar cuánto almacene. El ID se asigna la primera vez que el
disco almacena algo, y se muestra en su descripción con las descripciones avanzadas activadas (**F3 + H**). Los discos
duros son resistentes al fuego y no se apilan.

Si se pierde un disco duro con contenido, su contenido no se pierde: el comando `/ae2legacyaddons harddrive id`, usado
mientras sostienes un disco, muestra su ID, y un operador puede recuperar un disco con ese contenido con
`/ae2legacyaddons harddrive recover <id>`. Ten a mano el ID de tus discos más importantes.
