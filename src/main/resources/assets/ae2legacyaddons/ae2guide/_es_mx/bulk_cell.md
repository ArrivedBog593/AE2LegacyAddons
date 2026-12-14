---
navigation:
  title: Celda de objetos a granel
  icon: bulk_item_cell
  parent: mega_cells.md
  position: 040
categories:
  - megacells
item_ids:
  - bulk_item_cell
  - bulk_cell_component
  - compression_card
  - decompression_module
---

# MEGA Cells: Celda de objetos a granel

Pasamos ahora a la primera de las celdas de almacenamiento *especializadas* propias de MEGA. Aquí es donde las cosas se
ponen interesantes.

## Celda de objetos a granel

<Row>
  <ItemImage id="bulk_cell_component" scale="3" />
  <ItemImage id="bulk_item_cell" scale="3" />
</Row>

La **celda de almacenamiento de objetos MEGA a granel** es, en muchos sentidos, una especie de antítesis de la
[celda de almacenamiento convencional](ae2:items-blocks-machines/storage_cells.md).

Mientras que una celda estándar puede contener por lo general hasta 63 tipos de objetos distintos, la celda a granel
solo puede almacenar un único tipo. Esto, por sí solo, haría que la celda no tuviera mucho sentido, pero la celda a
granel tiene una ventaja clave: a diferencia de la cantidad finita de cada tipo de objeto en una celda estándar, una
celda a granel puede almacenar una cantidad ***infinita*** de ese único tipo de objeto. Y digo *infinita* de verdad, al
menos en la práctica. *(consulta la sección "El aburrido tema técnico" un poco más abajo si tienes curiosidad)*

También vale la pena señalar que la celda a granel no se puede fabricar con ninguna de las carcasas de celdas que
ofrecen AE2 o MEGA, sino que usa su propia carcasa de netherita, que siempre se fabrica desde cero junto con su
componente dedicado. Por este motivo, la celda a granel tampoco se puede desmontar en su componente y su carcasa, aunque
de todas formas no tendría mucho sentido hacerlo.

<Row>
  <RecipeFor id="bulk_cell_component" />
  <RecipeFor id="bulk_item_cell" />
</Row>

Una celda a granel recién fabricada aún no puede funcionar; primero hay que *particionarla* (filtrarla) para indicar qué
objeto almacenará. Esto se hace con un <ItemLink id="ae2:cell_workbench" /> o con nuestro práctico
<ItemLink id="portable_cell_workbench" />. Una vez hecho esto, la celda empezará a recibir ese objeto, e incluso se dará
prioridad a sí misma como el primer y probablemente único lugar al que se enviará ese objeto desde el momento en que se
establezca su filtro.

![Celda a granel vacía](assets/diagrams/bulk_cell_empty.png)
![Celda a granel particionada](assets/diagrams/bulk_cell_partitioned.png)
![Celda a granel con contenido](assets/diagrams/bulk_cell_with_contents.png)

Una vez que la celda ha empezado a recibir y almacenar su tipo de objeto, mientras el filtro siga siendo el mismo que el
objeto que ya contiene, seguirá funcionando y permitirá insertar y extraer más objetos igual que una celda normal. Sin
embargo, si el filtro se borra o se reemplaza por accidente, la celda dará error y no podrá aceptar objetos nuevos. Aun
así, permitirá extraer el contenido que ya tiene en caso de emergencia y para poder recuperarlo, y en cuanto se vuelva a
poner el filtro original o se vacíe la celda (con un nuevo filtro no vacío), volverá a funcionar con normalidad.

![Filtro de celda a granel que no coincide (vacío)](assets/diagrams/bulk_cell_mismatch_1.png)
![Filtro de celda a granel que no coincide (otro objeto)](assets/diagrams/bulk_cell_mismatch_2.png)

### El aburrido tema técnico sobre la capacidad:

Es habitual pensar que una "capacidad infinita" en cualquier mod de Minecraft no es más que el valor máximo de algún tipo
de dato numérico, como el límite en Java de un "int" (unos 2,140 millones), de un "long" (unos 9.2 *trillones*, o
9.2 \* 10^**18**) o incluso de un "double" (que ya alcanza *308* órdenes de magnitud, aunque aquí no serviría en absoluto
para trabajar con cantidades enteras).

La celda a granel deja de lado todos estos tipos primitivos y está diseñada para contener cualquier cantidad
arbitrariamente grande que se pueda concebir razonablemente. De hecho, aunque cualquier red ME solo podrá manejar y
mostrar hasta los 9.2 trillones mencionados de cualquier tipo de objeto almacenado en ella, la celda a granel es capaz
internamente de superar ese límite y, como mínimo, de dar a entender que lo ha hecho.

