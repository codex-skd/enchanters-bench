# Changelog — Enchanter's Bench

## [0.0.0-beta.2] - 2026-12-15

### Added

- **Libro guía**: nuevo objeto `guide_book` con su propia pantalla de varias páginas que explica el uso de la mesa avanzada y el resto de objetos y bloques del mod. Se fabrica sin forma con 1 libro, 1 libro y pluma y 5 lapislázuli (un lapislázuli por casilla).
- **Botón de información** («i») en la mesa avanzada, bajo el libro de encantar: al pasar el ratón por encima muestra el cuadro de información.

### Fixed

- **Cuadro de información de la mesa**: ya no queda siempre abierto tapando la interfaz; las líneas largas (sobre todo en castellano) se parten al ancho disponible.
- **Etiqueta «Inventario»** de la mesa avanzada eliminada: quedaba desubicada y ilegible a escalas de GUI pequeñas.

## [0.0.0-beta.1] - 2026-11-26

### Added

- **Port a Forge 1.21.1 (Forge 52.1.21)**: primera versión de esta línea, partiendo de NeoForge 1.21.1 (`beta.7`). Registro, config, red e inventarios migrados a las APIs de Forge; mismas funciones que la versión NeoForge.
- Idiomas: `en_us` y los 12 de la pauta; sin extras (`tr_tr` retirado en esta línea).

---

Historial anterior (línea NeoForge 1.21.1, `beta.1`–`beta.7`):

## [0.0.0-beta.7] - 2026-11-25

### Changed

- **Limpieza de documentación y estructura**: CHANGELOG reordenado cronológicamente, el workflow registra el project id de CurseForge y los file ids publicados, el README actualiza el estado a beta publicada y se crea la wiki pública.
- **Sin cambios en el mod**: solo documentación y tooling. Esta versión se publica en CurseForge como beta normal.

## [0.0.0-beta.6] - 2026-11-18

### Changed

- **Traducciones**: completada la pauta de 12 idiomas (es_es, es_mx, pt_br, fr_fr, de_de, it_it, ru_ru, pl_pl, ja_jp, ko_kr, zh_cn, zh_tw). Nuevos: es_mx, de_de, it_it, pl_pl, ja_jp, ko_kr. Completadas las claves que faltaban en es_es (25), ru_ru (2), fr_fr, pt_br, zh_cn y zh_tw (1 cada una); tr_tr completado (31 claves).
- Primera versión publicada tras beta.3: incluye también los cambios de beta.4 y beta.5 (solo documentación/tooling).

## [0.0.0-beta.5] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.4] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## 0.0.0-beta.3 (publicado, CurseForge file id 9313638)

- Fix crash al abrir la mesa: se envía el BlockPos como extra data del menú y el constructor con buffer es null-safe.
- Fix traducciones: libros decorativos usan clave por variante; añadida clave `enchanters_bench.info.infinity`.
- Verificado in-game (apertura de mesa sin crash).

## 0.0.0-beta.2 (publicado en CurseForge)

- NeoForge bumped 21.1.249 → 21.1.259. New branch `minecraft/1.21.1/neoforge-21.1.259/production`.
- Primer port de Enchanting Plus 5.0 (1.12.2) a NeoForge 1.21.1: mesa de encantamiento avanzada (bloque, block entity, menú, pantalla con sliders), cálculo de coste con config (baseCost, costFactor, treasureFactor, curseFactor, floatingBookPower, blacklists), mejora de mesa, libros decorativos con 7 variantes y libro flotante animado, eventos de API, red (encantar y slider), pestaña creativa, recetas, loot tables y 8 idiomas.
- `build` y `runServer` verificados (el servidor arranca limpio). **No probado in-game**: GUI, render del libro y flujo de encantar quedan pendientes de prueba en cliente.
- Cambios respecto al original: la variante decorativa "eplus" pasa a `bench`; los libros se registran en el atlas de bloques (`assets/minecraft/atlases/blocks.json`); sin dependencia de Bookshelf; JEI y CraftTweaker fuera de esta beta. Las texturas vanilla de la mesa no se redistribuyen.

## 0.0.0-beta.1 (publicado en CurseForge, supersedida por beta.2)

- mismo contenido; renumerada a beta.2 tras el bump de NeoForge.
