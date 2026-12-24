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

Con *Botania* instalado, la red ME maneja **maná**, como hacía el complemento *Applied Botanics*. Sin Botania, nada de
esta página está disponible y sus recetas no se muestran.

El maná se cuenta en **pools**: una pool es el maná de una Mana Pool llena, 1.000.000. Aparece en los terminales y en
JEI, y va a todos los sitios a los que AE2 mueve recursos:

* Los <ItemLink id="ae2:import_bus" /> y los <ItemLink id="ae2:export_bus" /> sacan maná de las Mana Pools y se lo dan
  a cualquier cosa que lo acepte; un <ItemLink id="ae2:storage_bus" /> sobre una Mana Pool hace que su maná forme parte
  de la red. Una Mana Pool creativa muestra maná infinito.
* Una <ItemLink id="ae2:interface" /> configurada para maná guarda hasta una pool en cada ranura. Los Mana Spreaders
  pueden dispararle, y una Spark encima de ella intercambia maná con las Sparks de alrededor, como hace una Mana Pool.
* En un terminal, haz clic en el maná con una Mana Tablet u otro objeto de maná para llenarlo, o haz clic en el
  terminal con uno para vaciarlo en la red.

Para filtrar un bus o una celda para maná, arrástralo desde JEI a sus ranuras de configuración. Pulsar **U** sobre el
maná en JEI muestra todas las recetas de Botania que lo usan.

## Celdas de almacenamiento de maná

<Row>
  <ItemImage id="mana_storage_cell_1k" scale="3" />
  <ItemImage id="mana_storage_cell_4k" scale="3" />
  <ItemImage id="mana_storage_cell_16k" scale="3" />
  <ItemImage id="mana_storage_cell_64k" scale="3" />
  <ItemImage id="mana_storage_cell_256k" scale="3" />
</Row>

Las celdas de almacenamiento de maná guardan solo maná, 500 por cada byte: alrededor de media pool en una celda de 1k,
cuatro veces más en cada nivel. Como el maná es un único tipo de recurso, no ocupa bytes por su tipo. Con una
<ItemLink id="ae2:void_card" />, el maná que ya no cabe se destruye en lugar de rechazarse.

<Row>
  <RecipeFor id="mana_cell_housing" fallbackText="" />
  <RecipeFor id="mana_storage_cell_1k" fallbackText="" />
</Row>

Las **celdas de maná portátiles** funcionan como las celdas portátiles de AE2, con su propio terminal. También son
objetos de maná: las herramientas de Botania que lleves en el inventario sacan maná de ellas, y una Mana Pool las llena
o las vacía.

<Row>
  <ItemImage id="portable_mana_cell_1k" scale="3" />
  <RecipeFor id="portable_mana_cell_1k" fallbackText="" />
</Row>

Las capacidades mayores llegan con las celdas de maná de MEGA, de 1M a 256M. Su carcasa se hace en una Terrestrial
Agglomeration Plate, con una carcasa de celda de maná ME, una Mana Pearl, un Mana Diamond, polvo de piedra celeste y
vidrio de cuarzo vibrante, por dos pools de maná.

<Row>
  <ItemImage id="mega_mana_cell_housing" scale="3" />
  <ItemImage id="mana_storage_cell_1m" scale="3" />
  <ItemImage id="mana_storage_cell_256m" scale="3" />
</Row>

<ItemImage id="creative_mana_storage_cell" scale="3" />

La **celda de almacenamiento de maná ME creativa**, que solo está en el inventario creativo, tiene maná infinito, y
acepta y destruye todo el maná que se le da.

## Túnel P2P de maná

<ItemImage id="mana_p2p_tunnel" scale="3" />

El **túnel punto a punto de maná** lleva maná desde su entrada a sus salidas, que se lo dan a los bloques a los que
miran. Su entrada recibe maná como una Mana Pool, de los Mana Spreaders y las Sparks, y lo saca de la Mana Pool o la
<ItemLink id="ae2:interface" /> a la que mira. Para sintonizar un <ItemLink id="ae2:me_p2p_tunnel" /> con él, haz clic
derecho sobre él con cualquier pétalo de Botania.

