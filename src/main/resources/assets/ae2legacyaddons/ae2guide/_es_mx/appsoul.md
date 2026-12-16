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

Con *Industrial Foregoing Souls* y *Soulplied Energistics* instalados, la red ME maneja **almas**, el recurso con el que
funcionan las máquinas de Industrial Foregoing Souls, como hacía el complemento *Applied Soul*. Sin esos dos mods, nada
de esta página está disponible y sus recetas no se muestran.

Las almas se cuentan una a una. Aparecen en los terminales y en JEI, y van a todos los sitios a los que AE2 mueve
recursos: los <ItemLink id="ae2:import_bus" /> y los <ItemLink id="ae2:export_bus" /> las mueven, y una
<ItemLink id="ae2:interface" /> las mantiene en reserva para las tuberías de almas que tenga al lado. Para filtrar un
bus o una celda para almas, arrástralas desde JEI a sus ranuras de configuración.

## Conseguir almas

La **Soul Laser Base** de Industrial Foregoing Souls saca almas de un Warden retenido encima de ella, con taladros láser
apuntándole y una lente láser azul como catalizador.

<Row>
  <ItemImage id="soul_collector" scale="3" />
  <RecipeFor id="soul_collector" fallbackText="" />
</Row>

El **recolector de almas** lleva a la red las almas de todas las Soul Laser Base de su chunk, por sí solo, sin buses.
Cada **tarjeta de alcance** que lleve alcanza un anillo más de chunks a su alrededor: 3×3 chunks con una, 5×5 con dos.
Solo alcanza los chunks cargados. Su pantalla muestra las bases láser que alcanza, su alcance y las almas que recogió en
el último minuto. Ocupa un canal.

<RecipeFor id="range_card" fallbackText="" />

Un <ItemLink id="ae2:import_bus" /> sobre una Soul Laser Base también saca sus almas, una vez filtrado para almas: sin
filtro sacaría también la lente de la base.

## Celdas de almacenamiento de almas

<Row>
  <ItemImage id="soul_storage_cell_1k" scale="3" />
  <ItemImage id="soul_storage_cell_4k" scale="3" />
  <ItemImage id="soul_storage_cell_16k" scale="3" />
  <ItemImage id="soul_storage_cell_64k" scale="3" />
  <ItemImage id="soul_storage_cell_256k" scale="3" />
</Row>

Las celdas de almacenamiento de almas solo contienen almas, diez por cada byte: 10 240 en una celda de 1k, y cuatro
veces más en cada nivel. Con una <ItemLink id="ae2:void_card" />, las almas que ya no caben se destruyen en lugar de
rechazarse.

<Row>
  <RecipeFor id="soul_cell_housing" fallbackText="" />
  <RecipeFor id="soul_storage_cell_1k" fallbackText="" />
</Row>

Las celdas de almas de MEGA, de 1M a 256M, se construyen sobre su propia carcasa, que se fabrica en la cámara de
disolución de Industrial Foregoing.

<Row>
  <ItemImage id="mega_soul_cell_housing" scale="3" />
  <ItemImage id="soul_storage_cell_1m" scale="3" />
  <ItemImage id="soul_storage_cell_256m" scale="3" />
</Row>

## Acelerar máquinas

El **Soul Surge** de Industrial Foregoing Souls gasta almas para acelerar el bloque al que mira. La red ME puede hacer lo
mismo, con sus propias almas, de dos formas.

### Difusor de almas

<Row>
  <ItemImage id="soul_broadcast" scale="3" />
  <RecipeFor id="soul_broadcast" fallbackText="" />
</Row>

El **difusor de almas** acelera cada máquina enlazada a él como lo harían seis Soul Surges, por las almas de uno: un
alma cada 15 segundos por cada máquina. Alcanza máquinas a hasta 8 bloques en horizontal, 16 más por cada tarjeta de
alcance que lleve (hasta 40), a cualquier altura y en su misma dimensión. Su pantalla muestra cuántas de sus máquinas
trabajan en este momento, su alcance y las almas que gasta por minuto. Ocupa un canal.

<Row>
  <ItemImage id="broadcast_connect_tool" scale="3" />
  <RecipeFor id="broadcast_connect_tool" fallbackText="" />
</Row>

Las máquinas se enlazan con la **herramienta de enlace del difusor**:

* Haz clic derecho en un difusor de almas para seleccionarlo; vuelve a hacerlo para quitar la selección.
* Haz clic derecho en una máquina para enlazarla al difusor seleccionado, o para desenlazarla.
* Haz Shift + clic derecho al aire para quitar la selección.

Mientras la tienes en la mano, la herramienta resalta en verde el difusor seleccionado, en amarillo sus máquinas y en
rojo las máquinas de otros difusores.

Tanto el difusor como la herramienta se fabrican con una **estrella de Ender**, prensada en un
<ItemLink id="ae2:inscriber" />.

<RecipeFor id="ender_star" fallbackText="" />

### Tarjeta de almas

<Row>
  <ItemImage id="soul_card" scale="3" />
  <RecipeFor id="soul_card" fallbackText="" />
</Row>

La **tarjeta de almas** es una mejora que acelera el bloque que tiene delante aquello en lo que se instala: un
<ItemLink id="ae2:import_bus" />, un <ItemLink id="ae2:export_bus" />, una <ItemLink id="ae2:interface" /> o la interfaz
de MEGA. Los proveedores de patrones también la admiten, en una ranura propia junto a la de la tarjeta de inducción de
Applied Flux:

* <ItemLink id="ae2:cable_pattern_provider" />, el de AE2 y el de MEGA: el bloque al que mira.
* <ItemLink id="ae2:pattern_provider" />, el de AE2 y el de MEGA: cada máquina a la que empuja. Es decir, el lado hacia
  el que está orientado con la llave, o los seis si no lo está, como un proveedor rodeado de
  <ItemLink id="ae2:molecular_assembler" />.

Las interfaces y los proveedores de patrones de [MEGA Advanced Extended](mega_advanced_extended.md) la admiten de la
misma forma.

Su velocidad va de uno a seis Soul Surges: haz clic derecho con la tarjeta para subirla, y Shift + clic derecho para
bajarla. Cada máquina que acelera cuesta tantas almas como su velocidad cada 15 segundos.

### Lo que tienen en común

* Cada máquina la acelera uno solo a la vez: una que ya acelera un difusor, una tarjeta o un Soul Surge se deja en paz.
* Las máquinas que muestran que están paradas, como un horno apagado o una máquina de Mekanism que no está funcionando,
  se saltan y no cuestan almas hasta que vuelven a trabajar. Las demás máquinas se aceleran, y se pagan, todo el tiempo.
* Las propias máquinas de AE2, como el <ItemLink id="ae2:molecular_assembler" /> y el <ItemLink id="ae2:inscriber" />,
  también se aceleran, y solo cuestan almas mientras tienen trabajo.
* Los bloques con la etiqueta `c:tick_acceleration_disallowed` nunca se aceleran.

## Créditos

*Applied Soul* es un complemento de Y_Xiao233, reconstruido aquí. Las almas llegan a la red ME gracias a *Soulplied
Energistics*, de Buuz135. La tarjeta de almas sigue la idea del complemento *ME Soul Card*, de yrley.
