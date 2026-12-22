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

Con *ExtendedAE* instalado, el proveedor de patrones, la interfaz y el ensamblador molecular de MEGA tienen versiones
más grandes, basadas en las extendidas de ExtendedAE: **MEGA Extended**. Con *AdvancedAE*, sus proveedores de patrones
avanzados también tienen versiones MEGA: **MEGA Advanced**. Cada una es tanto más grande que la máquina de ExtendedAE o
AdvancedAE como las máquinas de MEGA lo son respecto a las de AE2.

Tienen su propia pestaña en el inventario creativo, «MEGA Advanced Extended». Sin ExtendedAE o AdvancedAE, las máquinas
que lo necesitan no están disponibles y sus recetas no se muestran.

## MEGA Extended

Requieren ExtendedAE.

### Proveedor de patrones MEGA extendido

<Row>
  <BlockImage id="mega_extended_pattern_provider" scale="4" />
  <ItemImage id="cable_mega_extended_pattern_provider" scale="4" />
</Row>

El **proveedor de patrones MEGA extendido** guarda **72** patrones, el doble que el proveedor de patrones ME extendido
de ExtendedAE, en dos páginas de 36: los botones junto a los patrones cambian de página. Como el
<ItemLink id="mega_pattern_provider" />, acepta cualquier tipo de [patrón](ae2:items-blocks-machines/patterns.md), y
existe como bloque o como parte en un cable.

<Row>
  <Recipe id="network/mega_extended_pattern_provider" fallbackText="" />
  <Recipe id="network/mega_extended_pattern_provider_part" fallbackText="" />
</Row>

### Interfaz MEGA extendida

<Row>
  <BlockImage id="mega_extended_interface" scale="4" />
  <ItemImage id="cable_mega_extended_interface" scale="4" />
</Row>

La **interfaz MEGA extendida** tiene **72** ranuras, el doble que la interfaz ME extendida de ExtendedAE, en cuatro
páginas de 18, cada ranura de configuración encima de la ranura que mantiene en stock. Como la
<ItemLink id="mega_interface" />, acepta una <ItemLink id="ae2:crafting_card" /> y una <ItemLink id="ae2:fuzzy_card" />.

<Row>
  <Recipe id="network/mega_extended_interface" fallbackText="" />
  <Recipe id="network/mega_extended_interface_part" fallbackText="" />
</Row>

### Interfaz MEGA sobredimensionada

<Row>
  <BlockImage id="mega_oversize_interface" scale="4" />
  <ItemImage id="cable_mega_oversize_interface" scale="4" />
</Row>

La **interfaz MEGA sobredimensionada** es una interfaz MEGA extendida cuyas ranuras guardan tanto como las de la
interfaz ME sobredimensionada de ExtendedAE: 16 veces más por defecto, o lo que indique la configuración de ExtendedAE.

<Row>
  <Recipe id="network/mega_oversize_interface" fallbackText="" />
  <Recipe id="network/mega_oversize_interface_part" fallbackText="" />
</Row>

### Ensamblador molecular MEGA extendido

<BlockImage id="mega_extended_molecular_assembler" scale="4" />

El **ensamblador molecular MEGA extendido** realiza **32** trabajos de fabricación a la vez, mientras que el ensamblador
molecular extendido de ExtendedAE realiza 8 y el <ItemLink id="mega_molecular_assembler" />, 4. Como este último, solo
recibe trabajos de un [proveedor de patrones](ae2:items-blocks-machines/pattern_provider.md) adyacente, su pantalla
muestra un trabajo cada vez y hasta 5 <ItemLink id="ae2:speed_card" /> aceleran todos sus trabajos.

<Recipe id="network/mega_extended_molecular_assembler" fallbackText="" />

### Prensadores extendido y MEGA extendido

<Row>
  <BlockImage id="extended_inscriber" scale="4" />
  <BlockImage id="mega_extended_inscriber" scale="4" />
  <BlockImage id="mega_advanced_extended_inscriber" scale="4" />
</Row>

El **prensador extendido** era de ExtendedAE hasta la versión 1.21.1, y vuelve aquí: hace **4** trabajos de inscripción
a la vez, cada uno con sus propias prensas, entrada y salida, a la velocidad del <ItemLink id="ae2:inscriber" /> (hasta
4 <ItemLink id="ae2:speed_card" />). El **prensador MEGA extendido** hace **16**: los 4 de MEGA por los 4 de
ExtendedAE. Sus pantallas muestran un trabajo cada vez.

Son de la misma familia que el [prensador avanzado](ae2_things_machines.md), con sus candados para las prensas y los
ajustes del prensador, y lo que la automatización pone en cola se mantiene igualado entre los trabajos de inscripción
con el mismo objeto y los trabajos sin entrada cuyas prensas lo aceptan, así que un proveedor de patrones que mete un
stack entero mantiene ocupados todos los trabajos. Lo que pones a mano se queda en su trabajo.

El prensador extendido se fabrica en el ensamblador de cristales de ExtendedAE con un <ItemLink id="ae2:inscriber" />, 3
<ItemLink id="ae2:capacity_card" /> y un procesador concurrente, como era en ExtendedAE; el MEGA, con él y un
<ItemLink id="accumulation_processor" />.

<Recipe id="network/mega_extended_inscriber" fallbackText="" />

El <ItemLink id="mega_advanced_extended_inscriber" /> es el [prensador MEGA avanzado](ae2_things_machines.md)
extendido de la misma forma: **16** trabajos de inscripción a la velocidad del prensador avanzado, con hasta 5
<ItemLink id="ae2:speed_card" /> (2 ticks por trabajo con las 5). Se fabrica en el ensamblador de cristales con un
<ItemLink id="mega_advanced_inscriber" />, 3 <ItemLink id="ae2:capacity_card" /> y un procesador concurrente.