![Cantidad de objetos de la celda a granel de (Long.MAX_VALUE - 1)](assets/diagrams/bulk_cell_max_count_1.png)
![Cantidad de objetos de la celda a granel mostrada al superar Long.MAX_VALUE](assets/diagrams/bulk_cell_max_count_2.png)

## Compresión a granel

<Row>
  <ItemImage id="compression_card" scale="3" />
</Row>

Hasta ahora hemos explicado bien cómo funciona una celda a granel como un pozo prácticamente sin fondo para cualquier
tipo de objeto. Sin embargo, la mayoría de jugadores sabe que algunos tipos de objetos (en concreto, recursos como los
*lingotes de metal*) tienen que tratarse de forma un poco distinta a la hora de almacenarlos. Muy a menudo, estos
recursos tienen varias formas para almacenarlos y fabricar con ellos, como su equivalente más grande en "bloque" para lo
primero, que ahorra espacio, y su forma más pequeña en "pepita" para lo segundo. Aunque normalmente conviene manejarlas
junto con su lingote de alguna manera, una celda a granel, en su forma más básica, no se adaptaría fácilmente a esto.

Aquí es donde entra la mecánica de ***compresión a granel***, gracias a la **tarjeta de compresión**, una
[tarjeta de mejora](ae2:items-blocks-machines/upgrade_cards.md) única y exclusiva de la celda a granel para este fin.

<RecipeFor id="compression_card" />

Con la *compresión* activada mediante esta tarjeta, una celda a granel puede reconocer las distintas formas del recurso
que está almacenando, para aceptarlas también y "comprimirlas" automáticamente en su siguiente forma más grande a medida
que entran. Esta compresión automática se basa en las recetas de fabricación asociadas a esas formas: si una receta
convierte un (1) lingote de metal en nueve (9) pepitas de ese metal y otra receta convierte esas nueve pepitas de nuevo
en el lingote original, una celda a granel configurada para almacenar ese metal podrá aceptar tanto el lingote como las
pepitas, y convertirá al vuelo cada 9 pepitas insertadas en otro lingote.

Además, esta compresión automática se extiende a *todas* las formas superiores, como los bloques de metal e incluso las
versiones aún más "comprimidas" de esos bloques que añaden algunos mods, todas manejadas juntas como una larga "cadena"
de formas, de la más pequeña a la más grande.

![Celda a granel con la compresión activada](assets/diagrams/bulk_cell_compressed_1.png)

![Contenido de una celda a granel con compresión](assets/diagrams/bulk_cell_compressed_2.png)
![Contenido de una celda a granel con compresión (+ AllTheCompressed)](assets/diagrams/bulk_cell_compressed_3.png)

Para que esta mecánica funcione, internamente la celda a granel solo lleva la cuenta de su "cantidad" real como la
cantidad de la "unidad" más pequeña en la que se puede descomponer el recurso, normalmente una pepita de metal, un
fragmento de gema, un polvo u otro equivalente. A lo largo de la cadena mencionada antes, una celda a granel con esta
mecánica activada aceptará sin problema cualquiera de estas formas, tanto superiores como inferiores, convirtiéndolas en
la cantidad de "unidades" que corresponda, e incluso permitirá *extraer* cualquiera de ellas, ya sea de forma automática
(con el <ItemLink id="ae2:import_bus" /> y el <ItemLink id="ae2:export_bus" />, por ejemplo) o desde una
[terminal](ae2:items-blocks-machines/terminals.md) (al extraer con *Mayús* + clic).

Si hay algún mod que añada versiones de bloque "comprimidas" mucho más grandes de un recurso, puede ser conveniente
limitar hasta dónde llega la compresión automática de ese recurso, para poder seguir más fácilmente su cantidad en una
forma concreta; por ejemplo, al vigilar el rendimiento de ese recurso en forma de lingotes. Para esto, una celda a granel
con la compresión activada que esté dentro de un banco de trabajo de celdas permite cambiar su "**límite** de
compresión", que indica la forma más grande que la celda puede acumular y en la que se detiene la compresión
automática. Al hacer clic izquierdo en este botón, el límite baja hacia la unidad más pequeña; al hacer clic derecho,
sube hacia formas cada vez más comprimidas.

![Límite por defecto de la celda a granel](assets/diagrams/bulk_cell_cutoff_1.png)
![Límite más bajo de la celda a granel](assets/diagrams/bulk_cell_cutoff_2.png)

![Contenido de la celda a granel con límite](assets/diagrams/bulk_cell_cutoff_3.png)