## Pila de maná de fluix

<Row>
  <ItemImage id="fluix_mana_pool" scale="3" />
  <RecipeFor id="fluix_mana_pool" fallbackText="" />
</Row>

La **pila de maná de fluix** es una Mana Pool cuyo maná es el de la red: todo el maná que entra en ella se guarda en la
red, y todo el que da sale de ahí. Los Mana Spreaders la llenan y sacan maná de ella, las Sparks intercambian maná con
ella, los objetos que se le tiran se infunden con el maná de la red, y los catalizadores que tenga debajo funcionan como
bajo cualquier Mana Pool. También funciona su cambio entre cargar y vaciar objetos de maná con la Wand of the Forest.
Ocupa un canal.

## Corporea

Una **Corporea Spark** encima de una <ItemLink id="ae2:interface" /> pone los objetos de la red ME al alcance de la red
de Corporea: un Corporea Index los cuenta y los saca como hace con los de un cofre. Deja vacías las ranuras de
configuración de la interfaz: si tienen algo, solo ofrece los objetos que guarda ella misma.

Una red de Corporea necesita una **Master Corporea Spark**, que nunca ve el bloque sobre el que está. Ponla en un bloque
que no tenga nada que ofrecer, como un Corporea Block, y una Corporea Spark normal en la interfaz.

Para pedir objetos, ponte junto a un Corporea Index y escribe en el chat cuántos y cuáles, por ejemplo
`20 lingote de oro`:

* En un mundo de un jugador, los nombres van en el idioma de tu juego, con sus acentos. En un servidor dedicado van
  siempre en inglés (`20 gold ingot`), sea cual sea tu idioma.
* Las palabras de cantidad, como `stack of` o `all`, van siempre en inglés. `count lingote de oro` solo cuenta, y
  `20 this` pide el objeto que tengas en la mano.
* Sin escribir nombres: abre un inventario, apunta a un objeto y pulsa **C**. Pide uno; con **Ctrl**, medio stack, y con
  **Shift**, uno entero. La tecla se puede cambiar en los controles.

## Crafteos de Botania con proveedores de patrones

Un <ItemLink id="ae2:pattern_provider" /> que toque uno de estos bloques por una cara, no en diagonal, craftea con
ellos, y recibe el resultado en su inventario de retorno, sin plano de aniquilación ni tolva:

* **Terrestrial Agglomeration Plate**: los objetos se ponen sobre la placa, un crafteo cada vez.
* **Runic Altar**: los objetos entran en el altar, y este craftea por sí solo, sin Wand of the Forest. La Livingrock es
  uno de los objetos del patrón. Las runas que la receta conserva vuelven al proveedor junto con el resultado.
* **Mana Pool** (también las pilas de maná de fluix): los objetos se ponen en la pool, que los infunde de uno en uno
  cada tick, muchos crafteos a la vez. Solo se envían los objetos que la pool puede infundir con el catalizador que
  tenga debajo.

Al codificar una de estas recetas con el **+** de JEI en un <ItemLink id="ae2:pattern_encoding_terminal" />, su maná
también se pone en el patrón, así que la red lo tiene en cuenta al planificar y el proveedor lo envía junto con los
objetos. El maná que aún no cabe en el bloque espera en él hasta que la receta lo necesita; se pierde si el bloque se
rompe. Una Mana Pool tiene su propio maná, así que puedes quitar el maná del patrón de una pool que alimenten Mana
Spreaders; el maná de una pila de maná de fluix ya es el de la red.

Con estos bloques no hace falta el modo de bloqueo: la placa y el altar reciben un crafteo cada vez de todos modos, y
una pool acepta muchos. Con maná en el patrón, el modo de bloqueo incluso impide que un proveedor envíe nada a una pool
a la que le quede maná.

## Créditos

*Applied Botanics* es un complemento de ramidzkh, reconstruido aquí. *Botania* es de Vazkii; esta integración funciona
con *Botania Revived*, de VelronDevs.
