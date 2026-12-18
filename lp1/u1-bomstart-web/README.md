# BomStart Web · Unidad 1 (ejemplo del docente)

Sitio del sistema de ventas **BomStart** que el docente construye en vivo de S1 a S4, solo con **HTML, CSS y JavaScript nativos**: sin frameworks ni librerías. Es la referencia del producto de la Unidad 1 y del examen práctico de S5: la portada (`index.html`) es una **landing page** mobile first con animaciones, filtros, pseudoclases y media queries.

## Cómo ejecutarlo

Necesita un servidor HTTP, porque los datos se piden con `fetch` (con doble clic, `file://`, el navegador lo bloquea).

- **Visual Studio Code:** instala la extensión *Live Server*, abre esta carpeta y elige **Go Live** sobre `index.html`.
- **Node.js:** `npx serve .` y abre la dirección que muestra.
- **Python:** `python -m http.server 5500` y abre `http://localhost:5500`.

## Qué hay en cada archivo

| Archivo | Qué hace | Sesión |
|---|---|---|
| `data/productos.json`, `data/categorias.json` | Primer recurso web: la entidad `Producto` de POO, ahora en JSON, y su categoría. | S1, S2 |
| `index.html` | Landing page: hero animado, indicadores, pasos, categorías con filtro y formulario de contacto. | S2-S3 |
| `css/app.css` | Todo el diseño en CSS nativo, mobile first: variables, Flexbox, Grid, pseudoclases, filtros, transiciones, `@keyframes` y media queries (600, 900 y 1200 px). | S2 |
| `img/hero.svg` | Ilustración vectorial del hero (SVG). | S2 |
| `js/menu.js` | Menú hamburguesa en el celular, enlace activo y aparición de bloques al hacer scroll. | S3 |
| `productos.html`, `js/productos.js` | Tabla generada desde los datos, filtros con eventos, registro y edición en un `<dialog>` nativo. | S3, S4 |
| `categorias.html`, `js/categorias.js` | Entidad de clasificación y relación 1 a N con productos. | S2, S4 |
| `js/validaciones.js` | Validación HTML5 + reglas propias, en vivo y al enviar, con mensajes en español. | S3 |
| `js/api.js` | Simula un backend: `listar`, `crear`, `actualizar`, `eliminar`. Mismo contrato que el DAO de la Unidad 2. | S4 |
| `js/ui.js` | Avisos flotantes, formato de soles y estado de carga de los botones. | S4 |
| `login.html`, `js/login.js` | Interfaz de inicio de sesión (la autenticación real llega en la Unidad 3). | S2, S3 |

La cabecera y el pie se repiten en cada página porque la Unidad 1 es HTML puro. En la Unidad 2, Thymeleaf los convertirá en fragmentos que se escriben una sola vez.

## Datos

Los cambios se guardan en el `localStorage` del navegador. **Reiniciar datos** (en Productos) vuelve a los archivos de `data/`.
