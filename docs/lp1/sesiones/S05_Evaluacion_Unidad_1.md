# S5 - Evaluación de la Unidad I

[🧩 Practicar con el laboratorio interactivo de S5](../interactivo/s05/index.html){ .md-button .md-button--primary target=_blank }

## 1. Propósito de la evaluación

Esta sesión no enseña contenido nuevo: cierra la Unidad I de **Lenguaje de Programación I**. Tiene dos partes:

1. **Evaluación teórica en Quizizz:** preguntas de HTML, CSS y JavaScript de las sesiones S1 a S4.
2. **Examen práctico individual (2 h 30 min):** cada estudiante recibe el mockup de una landing page, distinto para cada uno, y lo convierte en HTML, CSS y JavaScript nativos.

El sílabo (sesión 5) pide "resolver la evaluación teórico-práctica de los temas de la Unidad I" y "presentar y sustentar la página web interactiva". El Quizizz cubre la parte teórica y el examen práctico demuestra, de forma individual y en el aula, la construcción de la página.

## 2. Producto evaluado

Del sílabo, el producto de la Unidad I es:

> Página web interactiva con estructura cliente-servidor, plantillas reutilizables, formularios, validaciones e interacción con JavaScript.

En este curso la Unidad I se trabaja **solo con HTML, CSS y JavaScript nativos**, sin frameworks ni plantillas: el producto se demuestra con la landing page construida en el examen práctico. El producto completo vive en [`lp1-producto.md`](../../proyecto-integrador/u1/lp1-producto.md).

### Lo que acumulaste sesión por sesión

**Tabla 1. De la sesión a lo que se evalúa**

| Sesión | Qué practicaste | Dónde se evalúa |
|---|---|---|
| S1 | Cliente-servidor, HTTP, URL, estructura del proyecto web. | Quizizz; organización de carpetas en el examen práctico. |
| S2 | HTML semántico, selectores y pseudoclases, Flexbox y Grid, mobile first, media queries, transiciones, animaciones y filtros. | Quizizz; núcleo del examen práctico. |
| S3 | DOM, eventos, generación de vistas y validación de formularios. | Quizizz; interacción con JavaScript en el examen práctico. |
| S4 | `FormData`, conversión de tipos, estados de la interfaz, cálculos. | Quizizz; formulario de la landing en el examen práctico. |

## 3. Evaluación teórica en Quizizz

**Tabla 2. Temario del Quizizz**

| Bloque | Qué se pregunta |
|---|---|
| Web y HTTP (S1) | Cliente y servidor, métodos HTTP, códigos de estado, partes de una URL, por qué se necesita un servidor para `fetch`. |
| HTML (S2) | Etiquetas semánticas, jerarquía de títulos, `alt`, `label`, tipos de `input`, atributos de validación (`required`, `min`, `pattern`), `<meta name="viewport">`. |
| CSS (S2) | Selectores y especificidad, pseudoclases y pseudoelementos, modelo de caja y `box-sizing`, Flexbox, Grid y `fr`, unidades (`px`, `rem`, `%`, `vw`), mobile first y media queries con `min-width`, `transition`, `transform`, `@keyframes`, `filter`. |
| JavaScript (S3-S4) | `const` y `let`, tipos, `querySelector`, `textContent` vs `innerHTML`, `classList`, eventos (`click`, `input`, `change`, `submit`), propagación y delegación, `preventDefault`, `FormData`, `map`, `filter`, `reduce`. |

Formato sugerido: 30 preguntas de opción múltiple, de 20 a 40 segundos cada una, en modo individual y sin IA. Para repasar, usa el simulacro de la sección 4 del laboratorio interactivo de S5.

## 4. Examen práctico: del mockup a la landing page

### 4.1 Reglas

**Tabla 3. Condiciones del examen práctico**

| Aspecto | Condición |
|---|---|
| Modalidad | Individual, presencial, en el laboratorio. |
| Duración | 2 h 30 min, sin prórroga. |
| Insumo | Un mockup en JPG de la versión de escritorio de una landing page. Cada estudiante recibe un caso distinto; las imágenes del caso, si las hay, vienen en una carpeta aparte. |
| Tecnologías | Solo HTML, CSS y JavaScript nativos, escritos a mano. No se permiten frameworks (Bootstrap, Tailwind...), librerías, plantillas descargadas, generadores de código ni herramientas de IA. |
| Consulta | Se permite la documentación oficial (MDN) y tus propios proyectos de S1 a S4. |
| Versión móvil | No viene en el mockup: la decides tú, aplicando mobile first. |
| Entrega | Carpeta `ApellidoNombre_Caso##` comprimida en `.zip`, subida al aula virtual antes del cierre, y commit en tu repositorio. |

### 4.2 Requisitos técnicos mínimos

La landing debe cumplir todo lo siguiente:

