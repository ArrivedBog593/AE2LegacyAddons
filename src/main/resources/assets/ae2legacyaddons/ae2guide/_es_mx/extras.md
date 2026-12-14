---
navigation:
  title: Extras
  icon: mega_interface
  parent: mega_cells.md
  position: 060
categories:
  - megacells
item_ids:
  - mega_interface
  - cell_dock
  - portable_cell_workbench
---

# MEGA Cells: Extras

Con la premisa principal del complemento ya cubierta, terminamos con algunas de las características y añadidos extra más
pequeños que ofrece MEGA, tanto para completar el conjunto como para experimentar un poco más.

## Interfaz MEGA

<Row>
  <BlockImage id="mega_interface" scale="4" />
  <GameScene zoom="4" background="transparent">
    <ImportStructure src="assets/assemblies/cable_mega_interface.snbt" />
  </GameScene>
</Row>

Como complemento del <ItemLink id="ae2legacyaddons:mega_pattern_provider" />, la **interfaz MEGA** es una versión de
doble capacidad de la <ItemLink id="ae2:interface" />. El doble de ranuras, el doble de E/S y rendimiento, y el doble de
mantenimiento de existencias.

<RecipeFor id="mega_interface" />
<RecipeFor id="cable_mega_interface" />

## Banco de trabajo de celdas portátil

<ItemImage id="portable_cell_workbench" scale="4" />

Algo fuera de lo habitual para el resto del complemento, el **banco de trabajo de celdas portátil** es una versión...
*más pequeña* del <ItemLink id="ae2:cell_workbench" />. Tan pequeña, de hecho, que cabe en la palma de tu mano, y aun
así puede configurar cualquier celda de almacenamiento con normalidad.

Uno solo puede preguntarse cómo cupo un banco de trabajo entero en esta cosa.

<RecipeFor id="portable_cell_workbench" />

## Base de celdas

<GameScene zoom="8" background="transparent">
  <ImportStructure src="assets/assemblies/cell_dock.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

Por último, tenemos algo que de nuevo es más pequeño en lugar de más grande, y por eso parecía más fuera de lugar que
otra cosa llamarlo un objeto "MEGA".

La **base de celdas ME** es, en cierto modo, como una versión más compacta del <ItemLink id="ae2:me_chest" />, capaz de
contener una celda de almacenamiento a la vez. Aunque carece de parte de la funcionalidad extra del cofre (en concreto,
su terminal integrado), sigue siendo un buen proveedor de almacenamiento compacto. En particular, como es una
[subparte de cable](ae2:ae2-mechanics/cable-subparts.md) "plana", un solo cable puede contener varias bases de celdas en
el mismo espacio de un bloque. Quizá resulte útil en el caso de una subred compacta que necesite algún tipo de
almacenamiento temporal de respaldo.

<RecipeFor id="cell_dock" />

## "Colores clásicos de celdas"

Como un guiño visual opcional, MEGA incluye el siguiente paquete de recursos, que puedes activar si quieres.

![Paquete de recursos de colores clásicos de celdas](assets/diagrams/cell_colours_pack.png)

En las versiones de AE2 y sus complementos anteriores a Minecraft 1.21, las antiguas texturas de cualquier conjunto de
celdas de almacenamiento seguían un esquema de 5 colores, empezando por un marrón rojizo para las celdas de 1k y pasando
por el amarillo, el verde y el azul hasta un violeta claro o lavanda final para las de 256k. MEGA también seguía esta
tendencia con sus propios niveles de celdas, empezando por un rojo intenso en 1M y terminando con un violeta más intenso
en 256M.

![Texturas antiguas de las celdas](assets/diagrams/cell_colours_old.png)

Con la renovación más amplia de texturas introducida en AE2 después de 1.20.x, las celdas de almacenamiento también se
adaptaron a una paleta de colores algo más amplia: las celdas de almacenamiento base de AE2 siguen un cambio de tono del
azul al verde a lo largo de sus niveles, y MEGA pretende continuar esa progresión del amarillo al rojo y al rosa. Aunque
esto también está bastante bien, no parecía mala idea incluir la opción del antiguo sistema de colores para quienes lo
prefieran al actual.

![Colores de las celdas de AE2](assets/diagrams/cell_colours_ae2.png)
![Colores de las celdas MEGA](assets/diagrams/cell_colours_mega.png)
