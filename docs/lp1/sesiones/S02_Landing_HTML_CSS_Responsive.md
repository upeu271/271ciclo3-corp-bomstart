# S2 - Interfaces web con HTML y CSS nativo: landing page responsive

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S2](../interactivo/s02/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

La primera pantalla que ve un cliente decide si sigue o se va. Si en el celular hay que hacer zoom para leer, si los botones no responden al tocarlos o si todo se ve estático y gris, el usuario abandona la página en segundos. Una **landing page** bien construida se lee primero en el celular y después se acomoda a pantallas grandes, se mueve con intención y guía la mirada hacia la acción principal. Hoy la construyes sin frameworks: con HTML y CSS nativos, para entender lo que cualquier herramienta hace por debajo.

### 1.2 Índice

1. Estructura semántica con HTML5.
2. Selectores, pseudoclases y pseudoelementos.
3. Modelo de caja, Flexbox y Grid.
4. Mobile first y media queries.
5. Transiciones, transformaciones, animaciones y filtros.
6. Entidad de clasificación relacionada con la entidad inicial.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Construir** una landing page responsive con HTML semántico y CSS nativo, aplicando mobile first, media queries, pseudoclases, animaciones y filtros, y **representar** la asociación entre la entidad principal y su clasificación.

### 1.4 Producto de sesión

`index.html` de BomStart como landing page: cabecera con menú, *hero* con animación de entrada e imagen con `filter: drop-shadow`, indicadores, pasos numerados con contadores CSS, categorías con filtro `grayscale` que desaparece en `:hover`, formulario de contacto y pie. Todo en `css/app.css`, escrito mobile first con media queries en 600, 900 y 1200 px. Entidad de clasificación `Categoria` en `data/categorias.json`, asociada a `Producto` por `categoriaId`.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Revisar las etiquetas HTML5 y el prototipo de pantallas que tu equipo hizo en Ingeniería de Requerimientos. | Presentaciones *Fundamentos HTML*, *Fundamentos CSS* y *CSS avanzado* (aula virtual); laboratorio interactivo S2, secciones 1 a 3. |
| Clase presencial | El docente convierte en vivo un mockup de la landing de BomStart en HTML y CSS, empezando por el ancho del celular; cada estudiante replica con el mockup de su dominio. | Pasos 3.1 a 3.7 de esta guía; laboratorio interactivo S2, secciones 4 a 7. |
| Evaluación formativa | Revisión de la landing en 375, 820 y 1280 px y de las animaciones. La evidencia se completa fuera del aula. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la landing que solo funcionaba en el monitor del diseñador

Una tienda de abarrotes (caso hipotético) encargó una landing para su campaña de fin de mes. El desarrollador la construyó mirando un monitor de 24 pulgadas: anchos fijos en píxeles, tres columnas siempre y un menú de seis enlaces en una fila. El 80 % de los visitantes llegó desde el celular por un enlace de WhatsApp: el menú se salía de la pantalla, los textos se veían diminutos y el botón "Comprar" quedaba fuera de vista. La campaña casi no tuvo ventas.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. ¿Desde qué dispositivo visitaste las últimas cinco páginas web que abriste?

**Comprensión**

1. Si la mayoría de visitantes llega desde el celular, ¿qué pantalla deberías diseñar y programar primero? ¿Por qué?
2. ¿Qué tendría que cambiar en el CSS para que tres columnas en el monitor se conviertan en una sola en el celular?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos del Desarrollo Web.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Página web interactiva: landing page responsive y formularios, con HTML, CSS y JavaScript nativos.
- Avance del producto en esta sesión: landing page responsive con CSS nativo y entidad de clasificación relacionada.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S1: Estructura y primer recurso web"] --> B["S2: Landing responsive con CSS nativo"] --> C["S3: Vistas dinámicas y validación"] --> D["S4: Formularios procesados"] --> E["S5: Evaluación U1"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A done;
    class B today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. De un mockup a una landing page responsive**

```mermaid
flowchart TB
    M["Mockup (JPG)"] --> S["1. Estructura: HTML semántico<br/>header · nav · main · section · footer"]
    S --> B["2. Base móvil: CSS sin media queries<br/>una columna, tipografía legible"]
    B --> Q["3. Media queries min-width<br/>600 · 900 · 1200 px"]
    Q --> E["4. Estados y movimiento<br/>:hover · :focus · transition · @keyframes · filter"]
    E --> L["Landing responsive"]
```

Lectura del diagrama: se parte del mockup y se escribe primero la estructura, sin estilos. Luego el CSS de la pantalla más pequeña, que es la base. Después se agregan media queries que **suman** columnas y espacio a medida que la pantalla crece. Al final, los estados y el movimiento. Ese es el mismo orden que seguirás en el examen práctico de S5.

### 2.2 Estructura semántica con HTML5

El **HTML semántico** usa cada etiqueta según lo que *significa* el contenido, no según cómo se ve. Un `<nav>` y un `<div>` pueden verse igual, pero solo el primero le dice al navegador, a los lectores de pantalla y a los buscadores que ahí está la navegación.

**Tabla 2. Estructura típica de una landing page**

| Bloque del mockup | Etiqueta | En BomStart |
|---|---|---|
| Barra superior con logo y menú | `<header>` + `<nav>` | Marca y menú. |
| Contenido principal (uno por página) | `<main>` | Todo lo que va entre la cabecera y el pie. |
| Portada con título grande y botón | `<section class="hero">` con `<h1>` | "Tu bodega ordenada, desde el celular". |
| Bloques temáticos | `<section>` con su `<h2>` | Inventario, cómo funciona, categorías, contacto. |
| Tarjeta con sentido propio | `<article>` | Tarjeta de una categoría. |
| Pasos en orden | `<ol>` | Registra, organiza, controla. |
| Pie | `<footer>` | Créditos. |

Toda imagen lleva `alt` (o `alt=""` si es decorativa) y sus `width` y `height`; todo campo de formulario lleva su `<label for>`.

### 2.3 Selectores, pseudoclases y pseudoelementos

**CSS** (Cascading Style Sheets) define cómo se presenta el HTML. Una regla tiene un **selector** (a quién aplica) y **declaraciones** (qué cambia). Una **pseudoclase** elige elementos por su **estado o posición**; un **pseudoelemento** crea una parte que no existe en el HTML.

**Tabla 3. Selectores, pseudoclases y pseudoelementos usados en la landing**

| Tipo | Ejemplo | Qué hace en BomStart |
|---|---|---|
| Clase / id / atributo | `.tarjeta`, `#menu`, `[aria-current="page"]` | Estilos de tarjetas, menú y enlace de la página actual. |
| Descendiente / hijo | `.hero p`, `.menu > li` | Párrafo del hero, elementos del menú. |
| `:hover`, `:active` | `.boton:hover` | El botón sube al pasar el mouse y baja al hacer clic. |
| `:focus`, `:focus-visible` | `input:focus` | Borde y halo al escribir en un campo; contorno visible con teclado. |
| `:nth-child()` | `tbody tr:nth-child(even)` | Filas pares de la tabla con otro fondo. |
| `:not()` | `li:not(.agotado)` | Todo menos lo marcado. |
| `::before`, `::after` | `.pasos li::before`, `.menu a::after` | El número del paso; la línea que crece bajo el enlace. |
| `::placeholder`, `::backdrop` | `input::placeholder`, `dialog::backdrop` | Texto de ayuda gris; fondo oscuro detrás de una ventana modal. |

### 2.4 Modelo de caja, Flexbox y Grid

Todo elemento es una **caja**: contenido, `padding` (relleno interno), `border` y `margin` (espacio externo). Con `box-sizing: border-box`, el `width` incluye el relleno y el borde, por eso la caja mide lo que declaras; se activa para todos los elementos al inicio del CSS.

Para acomodar cajas hay dos herramientas:

- **Flexbox** (`display: flex`) acomoda en **una dimensión**: una fila o una columna. Ideal para la barra de navegación, los botones del hero o una fila de tarjetas que se envuelve (`flex-wrap`).
- **Grid** (`display: grid`) acomoda en **dos dimensiones**: filas y columnas a la vez. Ideal para la rejilla de tarjetas y para dividir el hero en texto e imagen.

```css
.rejilla { display: grid; gap: 1rem; grid-template-columns: 1fr; }   /* una columna */
.rejilla.cuatro { grid-template-columns: repeat(4, 1fr); }            /* cuatro columnas */
```

La unidad `fr` reparte el espacio libre en partes iguales. `gap` separa sin márgenes. `clamp(1.8rem, 6vw, 3rem)` da un tamaño de letra que crece con la pantalla, pero nunca menos de 1.8 rem ni más de 3 rem.

### 2.5 Mobile first y media queries

**Mobile first** significa escribir primero el CSS para la pantalla más pequeña y después **agregar** reglas para pantallas más grandes. Es la estrategia correcta porque el celular es la pantalla más restringida y la más usada; además, el CSS base queda simple (casi todo en una columna) y las media queries solo suman.

Una **media query** aplica reglas cuando se cumple una condición. Con mobile first se usa `min-width` ("desde este ancho en adelante"):

```css
/* base: celular (sin media query) */
.rejilla.cuatro { grid-template-columns: 1fr; }

/* ≥ 600 px: tablet */
@media (min-width: 600px) {
  .rejilla.cuatro { grid-template-columns: repeat(2, 1fr); }
}

/* ≥ 900 px: laptop */
@media (min-width: 900px) {
  .rejilla.cuatro { grid-template-columns: repeat(4, 1fr); }
  .boton-menu { display: none; }   /* el menú ya cabe en línea */
}
```

Sin la etiqueta `<meta name="viewport" content="width=device-width, initial-scale=1">`, el celular simula una pantalla de 980 px y las media queries no funcionan como esperas.

**Tabla 4. Puntos de quiebre de BomStart**

| Ancho | Media query | Cambios |
|---|---|---|
| Menos de 600 px | (base) | Una columna; menú hamburguesa; tabla con desplazamiento horizontal. |
| 600 px o más | `@media (min-width: 600px)` | Tarjetas en dos columnas; filtros en una fila; formulario en dos columnas. |
| 900 px o más | `@media (min-width: 900px)` | Menú en línea; hero en dos columnas; tarjetas en cuatro columnas. |
| 1200 px o más | `@media (min-width: 1200px)` | Más espacio vertical entre secciones. |

### 2.6 Transiciones, transformaciones, animaciones y filtros

El movimiento bien usado guía la atención y confirma las acciones del usuario.

**Tabla 5. Movimiento y efectos con CSS nativo**

| Herramienta | Para qué | Ejemplo en BomStart |
|---|---|---|
| `transition` | Suavizar el cambio entre dos estados (normalmente con `:hover` o `:focus`). | `.boton { transition: transform .25s ease; }` |
| `transform` | Mover, escalar o rotar sin afectar a los demás elementos: `translateY()`, `scale()`, `rotate()`. | `.tarjeta:hover { transform: translateY(-4px); }` |
| `@keyframes` + `animation` | Movimiento con varios pasos, que puede repetirse o empezar solo. | El hero aparece (`aparecer`) y la imagen flota (`flotar`). |
| `filter` | Efectos gráficos: `grayscale()`, `blur()`, `brightness()`, `drop-shadow()`, `saturate()`. | Categorías en gris hasta el `:hover`; sombra de la ilustración. |
| `backdrop-filter` | Filtra lo que está **detrás** del elemento. | Fondo desenfocado detrás del `<dialog>`. |

```css
@keyframes aparecer {
  from { opacity: 0; transform: translateY(14px); }
  to   { opacity: 1; transform: none; }
}
.hero h1 { animation: aparecer .8s ease both; }
.hero p  { animation: aparecer .8s .15s ease both; }   /* empieza 0.15 s después */

.categoria-destacada .icono { filter: grayscale(1) opacity(.7); transition: filter .25s, transform .25s; }
.categoria-destacada:hover .icono { filter: none; transform: scale(1.15) rotate(-6deg); }
```

Respeta a quien prefiere menos movimiento: dentro de `@media (prefers-reduced-motion: reduce)` se desactivan las animaciones.

### 2.7 Entidad de clasificación relacionada con la entidad inicial

Una **entidad de clasificación** agrupa a la entidad principal: un producto pertenece a una categoría y una categoría tiene muchos productos (relación **1 a N**). En los datos, la relación se representa con una referencia: el producto guarda el `id` de su categoría (`categoriaId`), igual que una clave foránea en BD1.

En el proyecto, `data/categorias.json` tiene las categorías y cada producto de `data/productos.json` tiene su `categoriaId`. La landing muestra las categorías como tarjetas y la página de categorías (S4) cuenta cuántos productos tiene cada una.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** convertir el mockup de la landing de BomStart en HTML y CSS nativos, mobile first, con media queries, pseudoclases, animaciones y filtros, e incorporar la entidad de clasificación (Producto de la sesión en 1.4).

**Propósito de la actividad:** practicar, paso a paso, el mismo proceso que aplicarás solo en el examen práctico de S5: del mockup a una landing responsive en un tiempo limitado.

**Orientaciones metodológicas:** el docente proyecta el mockup y lo construye en vivo, siempre con el modo móvil de DevTools abierto (`Ctrl + Shift + M`); cada estudiante replica con el mockup de su dominio. Se prohíben frameworks y plantillas descargadas: todo el CSS se escribe a mano. Un commit por paso.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida y analizar el mockup.
- **3.2** Escribir la estructura semántica.
- **3.3** Escribir la base móvil del CSS.
- **3.4** Agregar las media queries.
- **3.5** Agregar estados con pseudoclases y transiciones.
- **3.6** Agregar animaciones y filtros.
- **3.7** Incorporar la entidad de clasificación.

### 3.1 Verificar el punto de partida y analizar el mockup

El proyecto de S1 se abre con Live Server y `data/productos.json` responde `200`. Sobre el mockup, marca con un rectángulo cada bloque (cabecera, hero, secciones, pie) y anota: qué etiqueta le corresponde, cuántas columnas tiene en escritorio y cuántas tendrá en el celular, los colores (con un cuentagotas) y la tipografía.

**Producto del paso:** mockup anotado con bloques, etiquetas, columnas por pantalla y paleta de colores.

### 3.2 Escribir la estructura semántica

Escribe el HTML completo **sin ningún estilo**. Si la página se entiende sin CSS (títulos en orden, listas, enlaces), la estructura es correcta.

```html
<body data-pagina="index">
  <header class="cabecera">
    <div class="contenedor">
      <a class="marca" href="index.html">🏪 BomStart</a>
      <button class="boton-menu" type="button" aria-controls="menu" aria-expanded="false" aria-label="Abrir menú">☰</button>
      <nav aria-label="Principal">
        <ul class="menu" id="menu">
          <li><a data-ruta="index" href="index.html">Inicio</a></li>
          <li><a data-ruta="productos" href="productos.html">Productos</a></li>
          <li><a data-ruta="categorias" href="categorias.html">Categorías</a></li>
        </ul>
      </nav>
    </div>
  </header>
  <main>
    <section class="hero" aria-labelledby="t-hero">
      <div class="contenedor">
        <div>
          <h1 id="t-hero">Tu bodega ordenada, desde el celular</h1>
          <p>Registra productos, organízalos por categoría y recibe alertas de stock bajo.</p>
          <div class="acciones">
            <a class="boton acento" href="productos.html">Ver productos</a>
            <a class="boton secundario" href="#como-funciona">¿Cómo funciona?</a>
          </div>
        </div>
        <img class="hero-imagen" src="img/hero.svg" alt="Ilustración de una bodega" width="420" height="320">
      </div>
    </section>
    <!-- section: inventario · cómo funciona (ol) · categorías · contacto -->
  </main>
  <footer class="pie">...</footer>
</body>
```

**Error frecuente:** usar `<h3>` porque "se ve más pequeño". El nivel del título depende de la jerarquía del contenido; el tamaño lo decide el CSS.

**Producto del paso:** `index.html` completo y legible sin CSS.

### 3.3 Escribir la base móvil del CSS

En `css/app.css`, empieza por las variables, la base y los bloques en **una sola columna**. Mira el resultado solo en 375 px:

```css
:root { --bom: #0f5f8c; --bom-claro: #e3f0f8; --acento: #f5a524; --texto: #1d2433; --radio: 12px; }
*, *::before, *::after { box-sizing: border-box; }
body { margin: 0; font: 1rem/1.6 system-ui, sans-serif; color: var(--texto); }
img { max-width: 100%; display: block; }
.contenedor { width: min(1120px, 100% - 2rem); margin-inline: auto; }

.cabecera { background: var(--bom); position: sticky; top: 0; }
.cabecera .contenedor { display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; }
.cabecera nav { width: 100%; order: 3; }
.menu { display: none; list-style: none; padding: 0; }     /* en el celular, oculto hasta tocar ☰ */
.menu.abierto { display: block; }

.hero { background: linear-gradient(135deg, var(--bom), #1c87bf); color: #fff; padding: 2.5rem 0; }
.hero .contenedor { display: grid; gap: 1.5rem; }
.hero h1 { font-size: clamp(1.8rem, 6vw, 3rem); }
.rejilla { display: grid; gap: 1rem; grid-template-columns: 1fr; }
```

El botón ☰ abre el menú con unas líneas de JavaScript ([`js/menu.js`](https://github.com/upeu271/271ciclo3-corp-bomstart/blob/main/lp1/u1-bomstart-web/js/menu.js)): alterna la clase `abierto`. Lo estudiarás a fondo en S3.

**Error frecuente:** en el celular todo se ve diminuto. Falta `<meta name="viewport" content="width=device-width, initial-scale=1">`.

**Producto del paso:** la landing se ve completa y ordenada en 375 px.

### 3.4 Agregar las media queries

Ahora agranda la vista de DevTools poco a poco. Donde el diseño "pide" más columnas, agrega una media query con `min-width`:

```css
@media (min-width: 600px) {
  .rejilla.dos, .rejilla.cuatro { grid-template-columns: repeat(2, 1fr); }
}

@media (min-width: 900px) {
  .boton-menu { display: none; }
  .cabecera nav { width: auto; order: 0; }
  .menu, .menu.abierto { display: flex; gap: 1.2rem; }
  .hero .contenedor { grid-template-columns: 1.1fr .9fr; }    /* texto | imagen */
  .rejilla.cuatro { grid-template-columns: repeat(4, 1fr); }
}
```

Verifica en 375, 820 y 1280 px. Ninguna pantalla debe tener desplazamiento horizontal.

**Error frecuente:** aparece una barra de desplazamiento horizontal en el celular. Algún elemento tiene un ancho fijo mayor que la pantalla, o un elemento de Grid no se encoge: agrega `min-width: 0` a los hijos de la rejilla e `img { max-width: 100%; }`.

**Producto del paso:** landing responsive en tres tamaños, sin desplazamiento horizontal.

### 3.5 Agregar estados con pseudoclases y transiciones

```css
.boton { transition: transform .25s ease, background .25s ease, box-shadow .25s ease; }
.boton:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(0, 0, 0, .12); }
.boton:active { transform: translateY(0); }

input:focus { outline: none; border-color: var(--bom); box-shadow: 0 0 0 4px var(--bom-claro); }
:focus-visible { outline: 3px solid var(--acento); outline-offset: 2px; }

/* línea que crece bajo el enlace del menú (pseudoelemento + transición) */
.menu a { position: relative; }
.menu a::after { content: ""; position: absolute; left: 0; bottom: 0; width: 0; height: 2px;
                 background: var(--acento); transition: width .25s ease; }
.menu a:hover::after, .menu a[aria-current="page"]::after { width: 100%; }

/* pasos numerados con contadores CSS y ::before */
.pasos { counter-reset: paso; list-style: none; padding: 0; }
.pasos li { counter-increment: paso; position: relative; padding-left: 3rem; }
.pasos li::before { content: counter(paso); position: absolute; left: 0; width: 2.2rem; height: 2.2rem;
                    border-radius: 50%; display: grid; place-items: center; background: var(--acento); }
```

**Producto del paso:** botones, enlaces y campos responden al mouse, al teclado y al foco.

### 3.6 Agregar animaciones y filtros

```css
@keyframes aparecer { from { opacity: 0; transform: translateY(14px); } to { opacity: 1; transform: none; } }
@keyframes flotar { 50% { transform: translateY(-12px); } }

.hero h1 { animation: aparecer .8s ease both; }
.hero p { animation: aparecer .8s .15s ease both; }
.hero-imagen { filter: drop-shadow(0 12px 24px rgba(0, 0, 0, .25)); animation: flotar 4s ease-in-out infinite; }

.categoria-destacada .icono { filter: grayscale(1) opacity(.7); transition: filter .25s, transform .25s; }
.categoria-destacada:hover .icono { filter: none; transform: scale(1.15) rotate(-6deg); }

@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after { animation: none !important; transition: none !important; }
}
```

Para que los bloques aparezcan al hacer scroll, `menu.js` les agrega la clase `visible` cuando entran en pantalla (con `IntersectionObserver`), y el CSS hace la transición:

```css
.revelar { opacity: 0; transform: translateY(24px); transition: opacity .6s ease, transform .6s ease; }
.revelar.visible { opacity: 1; transform: none; }
```

**Error frecuente:** la animación no se ve. El nombre en `animation` no coincide con el de `@keyframes`, o falta la duración.

**Producto del paso:** hero animado, imagen flotante con sombra y categorías con filtro.

### 3.7 Incorporar la entidad de clasificación

1. Crea `data/categorias.json` con al menos cuatro categorías (`id`, `nombre`, `descripcion`).
2. Agrega `categoriaId` a cada producto de `data/productos.json`.
3. En la landing, escribe por ahora a mano una tarjeta por categoría en la sección *Categorías*; en S3 JavaScript las generará desde el JSON:

    ```html
    <div class="rejilla cuatro">
      <a class="tarjeta categoria-destacada" href="categorias.html">
        <span class="icono" aria-hidden="true">🌾</span>
        <h3>Abarrotes</h3>
        <p>3 productos</p>
      </a>
      <!-- una tarjeta por categoría -->
    </div>
    ```

**Producto del paso:** entidad de clasificación en los datos y visible en la landing.

**Evidencia de aprendizaje:** landing page responsive con HTML semántico y CSS nativo, mobile first, con pseudoclases, animaciones, filtros y la entidad de clasificación (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Practica el proceso del examen práctico con un mockup nuevo y aplica lo aprendido a tu proyecto integrador.

1. Construye la landing page de tu proyecto integrador a partir de su prototipo de REQ, con el mismo proceso de la sección 3.
2. Haz el reto de práctica: elige una landing de un sitio real, toma una captura de su versión de escritorio y reprodúcela en HTML y CSS nativos en **2 h 30 min como máximo**, con cronómetro. Anota en qué paso se te fue más tiempo.
3. Verifica las dos landings en 375, 820 y 1280 px y documenta los cambios de cada media query.
4. Recorre el laboratorio interactivo S2 completo, incluido el reto del editor, y resuelve su mini-quiz.

### 4.2 Propósito

Que construyas con soltura una landing responsive a partir de un diseño, en un tiempo limitado, como lo exige el examen práctico de la Unidad 1.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S02_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
En el reto de 2 h 30 min, ¿en qué paso perdiste más tiempo y qué harías distinto en el examen?
¿Qué ganaste al escribir primero el CSS del celular?
```

**Anexo: Feedback de la sesión** (última hoja del PDF)

1. ¿Cuál es el aprendizaje más importante que te llevas de la clase de hoy?
2. ¿Qué punto de la clase te resultó más confuso o te dejó con dudas?
3. ¿Tienes alguna pregunta que te gustaría que sea respondida la siguiente clase?
4. Sobre tu nivel de comprensión: ¡Entendido! / Más o menos / Necesito ayuda.
5. ¿Cómo puedo ayudarte a comprender mejor el tema?
6. ¿Cómo te autoevaluarías? Muy comprometido/a / Comprometido/a / Poco comprometido/a.
7. Mi satisfacción con la clase fue... (del 1 al 10).

### 4.4 Criterios mínimos de aceptación

- El archivo respeta el nombre solicitado.
- Las landings usan `header`, `nav`, `main`, `section` y `footer`; las imágenes tienen `alt` y los campos su `label`.
- No se usa ningún framework ni plantilla descargada: el CSS es propio.
- El CSS es mobile first: la base no tiene media queries y las media queries usan `min-width`.
- Hay capturas en 375, 820 y 1280 px, sin desplazamiento horizontal.
- Se usan al menos tres pseudoclases, una transición, una animación con `@keyframes` y un filtro.
- La entidad de clasificación existe en datos y en la landing.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Qué significa mobile first y cómo se nota en tu CSS?
2. ¿Qué hace cada una de tus media queries? Muéstralo cambiando el ancho en DevTools.
3. ¿Qué diferencia hay entre una transición y una animación con `@keyframes`? Da un ejemplo de cada una en tu landing.
4. ¿Por qué usaste Grid en un bloque y Flexbox en otro?

### 4.6 Rúbrica de evaluación

**Tabla 6. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Estructura semántica y fidelidad al diseño* | 20 | Etiquetas semánticas correctas, `alt` y `label` completos; la landing reproduce el diseño. | Semántica correcta con diferencias menores con el diseño. | Mezcla `div` donde corresponde semántica, o se aleja del diseño. | Estructura solo con `div` o sin relación con el diseño. | |
| 2. Responsive mobile first* | 30 | Base móvil sin media queries; 2 o más media queries con `min-width`; correcta en 375, 820 y 1280 px sin desplazamiento horizontal. | Responsive con algún detalle en un tamaño. | Media queries con `max-width` o se rompe en un tamaño. | No es responsive. | |
| 3. Pseudoclases, transiciones, animaciones y filtros* | 30 | 3+ pseudoclases, transiciones en estados, una animación `@keyframes` y un filtro, usados con sentido. | Falta uno de los cuatro elementos. | Faltan dos o se usan sin relación con el diseño. | Sin estados ni movimiento. | |
| 4. Entidad de clasificación y comprensión* | 20 | Relación en datos y en la landing; explica mobile first, Grid vs Flexbox y transición vs animación con ejemplos propios. | Relación visible; explicación con imprecisiones menores. | Entidad sin asociación o explicación superficial. | No hay entidad o confunde los conceptos. | |

\* Agregado manual (el criterio no es cita literal del sílabo).

Nota final = suma de (`Peso` / 100 × `Puntos del nivel obtenido`) = ____ / 20.

Para usar la rúbrica con IA, solicita:

```text
Evalúa el PDF usando la rúbrica de la sesión (A=20, B=15, C=10, D=5).
Justifica cada nivel, verifica reloj y usuario visibles y coherencia con los commits.
Calcula la nota: suma de (Peso/100 × Puntos). Indica 2 fortalezas y 2 recomendaciones.
```

## 5. Cierre

Tiempo: 5 min.

**Resumen breve:** del mockup a la landing hay un orden: estructura semántica, base móvil, media queries con `min-width`, estados con pseudoclases y, al final, movimiento y filtros. Todo con CSS nativo.

**Dinámica participativa:** el docente muestra la landing de un estudiante en el modo móvil de DevTools y va agrandando la pantalla; el aula identifica en voz alta qué media query y qué propiedad produce cada cambio.

**Metacognición:** si mañana te entregan un mockup nuevo, ¿por cuál bloque empezarías y cuánto tiempo le darías a cada paso para terminar en 2 h 30 min?

**Proyección:** en S3 la página deja de ser estática: JavaScript genera la tabla de productos desde los datos, reacciona a los filtros, abre el menú en el celular y valida los formularios mientras el usuario escribe.

## Bibliografía

- Meyer, E. A., & Weyl, E. (2023). *CSS: The definitive guide* (5.ª ed.). O'Reilly Media.
- Robbins, J. N. (2025). *Learning web design: A beginner's guide to HTML, CSS, JavaScript, and web images* (6.ª ed.). O'Reilly Media.
- MDN Web Docs. (s. f.). *Diseño adaptable (responsive design)*. Mozilla. https://developer.mozilla.org/es/docs/Learn/CSS/CSS_layout/Responsive_Design
- MDN Web Docs. (s. f.). *Usando animaciones CSS*. Mozilla. https://developer.mozilla.org/es/docs/Web/CSS/CSS_animations/Using_CSS_animations
- MDN Web Docs. (s. f.). *Pseudoclases*. Mozilla. https://developer.mozilla.org/es/docs/Web/CSS/Pseudo-classes
- Fernández Casado, P. E. (2023). *Construcción y diseño de páginas web con HTML, CSS y JavaScript*. Ra-Ma; Ediciones de la U.
