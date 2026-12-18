# FreshBox: ejemplo resuelto del examen de la Unidad 1

Landing page de un restaurante construida a partir de un mockup, con **HTML, CSS y JavaScript nativos**: sin frameworks ni librerías. Es el modelo de referencia del examen práctico de S5 (del mockup a la landing page).

- Mockup de partida: [`assets/design/diseño_pagina.png`](assets/design/diseño_pagina.png) (y la versión ampliada `diseño.webp`).
- Demo publicada por el docente: <https://angeldx.github.io/restaurante/>.

## Cómo verlo

Abre la carpeta en VS Code y usa **Live Server** sobre `index.html` (o abre el archivo con doble clic). Para revisar el responsive: F12 → modo dispositivo → 375, 768 y 1280 px.

## Qué requisito del examen cumple y dónde

| Requisito (S5, 4.2) | Dónde verlo en el código |
|---|---|
| HTML semántico | `header`, `nav`, `section`, `article`, `footer`, `form` con `label` en `index.html`. |
| Mobile first | `css/styles.css`: los estilos base son los del celular (una columna, menú hamburguesa); al final, `@media (min-width: 721px)` para tablet y `@media (min-width: 993px)` para escritorio. |
| Pseudoclases y pseudoelementos | `:hover`, `:focus`, `:focus-visible`, `:nth-child()` y `::after` (subrayado animado del menú) en `styles.css`. |
| Transiciones y animaciones | Transiciones en botones y tarjetas; `@keyframes` `floatSlow` (hamburguesa y tomate flotantes del hero), `soundWave` (barras de música), `visorEntrar` y las animaciones de aparición al hacer scroll. |
| Filtros | `backdrop-filter: blur()` en las capas sobre los videos, las tarjetas de recetas, las ventanas modales y el fondo del visor. |
| Interacción con JavaScript | Menú hamburguesa, filtro por categorías, buscador, carrito con total, recetas en ventana modal, formulario de reserva, música de fondo y visor de imágenes y videos (`js/scripts.js`). |

## Técnicas nativas que reemplazan librerías

| Antes (versión original) | Ahora (nativo) | Archivo |
|---|---|---|
| AOS (animaciones al hacer scroll) | `IntersectionObserver` agrega `.visible` y una animación `@keyframes` hace la entrada. Atributos `data-animar`, `data-retraso` y `data-duracion`. Respeta `prefers-reduced-motion`. | `scripts.js` (0.1) y `styles.css` (Animaciones al hacer scroll) |
| GLightbox (galería) | `<dialog>` nativo con `showModal()`: galerías por `data-galeria`, anterior/siguiente, flechas del teclado, Esc, deslizar con el dedo y videos. | `index.html` (visor), `scripts.js` (0.2), `styles.css` (Visor) |
| CSS desktop first (`max-width`) | CSS mobile first (`min-width`), con el mismo resultado visual en 375, 820 y 1280 px. | `styles.css` (Diseño responsive: mobile first) |

## Diferencias con lo que se pide en el examen

El ejemplo va más allá de lo que se puede hacer en 2 h 30 min (videos, audio, carrito, visor). Para el examen, recuerda además:

- La estructura pedida es `index.html`, `css/estilos.css`, `js/app.js` e `img/`; aquí los nombres son `css/styles.css`, `js/scripts.js` y `assets/img/`.
- La única dependencia externa del ejemplo son las fuentes de Google Fonts.
- Los precios están en dólares porque así venían en el mockup.

## Créditos de los recursos

Las fotos, los videos y la música están en `assets/`. El nombre del archivo de música indica que es libre de derechos; antes de reutilizar cualquier recurso en otro proyecto, revisa su licencia.
