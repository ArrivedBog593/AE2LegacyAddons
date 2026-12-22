---
navigation:
  title: Máquinas de AE2 Things
  icon: advanced_inscriber
  parent: index.md
  position: 025
categories:
  - ae2 things
item_ids:
  - advanced_inscriber
  - mega_advanced_inscriber
  - crystal_growth_chamber
  - mega_crystal_growth_chamber
  - universal_press
---

# Máquinas de AE2 Things

<Row>
  <BlockImage id="advanced_inscriber" scale="4" />
  <BlockImage id="mega_advanced_inscriber" scale="4" />
  <BlockImage id="crystal_growth_chamber" scale="4" />
  <BlockImage id="mega_crystal_growth_chamber" scale="4" />
</Row>

El complemento original *AE2 Things* tenía dos máquinas además de sus celdas de almacenamiento (los
[discos duros](hard_drives.md)): el **prensador avanzado** y la **cámara de crecimiento de cristales**. Su última
versión solo conservó las celdas; aquí vuelven las dos máquinas, junto con una versión MEGA de cada una. Esta página
también incluye la **prensa de inscripción universal**, nueva en este complemento.

## Prensador avanzado

<BlockImage id="advanced_inscriber" scale="4" />

El <ItemLink id="advanced_inscriber" /> hace lo mismo que el <ItemLink id="ae2:inscriber" />, pero pensado para la
automatización:

* **Más rápido**: no espera a que baje la prensa. Acepta hasta 5 <ItemLink id="ae2:speed_card" /> y gasta 20 AE por
  tick por cada paso que avanza:

  | Tarjetas de aceleración | Prensador avanzado | Prensador |
  |------------------------:|-------------------:|----------:|
  | 0                       | 51 ticks           | 116 ticks |
  | 1                       | 13 ticks           | 83 ticks  |
  | 2                       | 8 ticks            | 56 ticks  |
  | 3                       | 6 ticks            | 36 ticks  |
  | 4                       | 4 ticks            | 20 ticks  |
  | 5                       | 2 ticks            | -         |

* **Candados para las prensas.** Los botones junto a las ranuras de la prensa superior e inferior bloquean cada prensa.
  Bloqueada (lo predeterminado), las tuberías y los buses no pueden sacarla. Desbloqueada, pueden sacarla por su propio
  lado con lados separados, o si no cuando el trabajo ya no tiene entrada, para cambiar de prensa entre recetas.
* Los mismos ajustes que el prensador: lados separados, exportación automática y capacidad de entrada. Como él, solo
  acepta los objetos que forman una receta con lo que ya tiene, y una <ItemLink id="ae2:crank" /> puede darle energía.

<RecipeFor id="advanced_inscriber" />

### Prensador MEGA avanzado

<BlockImage id="mega_advanced_inscriber" scale="4" />

El <ItemLink id="mega_advanced_inscriber" /> son cuatro prensadores avanzados en un bloque: hace **4** trabajos de
inscripción a la vez, cada uno con sus propias prensas, entrada y salida, así que puede hacer cuatro cosas distintas al
mismo tiempo. Su pantalla muestra un trabajo a la vez, con botones para pasar de uno a otro. Los candados y los ajustes
valen para todos los trabajos.

Lo que la automatización pone en cola se mantiene igualado entre los trabajos de inscripción con el mismo objeto y los
trabajos sin entrada cuyas prensas lo aceptan, así que un
[proveedor de patrones](ae2:items-blocks-machines/pattern_provider.md) que mete un stack entero en la máquina mantiene
ocupados todos los trabajos. Lo que pones a mano desde la pantalla se queda en su trabajo.

<RecipeFor id="mega_advanced_inscriber" />

Los [prensadores extendido y MEGA extendido](mega_advanced_extended.md) son la misma familia a la velocidad del
prensador, con más trabajos, y el prensador MEGA avanzado extendido hace 16 trabajos a la velocidad de este.

## Cámara de crecimiento de cristales

<BlockImage id="crystal_growth_chamber" scale="4" />

La <ItemLink id="crystal_growth_chamber" /> hace crecer <ItemLink id="ae2:certus_quartz_crystal" /> a partir de
brotadores de cuarzo certus sin tener que colocarlos en el mundo. Tiene **3 filas**. Cada fila tiene una ranura para un
<ItemLink id="ae2:flawless_budding_quartz" /> o un <ItemLink id="ae2:flawed_budding_quartz" />, otra para
<ItemLink id="ae2:chipped_budding_quartz" />, otra para <ItemLink id="ae2:damaged_budding_quartz" />, otra para la base
(un <ItemLink id="ae2:quartz_block" />) y una salida, con la barra de progreso del prensador al lado. Las
ranuras vacías muestran en transparente lo que va en ellas.

* Cada 5 segundos, o cada 1.25 segundos con las 3 <ItemLink id="ae2:speed_card" /> que acepta, cada fila hace crecer
  más cristales cuantos más brotadores tiene, cada vez menos por brotador: 1 brotador da 1 cristal, 2 dan 2, 4 dan 3,
  8 dan 4, 16 dan 5, 32 dan 6, 64 dan 7, y 128 o más dan 8. Gasta 10 AE por tick por cristal, multiplicado por la
  velocidad.