Cuando una celda tiene la compresión activada, el comportamiento de "filtro que no coincide" es algo más permisivo: la
celda "recuerda" con qué cadena tiene que trabajar según el objeto que ya almacena, y si su filtro se quita por
accidente, se puede reemplazar por cualquiera de las formas asociadas en lugar de la forma concreta que se usaba antes
como filtro. Además, para corregir errores, si se añade, elimina o reemplaza alguna receta de fabricación de una forma
más pequeña que el objeto configurado en la celda, también se guarda y se sigue el "factor de unidad" actual (es decir,
cuántas "unidades" caben en total en una unidad de la forma configurada), que se actualiza en consecuencia cuando la
cadena de formas cambia de esa manera.

Como último recurso, si en el peor de los casos una celda a granel queda totalmente inutilizada sin importar el filtro
que se le (vuelva a) aplicar y entra en el modo de "recuperación" mencionado antes, se podrán recuperar las pequeñas
cantidades de formas más pequeñas junto con el objeto base para el que se particionó inicialmente la celda.

## Módulo de descompresión

<GameScene zoom="8" background="transparent">
  <ImportStructure src="assets/assemblies/decompression_module.snbt" />
  <IsometricCamera yaw="195" pitch="10" />
</GameScene>

Hasta aquí, todo bien. Sabemos que, con la compresión activada, una celda a granel puede trabajar fácilmente con
cualquiera de sus formas al insertarlas o extraerlas, ya sea un jugador o dispositivos como el
<ItemLink id="ae2:import_bus" /> y el <ItemLink id="ae2:export_bus" />. Ahora bien, ¿qué pasa con la fabricación
automática?

Esto es algo más complicado. En AE2, el sistema de [fabricación automática](ae2:ae2-mechanics/autocrafting.md) se basa
en la suposición de que "lo que ves es lo que hay". Si el sistema de almacenamiento solo indica, por ejemplo, 5 lingotes
de hierro, el sistema de fabricación supondrá que, sin un [patrón](ae2:ae2-mechanics/autocrafting.md#patterns) que le
diga cómo fabricar más lingotes de hierro, solo tendrá esos 5 para un trabajo de fabricación dado, y no podrá llevarlo a
cabo si se necesitan más lingotes. El problema, entonces, es que con la compresión configurada en una celda a granel que
almacena lingotes de hierro, puede que el sistema de almacenamiento nunca indique más de (normalmente) 8 lingotes a la
vez si la celda tiene un límite más alto, y el sistema de fabricación no podrá hacer ningún trabajo que acabe
necesitando más lingotes de hierro para completar un paso anterior.

La solución a este problema es el **módulo de descompresión MEGA**, una subparte de cable bastante sencilla que funciona
casi como una extensión del sistema e instalaciones de fabricación automática de una red normal.

<RecipeFor id="decompression_module" />

Cuando se coloca un módulo de descompresión en cualquier parte de la red, este busca continuamente en la red cualquier
celda a granel conectada con la compresión activada y genera automáticamente un conjunto de "patrones falsos"
especializados para cada una de esas celdas, que cubren todos los objetos de la cadena de formas de esa celda. Estos
patrones se manejan de forma totalmente interna, sin necesidad de ningún <ItemLink id="ae2:pattern_provider" /> ni
<ItemLink id="ae2:molecular_assembler" /> dedicados, lo que permite que el sistema de fabricación siga funcionando con
normalidad al "fabricar" más de un objeto que técnicamente ya está almacenado de todas formas.

![Patrones de descompresión](assets/diagrams/bulk_cell_decompression.png)

Estos patrones responden al límite establecido en cada celda a granel: los patrones generados para las formas más
pequeñas que el límite toman su forma superior anterior y la *descomponen* en varias de esas formas más pequeñas,
mientras que los patrones generados para las formas más grandes toman varias de la forma más pequeña anterior para
componerlas. En cualquier dirección, cada forma a ambos lados del límite se tiene en cuenta automáticamente por si un
trabajo de fabricación más grande las necesita.

El módulo también permite establecer una [prioridad](ae2:ae2-mechanics/autocrafting.md#priority) "global" para todos
estos patrones a la vez, con respecto a cualquier infraestructura de fabricación normal, como proveedores de patrones con
sus propios patrones para una forma dada, haciendo clic derecho en el módulo para abrir el menú de prioridad.

El módulo de descompresión es un dispositivo de "colocar y olvidar", y normalmente solo necesitas un módulo en una red
para activar toda su funcionalidad de fabricación automática. ***SIN EMBARGO, TEN EN CUENTA*** que el módulo solo
funciona dentro de la misma red y solo puede seguir las celdas conectadas a cofres y unidades ME de la misma red
principal que él. ***NO FUNCIONARÁ*** a través de [subredes](ae2:ae2-mechanics/subnetworks.md), por ejemplo, así que
asegúrate de que tu almacenamiento a granel siga centralizado en tu red principal para que el módulo lo reconozca todo.