1. Estructura de carpetas: `index.html`, `css/estilos.css`, `js/app.js` e `img/`.
2. HTML semántico: `header`, `nav`, `main`, `section`, `footer`; un solo `h1`; `alt` en las imágenes; `label` en los campos.
3. `<meta name="viewport" content="width=device-width, initial-scale=1">`.
4. CSS **mobile first**: la base es la versión móvil y hay **al menos dos media queries** con `min-width`.
5. Se ve correctamente en 375, 768 y 1280 px, sin desplazamiento horizontal.
6. **Al menos tres pseudoclases** distintas (por ejemplo `:hover`, `:focus`, `:nth-child()`) y un pseudoelemento.
7. **Al menos una transición** en un cambio de estado y **una animación** con `@keyframes`.
8. **Al menos un filtro** CSS (`filter` o `backdrop-filter`).
9. **Interacción con JavaScript:** menú hamburguesa en el celular y al menos otra interacción (validación del formulario, pestañas, carrusel, acordeón, contador o ventana modal).
10. Fidelidad al mockup: colores, tipografía, proporciones, orden y alineación de los bloques.

### 4.3 Estrategia sugerida de tiempo

**Tabla 4. Distribución sugerida de las 2 h 30 min**

| Tiempo | Paso | Producto |
|---:|---|---|
| 10 min | Analizar el mockup: bloques, etiquetas, columnas, colores. | Mockup anotado (en papel). |
| 25 min | Estructura HTML semántica completa, sin estilos. | `index.html` legible sin CSS. |
| 40 min | Base móvil del CSS: variables, tipografía, una columna. | Versión de 375 px terminada. |
| 25 min | Media queries con `min-width` hasta igualar el mockup. | Versión de 1280 px fiel al mockup. |
| 20 min | Pseudoclases, transiciones, animación y filtro. | Estados y movimiento. |
| 20 min | JavaScript: menú hamburguesa y la segunda interacción. | `js/app.js` funcionando. |
| 10 min | Revisión en 375, 768 y 1280 px; compresión y entrega. | `.zip` subido y commit. |

Practica esta secuencia con el temporizador y la lista de verificación del laboratorio interactivo de S5 (sección 3).

### 4.4 Ejemplo resuelto: FreshBox

Así se ve un mockup convertido en landing page. El caso FreshBox (un restaurante) parte de la imagen de escritorio de la izquierda; la versión móvil no venía en el mockup y se diseñó con mobile first.

[🌐 Ver la demo](https://angeldx.github.io/restaurante/){ .md-button .md-button--primary target=_blank } [📦 Ver el código](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u1-ejemplo-freshbox){ .md-button target=_blank }

**Figura 1. Mockup de partida, resultado en escritorio y resultado en el celular**

<div class="grid" markdown>

![Mockup del caso FreshBox](../img/freshbox-mockup.png){ loading=lazy }

![Landing FreshBox en escritorio, 1280 px](../img/freshbox-escritorio.jpg){ loading=lazy }

![Landing FreshBox en el celular, 375 px](../img/freshbox-movil.jpg){ loading=lazy }

</div>

Recórrelo con la lista de requisitos de 4.2 en la mano:

**Tabla 5. Requisitos del examen en el ejemplo FreshBox**

| Requisito | Cómo lo resuelve FreshBox |
|---|---|
| Mobile first | La base del CSS es la versión de celular; `@media (min-width: 721px)` y `@media (min-width: 993px)` agregan las columnas de tablet y escritorio. |
| Pseudoclases y pseudoelementos | `:hover` y `:focus` en botones y tarjetas, `:nth-child()` en las barras de música; `::after` para el subrayado animado del menú. |
| Transición y animación | Transiciones en botones y tarjetas; `@keyframes` para la hamburguesa y el tomate que flotan en el hero y para la aparición de los bloques al hacer scroll (`IntersectionObserver`). |
| Filtro | `backdrop-filter: blur()` en las capas sobre los videos, las ventanas modales y el fondo del visor de imágenes. |
| JavaScript | Menú hamburguesa, filtro por categorías, buscador, carrito, recetas en modal y visor de imágenes con `<dialog>`. |
| Fidelidad al mockup | Mismos colores, tipografías, orden de bloques y proporciones que la imagen de partida (los textos se tradujeron al español). |

!!! note "El ejemplo hace más de lo que pide el examen"
    FreshBox incluye videos, música, carrito y visor de imágenes: no se espera eso en 2 h 30 min. Úsalo para ver **cómo** se organiza el código, no como meta de tamaño. Fíjate también en que la estructura de carpetas del examen es `css/estilos.css`, `js/app.js` e `img/`.

## 5. Rúbrica de evaluación

La rúbrica del examen práctico y la ponderación con el Quizizz viven en [`lp1-producto.md`](../../proyecto-integrador/u1/lp1-producto.md); no se duplican aquí.
