# AE2 Legacy Addons

**AE2 Legacy Addons** trae a **NeoForge 26.1.2** los complementos de [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) que se quedaron en Minecraft 1.21.1 o antes, reconstruidos como un solo mod. Solo necesita AE2: lo que depende de otro mod se activa cuando ese mod está instalado.

*[English](README.md)* · [Cambios](CHANGELOG.md)

---

## Qué trae de vuelta

| Sección | Viene de | Necesita |
|---|---|---|
| [MEGA Cells](#mega-cells) | MEGA Cells | — |
| [Discos duros](#discos-duros) | AE2 Things, AE2 MEGA Things | — |
| [Máquinas de AE2 Things](#máquinas-de-ae2-things) | AE2 Things | — |
| [MEGA Advanced Extended](#mega-advanced-extended) | Nuevo aquí | ExtendedAE o AdvancedAE |
| [Applied Mekanistics](#applied-mekanistics) | Applied Mekanistics | Modern Mekanism |
| [Applied Botanics](#applied-botanics) | Applied Botanics | Botania Revived |
| [Applied Soul](#applied-soul) | Applied Soul | Industrial Foregoing Souls y Soulplied Energistics |

No son ports calcados: los originales se mejoran donde tenía sentido, y cada sección tiene su página en la guía de AE2 dentro del juego.

### MEGA Cells

Un fork de MEGA Cells con mantenimiento, integrado en el mod.

- **Almacenamiento de 1M a 256M**: celdas de objetos y de fluidos, y sus versiones portátiles
- **CPUs de fabricación más grandes**: unidades de fabricación, de coprocesamiento, monitores y almacenamiento de 1M a 256M
- **Proveedor de patrones MEGA e interfaz MEGA**, con el doble de ranuras que los de AE2, como bloque o como parte de cable
- **Ensamblador molecular MEGA** (nuevo aquí): cuatro trabajos de fabricación a la vez
- **Celda de objetos a granel**: una cantidad ilimitada de un solo objeto, con compresión entre sus lingotes, bloques y pepitas
- **Celda de energía superdensa**, **base de celdas ME**, **banco de trabajo de celdas portátil** y el paquete de recursos incluido con los colores clásicos de las celdas

### Discos duros

Celdas de almacenamiento **sin límite de tipos**: discos de objetos y de fluidos de 1k a 256M, y de químicos con Mekanism. Su contenido se guarda en los datos del mundo y no en el objeto, así que un disco perdido se puede recuperar por su ID con `/ae2legacyaddons harddrive recover <id>`.

### Máquinas de AE2 Things

- **Prensador avanzado**: un prensador más rápido, con hasta 5 tarjetas de aceleración y candados para sus prensas. El **MEGA** hace 4 trabajos a la vez
- **Cámara de crecimiento de cristales**: hace crecer cuarzo certus a partir de brotadores sin colocarlos en el mundo. Nuevo aquí: renueva sus brotadores, carga sus cristales, los manda a la red ME y se controla con redstone. La **MEGA** tiene el doble de filas
- **Prensa de inscripción universal**: sustituye a cualquier prensa que imprima un circuito, sea del mod que sea, también en el prensador de AE2

### MEGA Advanced Extended

- Con **ExtendedAE**: proveedor de patrones MEGA extendido (72 patrones), interfaz MEGA extendida (72 ranuras), interfaz MEGA sobredimensionada y ensamblador molecular MEGA extendido (32 trabajos), además del **prensador extendido**, que vuelve de ExtendedAE 1.21.1, y sus versiones MEGA
- Con **AdvancedAE**: proveedor de patrones MEGA avanzado (18 patrones) y proveedor de patrones MEGA extendido avanzado (72)

La **mejora MEGA** convierte una máquina ya colocada en su versión MEGA y conserva su contenido, sus ajustes y sus tarjetas. También funciona con las máquinas de AE2, sin ningún otro mod.

### Applied Mekanistics

Los **químicos** de Mekanism en la red ME: buses, interfaces, proveedores de patrones y terminales, celdas de almacenamiento de 1k a 256M, celdas portátiles, un túnel punto a punto, una celda para químicos radiactivos y buses de almacenamiento en los paneles QIO.

### Applied Botanics

El **maná** de Botania en la red ME: celdas de almacenamiento de 1k a 256M, celdas portátiles, un túnel punto a punto y la **pila de maná de fluix**, cuyo maná es el de la red. Nuevo aquí: los proveedores de patrones fabrican con las Mana Pools, el Runic Altar y la Terrestrial Agglomeration Plate y reciben los resultados, y JEI incluye el maná en el patrón.

### Applied Soul

Las **almas** de Industrial Foregoing Souls en la red ME: celdas de almacenamiento de 1k a 256M, el **recolector de almas** y dos formas de acelerar máquinas con almas: el **difusor de almas**, enlazado a máquinas a distancia, y la **tarjeta de almas**, para buses, interfaces y proveedores de patrones. Nuevo aquí: las máquinas inactivas se saltan y no gastan nada.

## Instalación

1. Instala [NeoForge](https://neoforged.net/) 26.1.2.71 o posterior para Minecraft 26.1.2
2. Pon Applied Energistics 2 **26.1.15-beta** o posterior, con lo que necesite, en tu carpeta `mods/`
3. Pon `ae2legacyaddons-<versión>+mc26.1.2.jar` al lado

El mod va tanto en el servidor como en los clientes.

## Compatibilidad

Todos son opcionales. Las versiones son aquellas con las que se desarrolla y se prueba el mod; en Mekanism y Botania, se rechazan las anteriores a la que va entre paréntesis.

| Mod | Versión | Qué aporta |
|---|---|---|
| [Modern Mekanism](https://www.curseforge.com/minecraft/mc-mods/modern-mekanism) | 10.8.7 (10.8.0) | Applied Mekanistics |
| [Botania Revived](https://www.curseforge.com/minecraft/mc-mods/botania-revived) | 3.0.9 (3.0.7) | Applied Botanics |
| [Industrial Foregoing Souls](https://modrinth.com/mod/industrial-foregoing-souls) y [Soulplied Energistics](https://www.curseforge.com/minecraft/mc-mods/soulplied-energistics) | 1.10.7 y 1.0.3 | Applied Soul |
| [ExtendedAE](https://www.curseforge.com/minecraft/mc-mods/ex-pattern-provider) | 26.1-1.1.3 | MEGA Extended |
| [AdvancedAE](https://modrinth.com/mod/advancedae) | 26.1.7 | MEGA Advanced |
| Applied Experienced | 2.0.0 | Celdas de experiencia MEGA |
| Applied Flux | 26.1-1.1.1 | Su tarjeta en las máquinas MEGA |
| AE2 Wireless Terminals (AE2WTLib) | 26.1.4-beta | La tarjeta de energía superior de MEGA en sus terminales |
| JEI | 29.54.0.123 | Químicos, maná, almas y las recetas nuevas |

- **Mekanism**: solo funciona Modern Mekanism. Con un port que use la API de químicos más nueva de Mekanism, como Mekanism: Version Locked, el juego arranca pero la parte de químicos queda desactivada
- **ExtendedAE junto a Modern Mekanism** necesita ExtendedAE 26.1-1.1.3 o posterior: las versiones anteriores cierran el cliente con un error
- **Incompatible con otros ports de Applied Mekanistics (`appmek`) o Applied Botanics (`appbot`)**: este mod ya los incluye, y el juego no arranca con ambos
- **Los mundos** hechos con los complementos originales, o con MEGA Cells por separado, no se convierten: aquí todo tiene IDs nuevos
- Ars Énergistique y AppliedE todavía no tienen versión para Minecraft 26.1.2, así que las celdas MEGA para ellos no están disponibles

### Problemas conocidos

- **Corporea no funciona con la red ME**. La Corporea de Botania Revived 3.0.9 no encuentra objetos ni en un cofre normal, así que las peticiones vuelven vacías con o sin este mod

## Idiomas

Inglés y español (España y México), incluida la guía del juego. Se conservan las traducciones propias de MEGA Cells, hechas por sus colaboradores; en esos idiomas, lo nuevo sale en inglés.

## Compilar

`./gradlew build` deja el jar en `build/libs`. Necesita Java 25. `./gradlew runData` regenera las recetas, los modelos, las tablas de botín y las etiquetas de `src/generated`.

## Créditos

Este mod existe gracias a los autores de los originales:

- **MEGA Cells**, de 90 y sus colaboradores
- **AE2 Things**, de ProjectET, y su port a Forge, de Technici4n; **AE2 MEGA Things**, de Lapis256
- **Applied Mekanistics** y **Applied Botanics**, de ramidzkh y sus colaboradores
- **Applied Soul**, de Y_Xiao233, con arte de MHanHanBing
- **ExtendedAE**, de GlodBlock con arte de Sea_Kerman, y **AdvancedAE**, de Pedroksl, sobre los que se construyen las máquinas MEGA Extended y MEGA Advanced
- **Soulplied Energistics** e **Industrial Foregoing Souls**, de Buuz135
- **Modern Mekanism** y **Botania Revived**, de VelronDevs; **Botania**, de Vazkii
- Las ideas de **ME Soul Card**, de yrley, y **AE2 Universal Press**, de Aidenboss434_OFFICIAL, reconstruidas aquí desde cero
- El equipo de **Applied Energistics 2**

No está afiliado a ninguno de ellos: informa de los problemas de este mod [aquí](https://github.com/ArrivedBog593/AE2LegacyAddons/issues), no a ellos.

## Licencia

El código está bajo la [LGPL-3.0-only](LICENSE). Muchas texturas vienen de Applied Energistics 2 y sus complementos, la mayoría bajo [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/deed.es), que no permite el uso comercial. [Licencias de terceros](THIRD_PARTY_LICENSES.md) (en inglés) detalla qué viene de cada proyecto y con qué licencia.