* Como en el mundo, cada cristal tiene 1 probabilidad entre 12 de desgastar un nivel el brotador más gastado de su
  fila: de defectuoso a astillado, de astillado a dañado. **El impecable nunca se desgasta**, así que una fila con uno
  produce para siempre. Una fila se detiene mientras su salida está llena (64 cristales), o mientras no hay sitio
  para aquello en lo que se desgastaría su brotador.
* **Brotadores dañados** (el botón de la izquierda): por defecto **se rompen en un bloque de cuarzo certus** en la
  ranura de la base. También se pueden **conservar**: no crece nada de ellos, así que nunca se rompen y esperan a
  renovarse. O se pueden **gastar**, como en AE2 Things.
* **Renovación**: pon <ItemLink id="ae2:charged_certus_quartz_crystal" /> en la ranura del catalizador, a la derecha.
  Cada 20 segundos (más rápido con tarjetas de aceleración), cada fila renueva un nivel su brotador más gastado, por un
  cristal cargado: la base en un brotador dañado, el dañado en astillado, el astillado en defectuoso, como AE2 renueva
  los brotadores de certus en el agua. Nunca en uno impecable. Funciona a la vez que el crecimiento, incluso en una
  fila a la que solo le quedan brotadores dañados o bases, y crea brotadores a partir de bloques de cuarzo certus. La
  renovación es más lenta que el desgaste: mantiene para siempre una fila de hasta 7 brotadores, mientras que una fila
  más llena produce más y se va gastando poco a poco.
* **Salida cargada** (el botón del cristal): los cristales salen cargados, como de un <ItemLink id="ae2:charger" />, por
  1600 AE más cada uno. El certus cargado llena primero la ranura del catalizador, así que la cámara alimenta su propia
  renovación.
* **Auto-exportar** (el botón de AE2): los cristales van directamente a la red ME a la que está conectada la cámara.
* **Reponer catalizador** (el botón del bus de exportación): la cámara mantiene llena de certus cargado la ranura del
  catalizador tomándolo de la red ME. Así, una cámara que carga su salida y la exporta mantiene renovándose a todas las
  demás.
* Las tuberías y los buses pueden meter brotadores, bloques de cuarzo certus y cristales cargados por cualquier lado
  (cada uno va a su ranura) y sacar los cristales; las bases se quedan. Los brotadores que meten se mantienen igualados
  entre las filas con el mismo brotador y las filas sin nada que hacer crecer, así que llenar la primera fila mantiene
  ocupadas todas las filas. Lo que pones a mano desde la pantalla se queda en su fila.
* **Redstone**: con una <ItemLink id="ae2:redstone_card" />, un botón elige si la cámara funciona con o sin señal de
  redstone. Así, un <ItemLink id="ae2:level_emitter" /> a su lado que emita cuando la red tiene suficientes cristales
  puede detenerla, si está puesta para funcionar sin señal. El emisor no conecta la cámara a la red: deja otro lado para
  un cable.

La cámara no está pensada para usarse con patrones: un patrón gastaría sus brotadores con cada cristal. Ponlos una vez,
deja que los cristales vayan a la red, y los demás patrones los tomarán de ahí.

La ranura de la base, la renovación, la salida cargada, los botones de la red y el control por redstone son nuevos en
este complemento.

<RecipeFor id="crystal_growth_chamber" />

### Cámara de crecimiento de cristales MEGA

<BlockImage id="mega_crystal_growth_chamber" scale="4" />

La <ItemLink id="mega_crystal_growth_chamber" /> tiene **6 filas**, el doble de cristales por bloque.

<RecipeFor id="mega_crystal_growth_chamber" />

## Prensa de inscripción universal

<ItemImage id="universal_press" scale="4" />

La <ItemLink id="universal_press" /> funciona como cualquier prensa de inscripción que imprime un circuito. Ponla en la
ranura superior o inferior del <ItemLink id="ae2:inscriber" /> o de cualquier prensador de esta página, e imprime los
circuitos de silicio, lógico, de cálculo y de ingeniería, el [circuito de acumulación](mega_cells.md) y los de otros
complementos (ExtendedAE, AdvancedAE, Applied Flux...), sin sus prensas. Funciona en todas las recetas de inscripción,
sea cual sea el complemento que las añada, así que también sustituye a las prensas de complementos que lleguen
después.

* No copia otras prensas: en un prensador con un <ItemLink id="minecraft:iron_block" />, hace otra prensa de
  inscripción universal.
* Los visores de recetas muestran las recetas en las que funciona junto a las originales.

<RecipeFor id="universal_press" />

## Mejorar máquinas colocadas

La [mejora MEGA](mega_advanced_extended.md) también convierte un prensador avanzado o una cámara de crecimiento de
cristales ya colocados en su versión MEGA, conservando su contenido y sus tarjetas.

## Créditos

*AE2 Things* es de ProjectET, adaptado a Forge por Technici4n; las máquinas de esta página están reconstruidas a partir
de las suyas. Sus versiones MEGA son nuevas en este complemento. La idea de la prensa de inscripción universal viene
del complemento *AE2 Universal Press* de Aidenboss434_OFFICIAL; aquí está reconstruida para funcionar con cualquier
prensa.