<Recipe id="network/mega_advanced_extended_inscriber" fallbackText="" />

### Fabricarlas a partir de las máquinas de MEGA

Salvo los prensadores, cada máquina MEGA Extended de arriba es la máquina de ExtendedAE más un
<ItemLink id="accumulation_processor" />.
También se pueden fabricar en el **ensamblador de cristales** de ExtendedAE a partir de la máquina de MEGA, con lo que
la receta de ExtendedAE añade a la de AE2:

* Proveedor de patrones MEGA extendido: un <ItemLink id="mega_pattern_provider" />, 3
  <ItemLink id="ae2:capacity_card" />, 3 <ItemLink id="minecraft:crafting_table" />, un procesador concurrente y 6
  <ItemLink id="ae2:fluix_glass_cable" />.
* Interfaz MEGA extendida: una <ItemLink id="mega_interface" />, 3 <ItemLink id="ae2:capacity_card" />, 3
  <ItemLink id="minecraft:glass" />, un procesador concurrente y 6 <ItemLink id="ae2:fluix_glass_cable" />.
* Interfaz MEGA sobredimensionada: una interfaz MEGA extendida, un búfer ME de ingredientes, 2 procesadores
  concurrentes, 2 <ItemLink id="ae2:annihilation_core" /> y 2 <ItemLink id="ae2:formation_core" />.
* Ensamblador molecular MEGA extendido: un <ItemLink id="mega_molecular_assembler" />, 3
  <ItemLink id="ae2:molecular_assembler" />, 4 procesadores concurrentes, 4 <ItemLink id="ae2:fluix_dust" />, 3
  <ItemLink id="ae2:engineering_processor" /> y una <ItemLink id="ae2:speed_card" />.

Sirven cables de cristal de cualquier color, y el bloque o la parte del proveedor o de la interfaz.

## MEGA Advanced

Requieren AdvancedAE.

<Row>
  <BlockImage id="mega_advanced_pattern_provider" scale="4" />
  <ItemImage id="cable_mega_advanced_pattern_provider" scale="4" />
  <BlockImage id="mega_extended_advanced_pattern_provider" scale="4" />
  <ItemImage id="cable_mega_extended_advanced_pattern_provider" scale="4" />
</Row>

Los proveedores de patrones avanzados de AdvancedAE pueden enviar cada entrada de un patrón a una cara distinta,
elegida en un patrón de procesamiento avanzado del codificador de patrones avanzado de AdvancedAE. Sus versiones MEGA
hacen lo mismo con el doble de patrones:

* El **proveedor de patrones MEGA avanzado** guarda **18** patrones, el doble que el proveedor de patrones avanzado de
  AdvancedAE.
* El **proveedor de patrones MEGA extendido avanzado** guarda **72**, el doble que el proveedor de patrones extendido
  avanzado de AdvancedAE, en dos páginas de 36.

Los dos existen como bloque o como parte en un cable, y tienen una ranura para tarjetas de mejora como la tarjeta de
almas. Cada uno es el proveedor de AdvancedAE más un <ItemLink id="accumulation_processor" />, o el proveedor de MEGA
hecho avanzado igual que AdvancedAE hace los suyos:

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

Si además está instalado ExtendedAE, el proveedor de patrones MEGA extendido avanzado también se puede fabricar en el
ensamblador de cristales a partir del MEGA avanzado, con lo mismo que el proveedor de patrones MEGA extendido de arriba.

## Mejorar máquinas colocadas

Las mejoras convierten una máquina ya colocada en una más grande, conservando sus patrones, objetos, ajustes y
tarjetas: agáchate y haz clic derecho en la máquina, bloque o parte, con la mejora en la mano. La mejora se gasta. Cada
una cuesta solo lo que añade la máquina más grande, así que mejorar no hace perder nada respecto a fabricar la máquina
de nuevo. Su descripción indica qué mejoran.

<Row>
  <ItemImage id="mega_upgrade" scale="4" />
  <ItemImage id="mega_extended_pattern_provider_upgrade" scale="4" />
  <ItemImage id="mega_extended_interface_upgrade" scale="4" />
</Row>

La **mejora MEGA** convierte una máquina en su versión MEGA: el <ItemLink id="ae2:pattern_provider" />, la
<ItemLink id="ae2:interface" /> y el <ItemLink id="ae2:molecular_assembler" /> de AE2, y también los proveedores de
patrones, las interfaces y el ensamblador molecular de ExtendedAE y AdvancedAE, y los prensadores avanzado y extendido
y la cámara de crecimiento de cristales. Un ensamblador molecular solo se mejora cuando ha terminado sus trabajos.

<Recipe id="upgrade/mega_upgrade" />

La **mejora de proveedor de patrones MEGA extendido** y la **mejora de interfaz MEGA extendida** convierten el proveedor
y la interfaz de MEGA en los MEGA Extended. Se fabrican en el ensamblador de cristales como las máquinas MEGA Extended
de arriba, con un <ItemLink id="accumulation_processor" /> en lugar de la máquina de MEGA.

Las propias **mejora del proveedor de patrones avanzado** y **mejora de capacidad del proveedor de patrones avanzado**
de AdvancedAE también funcionan con los proveedores de MEGA: la primera convierte los proveedores MEGA y MEGA extendido
en MEGA avanzado y MEGA extendido avanzado, y la segunda convierte el proveedor de patrones MEGA avanzado en el MEGA
extendido avanzado.

## Créditos

*ExtendedAE* es de GlodBlock y *AdvancedAE* de Pedroksl: las máquinas de esta página se basan en las suyas.
