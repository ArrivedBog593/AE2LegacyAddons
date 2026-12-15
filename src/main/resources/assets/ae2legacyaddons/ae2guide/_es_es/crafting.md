---
navigation:
  title: Fabricación automática MEGA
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

# MEGA Cells: Fabricación automática

<GameScene zoom="6" background="transparent">
  <ImportStructure src="assets/assemblies/crafting_cpu.snbt" />
  <IsometricCamera yaw="195" pitch="10" />
</GameScene>

## [CPUs de fabricación](ae2:items-blocks-machines/crafting_cpu_multiblock.md) MEGA

<Row>
  <BlockImage id="mega_crafting_unit" scale="4" />
  <BlockImage id="1m_crafting_storage" scale="4" />
  <BlockImage id="4m_crafting_storage" scale="4" />
  <BlockImage id="16m_crafting_storage" scale="4" />
  <BlockImage id="64m_crafting_storage" scale="4" />
  <BlockImage id="256m_crafting_storage" scale="4" />
</Row>

Al igual que con las celdas de almacenamiento, MEGA también ofrece sus niveles de almacenamiento más grandes para las
CPUs de fabricación. Aunque estos también requieren su propia versión de la <ItemLink id="ae2:crafting_unit" /> para
soportar su mayor potencia, siguen manejando con facilidad incluso los trabajos de fabricación más grandes gracias a su
mayor memoria, y además se ven *bastante geniales* en negro.

<RecipeFor id="mega_crafting_unit" />
<RecipeFor id="1m_crafting_storage" />
<RecipeFor id="4m_crafting_storage" />
<RecipeFor id="16m_crafting_storage" />
<RecipeFor id="64m_crafting_storage" />
<RecipeFor id="256m_crafting_storage" />

Como extra, MEGA también ofrece su propio equivalente de la <ItemLink id="ae2:crafting_accelerator" />, con la ventaja
de proporcionar no uno, sino *CUATRO* hilos de coprocesamiento en el espacio de cada bloque de coprocesador añadido.

<BlockImage id="mega_crafting_accelerator" scale="4" />
<RecipeFor id="mega_crafting_accelerator" />

Y para completar el paquete, también hay un equivalente MEGA del <ItemLink id="ae2:crafting_monitor" />. Este no
funciona de forma distinta al monitor normal, pero complementa a las unidades anteriores para quienes quieran mantener
cierta coherencia estética y conservar el mismo aspecto oscuro y elegante en todo el multibloque de su CPU.

<BlockImage id="mega_crafting_monitor" scale="4" />
<RecipeFor id="mega_crafting_monitor" />

## Proveedor de patrones MEGA

<Row>
  <BlockImage id="mega_pattern_provider" scale="4" />
  <GameScene zoom="4" background="transparent">
    <ImportStructure src="assets/assemblies/cable_mega_pattern_provider.snbt" />
  </GameScene>
</Row>

Como complemento del <ItemLink id="ae2:pattern_provider" />, el **proveedor de patrones MEGA** sigue la tendencia de
ofrecer variantes más grandes de los dispositivos de AE2 al duplicar la capacidad de patrones, permitiendo guardar y
manejar un total de 18 patrones. Como el normal, admite cualquier tipo de
[patrón](ae2:items-blocks-machines/patterns.md), incluidos los patrones de fabricación para el
<ItemLink id="ae2:molecular_assembler" />.

<Row>
  <RecipeFor id="mega_pattern_provider" />
  <RecipeFor id="cable_mega_pattern_provider" />
</Row>

## Ensamblador molecular MEGA

<BlockImage id="mega_molecular_assembler" scale="4" />

El **ensamblador molecular MEGA** funciona como el <ItemLink id="ae2:molecular_assembler" />, pero realiza *cuatro*
trabajos de fabricación a la vez, cada uno a la velocidad de un ensamblador normal. Solo recibe trabajos de un
[proveedor de patrones](ae2:items-blocks-machines/pattern_provider.md) adyacente, así que no tiene ranura para un patrón
propio; su pantalla muestra un trabajo cada vez, con botones para pasar de uno a otro. Hasta 5
<ItemLink id="ae2:speed_card" /> aceleran todos los trabajos, y cada trabajo gasta tanta energía como un ensamblador
normal.

<RecipeFor id="mega_molecular_assembler" />
