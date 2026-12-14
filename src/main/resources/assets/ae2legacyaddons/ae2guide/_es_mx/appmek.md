---
navigation:
  title: Applied Mekanistics
  icon: chemical_storage_cell_1k
  parent: index.md
  position: 030
categories:
  - applied mekanistics
item_ids:
  - chemical_cell_housing
  - chemical_storage_cell_1k
  - chemical_storage_cell_4k
  - chemical_storage_cell_16k
  - chemical_storage_cell_64k
  - chemical_storage_cell_256k
  - portable_chemical_cell_1k
  - portable_chemical_cell_4k
  - portable_chemical_cell_16k
  - portable_chemical_cell_64k
  - portable_chemical_cell_256k
  - chemical_p2p_tunnel
---

# Applied Mekanistics

<Row>
  <ItemImage id="chemical_storage_cell_1k" scale="4" />
  <ItemImage id="chemical_storage_cell_4k" scale="4" />
  <ItemImage id="chemical_storage_cell_16k" scale="4" />
  <ItemImage id="chemical_storage_cell_64k" scale="4" />
  <ItemImage id="chemical_storage_cell_256k" scale="4" />
</Row>

Con *Mekanism* instalado, la red ME maneja sus **químicos** junto a los objetos y los fluidos, como hacía el complemento
*Applied Mekanistics*. Sin Mekanism, nada de esta página está disponible y sus recetas no se muestran.

Los químicos se miden como los fluidos, en cubetas, y van a todos los sitios a los que van los fluidos:

* <ItemLink id="ae2:import_bus" />, <ItemLink id="ae2:export_bus" /> y <ItemLink id="ae2:storage_bus" /> mueven los
  químicos de los bloques a los que miran y acceden a ellos.
* <ItemLink id="ae2:interface" /> y <ItemLink id="ae2:pattern_provider" /> mantienen químicos en reserva y los
  introducen en las máquinas como ingredientes de los patrones; las tuberías de Mekanism pueden llenarlos y vaciarlos.
* En un terminal, haz clic en un químico con un tanque o una bombona para llenarlo, o haz clic en el terminal con uno
  para vaciarlo en la red.

Los terminales colocados antes de instalar Mekanism no muestran los químicos al principio: los terminales de AE2
recuerdan qué tipos de recursos muestran, y los químicos todavía no estaban entre ellos. Actívalos una vez con el botón
**Configurar tipos visibles** del terminal. Los terminales colocados después los muestran desde el principio.

## Celdas de almacenamiento de químicos

Las celdas de almacenamiento de químicos contienen hasta 5 químicos distintos cada una, en los mismos niveles que las
celdas de AE2. No admiten químicos *radiactivos*, como los residuos nucleares, el polonio o el plutonio: esos van en la
[celda de químicos radiactivos](radioactive_cell.md) de MEGA.

<Row>
  <RecipeFor id="chemical_cell_housing" fallbackText="" />
  <RecipeFor id="chemical_storage_cell_1k" fallbackText="" />
</Row>

Las **celdas de químicos portátiles** funcionan como las celdas portátiles de AE2, con su propio terminal.

<Row>
  <ItemImage id="portable_chemical_cell_1k" scale="3" />
  <RecipeFor id="portable_chemical_cell_1k" fallbackText="" />
</Row>

Las capacidades mayores llegan con las celdas de químicos de MEGA, de 1M a 256M, y con los
[discos duros](hard_drives.md) de químicos, que contienen cualquier cantidad de químicos.

## Túnel punto a punto de químicos

<ItemImage id="chemical_p2p_tunnel" scale="3" />

El **túnel punto a punto de químicos** lleva químicos entre los bloques de su entrada y los de sus salidas, como hace el
túnel de fluidos con los fluidos. Sintoniza un <ItemLink id="ae2:me_p2p_tunnel" /> con él haciendo clic derecho sobre él
con uno de los tanques de químicos de Mekanism.

## OEC

Un <ItemLink id="ae2:storage_bus" /> colocado contra cualquier cara de un monitor OEC de Mekanism accede a los objetos de la
frecuencia OEC del monitor. Si el monitor no es público, quien colocó el bus de almacenamiento debe tener permiso para
usarlo.
