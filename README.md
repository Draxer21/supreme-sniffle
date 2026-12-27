# Drax Pack (Minecraft 26.2 + NeoForge)

Los 10 mods de Draxer, en un solo `.jar` (el pack) o cada uno por separado. Dentro del juego siguen apareciendo como 10 mods separados (cada uno con su id, versión y config), así que **los mundos que ya usaban los mods sueltos siguen funcionando**.

| Mod | Id | Versión | Qué hace |
|---|---|---|---|
| Ascension Table | `ascension` | 1.5.0 | Mesa que sube encantamientos hasta XV (con materiales o XP), libros, estanterías, bordes de mineral |
| Ascension Enchantments | `ascension_enchants` | 1.3.0 | Encantamientos nuevos, parry y sus versiones Giga |
| Giga Enchantments | `giga_enchants` | 1.1.0 | Versiones Giga (×2) de los encantamientos vanilla |
| Drax Sort | `drax_sort` | 1.5.0 | Ordenar, depositar (Z), rellenar (R), buscador con filtros (@mod #tag $encant.), plantillas |
| Drax Grave | `drax_grave` | 1.1.0 | Tumba con ítems y experiencia, brújula-llave |
| Drax Builder | `drax_builder` | 1.2.0 | Varitas de construcción, relleno e intercambio, Ctrl+Z, luz (F7) |
| Drax Magnet | `drax_magnet` | 1.0.0 | Anillos imán (M) |
| Drax Backpacks | `drax_backpacks` | 1.0.0 | Mochilas con recolección automática |
| Drax Waypoints | `drax_waypoints` | 1.1.0 | Brújula y puntos de ruta (B, N, H), Perla de ruta y Portales de ruta para teletransportarse |
| Drax Morph | `drax_morph` | 1.0.1 | Transformarse en los mobs que matas (G, V) |

La guía de cada mod está en [`docs/`](docs). Los cambios del pack están en [`CHANGELOG.md`](CHANGELOG.md).

## Instalar
Todo está en la rama `builds`. Elige **una** de las dos formas (si mezclas, el juego dice "duplicate mod"):
- **Pack:** pon solo `drax-pack-…+mc26.2.jar`.
- **Sueltos:** pon solo los que quieras de la carpeta `mods/` (por ejemplo `drax_sort-1.5.0+mc26.2.jar`). Giga Enchantments necesita también Ascension Enchantments.

## Compilar
- **En GitHub:** cada push compila solo (pestaña *Actions* → último run → artefacto `drax-pack`).
- **En tu PC:** con JDK 25, `gradlew.bat build`. El pack queda en `build/libs/` y los sueltos en `build/libs/mods/`.
