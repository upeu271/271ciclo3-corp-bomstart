# Lenguaje de Programación I - Producto de Unidad 1

**Plantilla-ejemplo del producto.** La estructura es exigible; el contenido se adapta al caso de cada estudiante.

## Producto

**Página web interactiva: landing page responsive y formularios, con HTML, CSS y JavaScript nativos**

Del sílabo: *Página web interactiva con estructura cliente-servidor, plantillas reutilizables, formularios, validaciones e interacción con JavaScript.* En este curso la Unidad 1 se desarrolla sin frameworks ni plantillas: solo HTML, CSS y JavaScript nativos.

El producto se evalúa en S5 de dos formas:

1. **Evaluación teórica** en Quizizz (HTML, CSS y JavaScript).
2. **Examen práctico individual** de 2 h 30 min: cada estudiante recibe el mockup de una landing page, distinto para cada uno, y lo convierte en HTML, CSS y JavaScript. Las reglas están en la [guía de S5](../../lp1/sesiones/S05_Evaluacion_Unidad_1.md).

La referencia del docente es la landing de BomStart en [`lp1/u1-bomstart-web`](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u1-bomstart-web).

## 1. Componentes del producto

**Tabla 1. Componentes mínimos de la landing del examen práctico**

| Componente | Rol | Sesión |
|---|---|---|
| Estructura `index.html`, `css/estilos.css`, `js/app.js`, `img/` | Proyecto web ordenado. | S1 |
| HTML semántico (`header`, `nav`, `main`, `section`, `footer`), `alt` y `label` | Estructura con significado y accesible. | S2 |
| CSS mobile first con dos o más media queries `min-width` | Diseño responsive en 375, 768 y 1280 px. | S2 |
| Flexbox y Grid | Distribución de los bloques del mockup. | S2 |
| Tres o más pseudoclases y un pseudoelemento | Estados de botones, enlaces, campos y listas. | S2 |
| Transición, animación `@keyframes` y filtro | Movimiento y efectos con CSS nativo. | S2 |
| Menú hamburguesa y una segunda interacción con JavaScript | Interacción con el DOM y eventos. | S3 |
| Formulario validado en el cliente (cuando el mockup lo tiene) | Formularios y procesamiento básico. | S3-S4 |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    M["Mockup JPG<br/>(un caso por estudiante)"] --> H["HTML semántico"]
    H --> C["CSS nativo mobile first<br/>media queries · Grid · Flexbox"]
    C --> E["Pseudoclases · transiciones<br/>@keyframes · filtros"]
    E --> J["JavaScript<br/>menú · interacción · validación"]
    J --> L["Landing page responsive<br/>(entrega en 2 h 30 min)"]
    Q["Quizizz<br/>HTML · CSS · JS"] --> N["Nota del producto U1"]
    L --> N
```

## 2. Rúbrica de evaluación

### 2.1 Ponderación del producto U1

**Tabla 2. Composición de la nota del producto U1 (20 % de la nota final del curso, según el sílabo)**

| Parte | Peso dentro del producto |
|---|---:|
| Examen práctico: mockup → landing page | 70 % |
| Evaluación teórica en Quizizz (nota vigesimal) | 30 % |

### 2.2 Rúbrica del examen práctico

<!-- Los criterios se copian carácter por carácter del sílabo; toda desviación se justifica en prosa. -->
**Tabla 3. Rúbrica del examen práctico**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Fidelidad al mockup y estructura semántica* | 20 | CE Programación-N1 | Reproduce colores, tipografía, proporciones y orden del mockup; HTML semántico con un solo `h1`, `alt` y `label`. | Diferencias menores con el mockup o detalles de semántica. | Se aleja visiblemente del mockup o abusa de `div`. | No corresponde al mockup. | |
| 2. Responsive mobile first y media queries* | 25 | CE Programación-N1 | Base móvil sin media queries, dos o más `min-width`; correcta en 375, 768 y 1280 px sin desplazamiento horizontal. | Correcta en dos tamaños o un detalle en uno. | Usa `max-width` (desktop first) o se rompe en un tamaño. | No es responsive. | |
| 3. Pseudoclases y pseudoelementos* | 15 | CE Programación-N1 | Tres o más pseudoclases distintas y un pseudoelemento, con sentido en el diseño. | Tres pseudoclases sin pseudoelemento. | Una o dos pseudoclases. | Ninguna. | |
| 4. Transiciones, animaciones y filtros* | 20 | CE Programación-N1 | Transición en estados, animación `@keyframes` y filtro, fluidos y coherentes con el diseño. | Falta uno de los tres. | Faltan dos o se usan sin relación con el diseño. | Sin movimiento ni filtros. | |
| 5. Interacción con JavaScript* | 15 | CE Programación-N1 | Menú hamburguesa y una segunda interacción funcionando sin errores en consola. | Menú funcionando; la segunda interacción con fallas. | Solo una interacción o con errores. | Sin JavaScript funcional. | |
| 6. Organización del código y entrega* | 5 | CE Programación-N1 | Estructura de carpetas pedida, código indentado y comentado, entrega a tiempo con el nombre correcto. | Un detalle de organización. | Dos o más detalles. | Entrega desordenada o fuera de tiempo. | |

\* Agregado manual: el examen práctico evalúa los criterios del sílabo con los requisitos de la landing page.

Nota del examen práctico = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

Nota del producto U1 = 0.70 × examen práctico + 0.30 × Quizizz = ____ / 20.

Los pesos de las tablas 2 y 3 son los definidos por el docente para el producto U1; el sílabo fija el peso del producto (20 %) y el de la evaluación de sesiones (5 %).

**Tabla 4. Lista de verificación rápida (para el docente, al revisar cada entrega)**

| Verificación | Cómo |
|---|---|
| Mobile first | Abrir `estilos.css`: las reglas base van fuera de las media queries y estas usan `min-width`. |
| Tres tamaños | DevTools → modo móvil en 375, 768 y 1280 px; revisar que no haya desplazamiento horizontal. |
| Pseudoclases y filtros | Buscar `:hover`, `:focus`, `:nth-child`, `::before`, `filter` en el CSS y probarlos. |
| Animación | Recargar la página: algo debe animarse con `@keyframes`. |
| JavaScript | Probar el menú en 375 px y la segunda interacción; consola sin errores rojos. |
| Sin frameworks ni IA | No hay enlaces a CDN de frameworks; el código es coherente con el estilo del estudiante en S1-S4. |

## 3. Trazabilidad

**Tabla 5. Criterios del sílabo y cómo se evalúan**

| Criterio del sílabo (Unidad 1) | Cómo se evalúa |
|---|---|
| 1. Explica la arquitectura web, HTTP y la estructura cliente-servidor. | Quizizz (bloque Web y HTTP). |
| 2. Construye interfaces web con HTML, CSS y plantillas reutilizables. | Examen práctico, criterios 1 a 4 (con CSS nativo, sin plantillas), y Quizizz. |
| 3. Aplica JavaScript, DOM, eventos y validación de formularios. | Examen práctico, criterio 5, y Quizizz. |
| 4. Integra formularios, procesamiento básico de datos y presentación responsive. | Examen práctico, criterios 2 y 5, y Quizizz. |
| 5. Sustenta la página web interactiva como producto de unidad. | El examen práctico individual y presencial demuestra la autoría; el docente puede pedir que se explique una parte del código al entregar. |

El producto de esta unidad es la base de la interfaz que, en la Unidad 2, se conecta a una aplicación MVC con Spring Boot: las páginas pasan a plantillas Thymeleaf y los datos vienen de la base de datos diseñada en BD1.
