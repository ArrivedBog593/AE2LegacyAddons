---
navigation:
  title: Celda de químicos radiactivos
  icon: radioactive_chemical_cell
  parent: mega_cells.md
  position: 050
categories:
  - megacells
item_ids:
  - radioactive_cell_component
  - radioactive_chemical_cell
---

# MEGA Cells: Celda de químicos radiactivos

Como parte de su integración más amplia con otros complementos, MEGA incluye una segunda celda especializada, exclusiva
para quienes también usen *Mekanism* y el complemento ***Applied Mekanistics***. Si no usas ninguno de los dos y las
recetas de abajo aparecen con error, puedes ignorar esta página y hacer como si esta celda no existiera.

## Celda de químicos radiactivos

<Row>
  <ItemImage id="radioactive_cell_component" scale="3" />
  <ItemImage id="radioactive_chemical_cell" scale="3" />
</Row>

La **celda de almacenamiento de químicos radiactivos MEGA**, como su nombre indica, complementa a las celdas de
almacenamiento normales que ofrece *Applied Mekanistics* (y la propia integración de MEGA con él) para almacenar los
"químicos" de *Mekanism*. Normalmente, al usar las celdas de químicos normales, quizá hayas notado que tienen una
limitación: no almacenan ningún químico *radiactivo*, que en Mekanism incluye principalmente los *residuos nucleares*, el
*polonio* y el *plutonio*. La celda radiactiva, por supuesto, no almacena *nada más* que esos químicos.

<Row>
  <RecipeFor id="radioactive_cell_component" />
  <RecipeFor id="radioactive_chemical_cell" />
</Row>

La celda radiactiva se parece bastante a la <ItemLink id="ae2legacyaddons:bulk_item_cell" /> en que solo puede almacenar
un único tipo de químico radiactivo y debe estar particionada para funcionar. Sin embargo, ahí terminan las similitudes
entre ambas: la celda radiactiva solo almacena una cantidad finita de ese químico, con un máximo de *256
[bytes](ae2:ae2-mechanics/bytes-and-types.md)*. Eso equivale, sin embargo, a *2048 cubetas* (o lo que caben en 4 barriles
de residuos nucleares) de ese químico radiactivo en el espacio de una sola celda.

![Celda radiactiva con polonio](assets/diagrams/radioactive_cell.png)

Para contener y almacenar sustancias tan volátiles, la celda necesita bastante más energía para mantenerlas (¡de alguna
manera!) en un estado relativamente estable. En comparación con el consumo habitual de 0.5 AE/tick de la
<ItemLink id="ae2:item_storage_cell_1k" />, 2.5 AE/t de la <ItemLink id="ae2:item_storage_cell_256k" /> y 5 AE/t de la
<ItemLink id="ae2legacyaddons:item_storage_cell_256m" />, una celda radiactiva consume nada menos que **250 AE/tick**
mientras está en un cofre o una unidad ME conectados.

Por último, para animar a quienes juegan con Mekanism a seguir gestionando sus residuos nucleares como corresponde, la
celda radiactiva sigue sin permitir explícitamente que se almacenen en ella los *residuos nucleares **gastados***. *Por
defecto*, no te vas a librar tan fácilmente de mantener bajo control tus centrales nucleares. Sin embargo, para quienes
aun así prefieran el camino fácil, este comportamiento se puede configurar. *Cómo* se configura se deja como ejercicio
para el lector.
