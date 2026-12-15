# Changelog — Enchanter's Bench

## [0.0.0-beta.2] - 2026-12-15

### Added

- **Libro guía**: nuevo objeto `guide_book` con su propia pantalla de varias páginas que explica el uso de la mesa avanzada y el resto de objetos y bloques del mod. Se fabrica sin forma con 1 libro, 1 libro y pluma y 5 lapislázuli (un lapislázuli por casilla).
- **Botón de información** («i») en la mesa avanzada, bajo el libro de encantar: al pasar el ratón por encima muestra el cuadro de información.

### Fixed

- **Cuadro de información de la mesa**: ya no queda siempre abierto tapando la interfaz; las líneas largas (sobre todo en castellano) se parten al ancho disponible.
- **Etiqueta «Inventario»** de la mesa avanzada eliminada: quedaba desubicada y ilegible a escalas de GUI pequeñas.

## [0.0.0-beta.1] - 2026-11-27

- Primera publicación para Fabric 1.20.1 (Fabric Loader 0.16.14, Fabric API 0.92.6, Java 17): port de la línea Forge 1.20.1 con la capa Fabric de la línea Fabric 1.21.1 (mesa de encantamiento avanzada, libros decorativos y mejora de mesa). Config en fichero JSON (`config/enchanters_bench.json`), red con Fabric API, eventos con `Event` de Fabric y contenedor vanilla en lugar de `ItemStackHandler`.
- Al romper la mesa avanzada se sueltan los objetos guardados (como en la línea Fabric 1.21.1).
- Idiomas: `en_us` y los 12 de la pauta, sin extras.
- Probado en juego (mesa, libros, config y recetas).
