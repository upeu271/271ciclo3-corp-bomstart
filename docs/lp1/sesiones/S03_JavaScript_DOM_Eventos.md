# S3 - Interactividad web con JavaScript, DOM, eventos y validación de formularios

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S3](../interactivo/s03/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

La tabla de productos de S2 está escrita a mano: si llega un producto nuevo, alguien tiene que editar el HTML. Además, la página no reacciona a nada: buscar un producto obliga a leer toda la lista, y un formulario acepta un precio negativo sin protestar. Una interfaz útil se arma a partir de los datos, responde a lo que el usuario hace y le avisa de un error en el momento en que lo comete, no después.

### 1.2 Índice

1. JavaScript en el navegador y el DOM.
2. Manipulación del DOM: seleccionar, modificar y generar vistas desde los datos.
3. Eventos y delegación de eventos.
4. Validación de formularios del lado del cliente y retroalimentación visual.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** eventos y validaciones sobre el formulario de la entidad inicial, incluida la selección de un objeto relacionado existente.

### 1.4 Producto de sesión

`productos.html` con la tabla generada desde `data/productos.json` mediante `js/productos.js`; filtros por texto, categoría y stock bajo que responden a eventos `input` y `change`; delegación de eventos en el `<tbody>`; menú hamburguesa con `js/menu.js`; formulario en un `<dialog>` nativo con el `<select>` de categorías llenado desde `data/categorias.json`; y validación en vivo con `js/validaciones.js` (HTML5 + reglas propias, mensajes en español).

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Repasar variables, funciones, arreglos y objetos (en POO lo hiciste en Java: la lógica es la misma). | Presentación *JavaScript* (aula virtual); laboratorio interactivo S3, secciones 1 y 2. |
| Clase presencial | El docente convierte en vivo la tabla estática de BomStart en una tabla generada; usa la consola como laboratorio. Cada equipo replica con su entidad. | Pasos 3.1 a 3.6 de esta guía; laboratorio interactivo S3, secciones 3 a 5. |
| Evaluación formativa | Revisión de la tabla dinámica, los filtros y la validación con datos válidos e inválidos. La evidencia se completa fuera del aula. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el formulario que lo aceptaba todo

Una distribuidora (caso hipotético) usaba un formulario web para registrar pedidos. No validaba nada en la pantalla: los errores aparecían recién al final del día, cuando el sistema contable rechazaba el lote. En una semana se registraron productos con precio `-5`, cantidades "diez" escritas en letras y pedidos sin categoría. Los vendedores tenían que volver a llamar a cada cliente para corregir los datos.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En POO, ¿dónde validabas que un precio no fuera negativo? ¿Qué pasaba si el dato era inválido?

**Comprensión**

1. ¿En qué momento conviene avisarle al vendedor que el precio es inválido: al terminar el día, al presionar Guardar o al salir del campo? ¿Por qué?
2. Si el formulario valida en la pantalla, ¿ya no hace falta validar en el servidor? Justifica.

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos del Desarrollo Web.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Página web interactiva: landing page responsive y formularios, con HTML, CSS y JavaScript nativos.
- Avance del producto en esta sesión: vistas generadas desde los datos, eventos y validación del formulario, incluida la selección del objeto relacionado.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S1: Estructura y primer recurso web"] --> B["S2: Landing responsive con CSS nativo"] --> C["S3: Vistas dinámicas y validación"] --> D["S4: Formularios procesados"] --> E["S5: Evaluación U1"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B done;
    class C today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Del dato a la pantalla y de vuelta**

```mermaid
flowchart TB
    D[("data/productos.json<br/>data/categorias.json")] -->|fetch| A["js/api.js<br/>Api.listar()"]
    A --> P["js/productos.js<br/>filtrados() + filaHTML()"]
    P -->|innerHTML| T["tbody#tabla-productos"]
    U["Usuario"] -->|"input / change / click"| E["Listeners de eventos"]
    E --> P
    F["Formulario (dialog)"] --> V["js/validaciones.js"]
    V -->|"es-valido / es-invalido"| F
```

Lectura del diagrama: los datos llegan con una petición y `productos.js` los convierte en filas; cada acción del usuario dispara un evento que vuelve a pintar la tabla. El formulario se valida mientras se escribe y marca cada campo como válido o inválido.

### 2.2 JavaScript en el navegador y el DOM

**JavaScript** es el lenguaje que ejecuta el navegador. Comparte con Java la sintaxis de llaves y la lógica (condiciones, bucles, funciones), pero es de tipado dinámico: una variable no declara su tipo. Usa `const` para lo que no se reasigna y `let` para lo que sí; evita `var`.

Al leer el HTML, el navegador construye el **DOM** (Document Object Model): un árbol de objetos donde cada etiqueta es un nodo. JavaScript no modifica el archivo `.html`: modifica ese árbol y el navegador vuelve a pintar la pantalla.

**Tabla 2. Java (POO) y JavaScript, lado a lado**

| Concepto | Java | JavaScript |
|---|---|---|
| Variable | `int stock = 18;` | `let stock = 18;` |
| Constante | `final double IGV = 0.18;` | `const IGV = 0.18;` |
| Lista | `List<Producto> lista = new ArrayList<>();` | `const lista = [];` |
| Objeto | `new Producto("ABR-001", 24.90)` | `{ codigo: 'ABR-001', precio: 24.90 }` |
| Recorrer y transformar | `lista.stream().map(...).toList()` | `lista.map(...)` |
| Filtrar | `lista.stream().filter(...)` | `lista.filter(...)` |

### 2.3 Manipulación del DOM: seleccionar, modificar y generar vistas desde los datos

Manipular el DOM es **seleccionar** un nodo y **cambiarlo**.

**Tabla 3. Operaciones básicas del DOM**

| Operación | Código |
|---|---|
| Seleccionar uno | `document.getElementById('tabla-productos')`, `document.querySelector('.card')` |
| Seleccionar varios | `document.querySelectorAll('[data-ruta]')` |
| Cambiar texto (seguro) | `elemento.textContent = 'Productos (8)'` |
| Cambiar HTML | `elemento.innerHTML = '<tr>...</tr>'` |
| Clases | `elemento.classList.add('es-invalido')`, `.toggle('abierto', condicion)` |
| Atributos de datos | `fila.dataset.id` lee `data-id` |

Para **generar una vista desde los datos**, se recorre el arreglo con `map`, cada objeto se convierte en un trozo de HTML con una **plantilla de texto** (`` `...${valor}...` ``) y se unen con `join('')`. Si un texto viene del usuario, se **escapa** antes de insertarlo con `innerHTML`, para que no se interprete como HTML (inyección de código).

En el proyecto, `filaHTML(p)` devuelve la fila de un producto y `pintar()` la usa para toda la lista filtrada; el resumen al pie de la tabla se recalcula en cada pintado.

### 2.4 Eventos y delegación de eventos

Un **evento** es algo que ocurre en la página: un clic, una tecla, un cambio en un campo, el envío de un formulario. Con `addEventListener` se registra una función que se ejecuta cuando ocurre.

**Tabla 4. Eventos que usarás en el curso**

| Evento | Ocurre cuando | Uso en BomStart |
|---|---|---|
| `click` | Se hace clic. | Botones Editar y Eliminar. |
| `input` | Cambia el valor, con cada tecla. | Filtro de búsqueda; validación en vivo. |
| `change` | Se confirma un cambio (select, checkbox, al salir del campo). | Filtro por categoría y stock bajo. |
| `blur` | El campo pierde el foco. | Validar al salir del campo. |
| `submit` | Se envía un formulario. | Guardar producto (S4). |

Un clic recorre el árbol en tres fases: baja desde `document` hasta el elemento (**captura**), lo alcanza (**objetivo**) y sube de regreso (**burbuja**). Gracias a la burbuja existe la **delegación de eventos**: en lugar de un listener por botón, se pone **uno solo** en el contenedor y se averigua qué botón se presionó con `evento.target.closest(...)`. Funciona incluso con filas creadas después.

En el proyecto, la tabla tiene un único listener en el `<tbody>`; las filas se regeneran en cada filtro y los botones siguen funcionando.

### 2.5 Validación de formularios del lado del cliente y retroalimentación visual

HTML5 trae **validación nativa**: `required`, `type="number"`, `min`, `max`, `step`, `maxlength`, `pattern`. Cada campo expone su estado en `campo.validity` (`valueMissing`, `rangeUnderflow`...). Las reglas del negocio que HTML5 no conoce (el formato `AAA-000` de un código) se agregan con JavaScript.

La **retroalimentación visual** dice qué está mal, dónde y cómo corregirlo, en el momento oportuno: al salir del campo (`blur`) y, una vez marcado, en cada tecla (`input`). El JavaScript agrega las clases `es-valido` y `es-invalido` y escribe el mensaje en un `<span class="ayuda-error">`; el CSS pinta el borde verde o rojo. El formulario lleva `novalidate` para usar nuestros mensajes en español en lugar de las burbujas del navegador.

La validación del cliente **ayuda al usuario**; no protege los datos, porque cualquiera puede desactivar JavaScript o enviar la petición directamente. En la Unidad 2 el servidor validará otra vez.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** generar la tabla de la entidad principal desde los datos, agregar filtros con eventos y validar el formulario de registro, incluida la selección de la categoría (Producto de la sesión en 1.4).

**Propósito de la actividad:** que tu interfaz deje de ser estática y que los datos inválidos se detecten antes de salir del navegador.

**Orientaciones metodológicas:** el docente prueba cada fragmento primero en la consola del navegador y luego lo mueve al archivo; cada equipo replica con su entidad. Prueba siempre con datos válidos e inválidos.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Leer los datos con una capa de acceso.
- **3.3** Generar la tabla desde los datos.
- **3.4** Filtrar con eventos.
- **3.5** Delegar los eventos de la tabla.
- **3.6** Validar el formulario y llenar el objeto relacionado.

### 3.1 Verificar el punto de partida

La landing de S2 se ve bien en 375 y 1280 px, y `data/productos.json` y `data/categorias.json` responden `200`. Abre la consola (`F12` → Console) y prueba:

```js
document.querySelectorAll('[data-ruta]').length
```

**Producto del paso:** landing de S2 funcionando y consola lista para experimentar.

### 3.2 Leer los datos con una capa de acceso

En lugar de hacer `fetch` en cada página, crea `js/api.js` con un objeto `Api` que centraliza el acceso a los datos. Sus métodos devuelven promesas, como un servidor real:

```js
const Api = (() => {
  async function tabla(recurso) {
    const respuesta = await fetch(`data/${recurso}.json`);
    if (!respuesta.ok) throw new Error(`No se pudo leer ${recurso} (HTTP ${respuesta.status})`);
    return respuesta.json();
  }
  return {
    listar: (recurso) => tabla(recurso),
  };
})();
```

La versión del ejemplo agrega `buscarPorId`, `crear`, `actualizar` y `eliminar` con persistencia en `localStorage` ([`js/api.js`](https://github.com/upeu271/271ciclo3-corp-bomstart/blob/main/lp1/u1-bomstart-web/js/api.js)); la usarás completa en S4. Esos son los mismos nombres que tendrá el DAO en la Unidad 2.

**Producto del paso:** `js/api.js` incluido en `productos.html`; en la consola, `await Api.listar('productos')` devuelve el arreglo.

### 3.3 Generar la tabla desde los datos

Crea `js/productos.js`. Lee los datos y pinta:

```js
(async function () {
  const cuerpoTabla = document.getElementById('tabla-productos');
  const [productos, categorias] = await Promise.all([Api.listar('productos'), Api.listar('categorias')]);

  const nombreCategoria = (id) => categorias.find((c) => c.id === id)?.nombre ?? 'Sin categoría';

  function filaHTML(p) {
    const stockBajo = p.stock < 5;
    return `<tr data-id="${p.id}">
      <td><code>${UI.escapar(p.codigo)}</code></td>
      <td>${UI.escapar(p.nombre)}</td>
      <td>${UI.escapar(nombreCategoria(p.categoriaId))}</td>
      <td class="num">${UI.soles(p.precio)}</td>
      <td class="num ${stockBajo ? 'stock-bajo' : ''}">${p.stock}</td>
      <td>
        <button class="boton secundario chico" data-accion="editar">Editar</button>
        <button class="boton peligro chico" data-accion="eliminar">Eliminar</button>
      </td>
    </tr>`;
  }

  cuerpoTabla.innerHTML = productos.map(filaHTML).join('');
})();
```

`UI.escapar` y `UI.soles` están en [`js/ui.js`](https://github.com/upeu271/271ciclo3-corp-bomstart/blob/main/lp1/u1-bomstart-web/js/ui.js). Borra las filas escritas a mano en S2.

**Error frecuente:** `Api is not defined`. El orden de los `<script>` importa: `api.js` y `ui.js` deben ir antes de `productos.js`.

**Producto del paso:** la tabla se genera desde el JSON, con el nombre de la categoría y el stock bajo resaltado.

### 3.4 Filtrar con eventos

Agrega sobre la tabla un buscador, un `<select>` de categoría y un interruptor de stock bajo. Cada cambio vuelve a pintar:

```js
function filtrados() {
  const texto = filtroTexto.value.trim().toLowerCase();
  const categoria = filtroCategoria.value;
  return productos.filter((p) =>
    (!texto || p.nombre.toLowerCase().includes(texto) || p.codigo.toLowerCase().includes(texto)) &&
    (!categoria || p.categoriaId === Number(categoria)) &&
    (!filtroStockBajo.checked || p.stock < 5));
}

function pintar() {
  const lista = filtrados();
  cuerpoTabla.innerHTML = lista.length
    ? lista.map(filaHTML).join('')
    : '<tr><td colspan="6">No hay productos que coincidan.</td></tr>';
  resumen.textContent = `${lista.length} de ${productos.length} productos`;
}

filtroTexto.addEventListener('input', pintar);
filtroCategoria.addEventListener('change', pintar);
filtroStockBajo.addEventListener('change', pintar);
```

**Error frecuente:** el filtro por categoría no encuentra nada. `select.value` es texto (`"2"`) y `categoriaId` es número (`2`); compáralos con `Number(categoria)`.

**Producto del paso:** búsqueda, filtro por categoría y stock bajo funcionando, con mensaje cuando no hay resultados.

### 3.5 Delegar los eventos de la tabla

Un solo listener en el `<tbody>` atiende todos los botones, incluso los de filas que se crean después:

```js
cuerpoTabla.addEventListener('click', (evento) => {
  const boton = evento.target.closest('button[data-accion]');
  if (!boton) return;                       // el clic no fue en un botón
  const id = Number(boton.closest('tr').dataset.id);
  const producto = productos.find((p) => p.id === id);
  if (boton.dataset.accion === 'editar') abrirFormulario(producto);
  if (boton.dataset.accion === 'eliminar') console.log('Eliminar', producto);   // S4
});
```

Filtra la tabla y comprueba que los botones de las filas nuevas siguen respondiendo.

**Producto del paso:** los botones de cada fila identifican su producto con un único listener.

### 3.6 Validar el formulario y llenar el objeto relacionado

1. Agrega a `productos.html` un formulario dentro de un `<dialog>` nativo, con `novalidate`, y un `<span class="ayuda-error"></span>` debajo de cada campo, todo dentro de un `<div class="campo">`. El campo de categoría es un `<select name="categoriaId" required>`. El diálogo se abre con `dialogo.showModal()` y se cierra con `dialogo.close()`; su fondo se estiliza con el pseudoelemento `dialog::backdrop`.
2. Llena el `<select>` desde los datos, para que solo se pueda elegir una categoría **existente**:

    ```js
    const opciones = categorias.map((c) => `<option value="${c.id}">${UI.escapar(c.nombre)}</option>`).join('');
    formulario.categoriaId.innerHTML = `<option value="">Elige...</option>${opciones}`;
    ```

3. Crea `js/validaciones.js`: primero la validación nativa con mensajes en español, luego las reglas propias:

    ```js
    const reglasProducto = {
      codigo: (v) => (/^[A-Z]{3}-\d{3}$/.test(v) ? '' : 'Usa el formato AAA-000, por ejemplo BEB-003.'),
      nombre: (v) => (v.trim().length >= 3 ? '' : 'Escribe al menos 3 caracteres.'),
      precio: (v) => (Number(v) > 0 ? '' : 'El precio debe ser mayor que 0.'),
      categoriaId: (v) => (v ? '' : 'Elige una categoría.'),
    };

    function validarCampo(campo, reglas) {
      let mensaje = '';
      if (campo.validity.valueMissing) mensaje = 'Este campo es obligatorio.';
      else if (campo.validity.rangeUnderflow) mensaje = `El mínimo es ${campo.min}.`;
      else if (reglas[campo.name]) mensaje = reglas[campo.name](campo.value);
      campo.classList.toggle('es-invalido', mensaje !== '');
      campo.classList.toggle('es-valido', mensaje === '');
      campo.closest('.campo').querySelector('.ayuda-error').textContent = mensaje;
      return mensaje === '';
    }
    ```

4. Valida al salir de cada campo (`blur`) y, una vez marcado, en cada tecla (`input`). Al enviar, valida todos y lleva el foco al primero inválido. El código completo está en [`js/validaciones.js`](https://github.com/upeu271/271ciclo3-corp-bomstart/blob/main/lp1/u1-bomstart-web/js/validaciones.js).

Prueba la Tabla 5 y anota el resultado de cada caso.

**Tabla 5. Casos de prueba del formulario**

| Caso | Código | Precio | Categoría | Resultado esperado |
|---|---|---|---|---|
| Válido | `BEB-003` | `5.50` | Bebidas | Todos los campos en verde. |
| Código mal formado | `beb3` | `5.50` | Bebidas | "Usa el formato AAA-000". |
| Precio negativo | `BEB-003` | `-2` | Bebidas | "El mínimo es 0.10." |
| Sin categoría | `BEB-003` | `5.50` | (Elige...) | "Este campo es obligatorio." |
| Vacío | (vacío) | (vacío) | (Elige...) | Tres campos marcados; foco en el primero. |

**Error frecuente:** aparecen burbujas del navegador en inglés en lugar de tus mensajes. Falta `novalidate` en el `<form>`.

**Producto del paso:** formulario con validación en vivo y selección de una categoría existente.

**Evidencia de aprendizaje:** tabla generada desde los datos, filtros con eventos y formulario validado, incluida la selección del objeto relacionado (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Lleva la interactividad a la entidad principal de tu proyecto integrador y practica la manipulación del DOM.

1. Genera desde los datos la tabla (o tarjetas) de tu entidad principal, con al menos dos filtros por eventos.
2. Implementa el formulario de tu entidad con validación en vivo: al menos tres reglas propias del dominio y el `<select>` del objeto relacionado llenado desde los datos.
3. Ejecuta una tabla de casos de prueba como la Tabla 5, con al menos seis casos (válidos e inválidos), y registra el resultado.
4. Practica manipulación del DOM con los dos retos de la presentación *JavaScript* (agenda por meses y selector de colores del concesionario).
5. Recorre el laboratorio interactivo S3 completo, incluido el reto del editor, y resuelve su mini-quiz.

### 4.2 Propósito

Que la interfaz de tu sistema se construya desde los datos y que ningún dato inválido salga del formulario sin que el usuario lo sepa.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S03_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué validaciones de tu formulario dependen de HTML5 y cuáles de reglas propias del negocio?
¿Por qué, aun así, el servidor tendrá que validar de nuevo en la Unidad 2?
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
- La vista de la entidad principal se genera desde los datos (no hay filas escritas a mano).
- Al menos dos filtros responden a eventos y hay mensaje cuando no hay resultados.
- El formulario valida en vivo con mensajes en español, con al menos tres reglas propias, y el objeto relacionado se elige de una lista generada desde los datos.
- La tabla de casos de prueba tiene al menos seis casos con su resultado.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Explica línea por línea cómo se genera tu tabla a partir de los datos.
2. ¿Qué es la delegación de eventos y por qué tus botones siguen funcionando después de filtrar?
3. Escribe un dato inválido en tu formulario: ¿lo detecta HTML5 o una regla tuya? Muéstralo.
4. ¿Por qué escapas el texto antes de insertarlo con `innerHTML`?

### 4.6 Rúbrica de evaluación

**Tabla 6. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Vista generada desde los datos* | 25 | Tabla o tarjetas generadas con `map` y plantillas de texto (`` `${}` ``), texto escapado, resumen calculado. | Generada desde los datos con detalles menores. | Generada en parte; quedan filas fijas. | Vista estática. | |
| 2. Eventos y delegación* | 25 | Dos o más filtros con eventos adecuados y delegación en la tabla. | Filtros funcionando sin delegación. | Un solo filtro o eventos mal elegidos. | Sin eventos. | |
| 3. Validación del formulario y objeto relacionado* | 30 | Validación en vivo con mensajes claros, 3+ reglas propias y selección del objeto relacionado desde los datos; seis casos de prueba. | Validación correcta con menos reglas o casos. | Solo validación nativa o mensajes poco claros. | Sin validación. | |
| 4. Comprensión del DOM y los eventos* | 20 | Explica DOM, propagación, delegación y límites de la validación del cliente con ejemplos propios. | Explicación correcta con imprecisiones menores. | Explicación superficial o con confusiones puntuales. | Confunde los conceptos centrales. | |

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

**Resumen breve:** la vista ya no se escribe: se genera desde los datos. Los eventos conectan las acciones del usuario con el código, la delegación simplifica la tabla y la validación en vivo detiene los errores antes de que salgan del navegador.

**Dinámica participativa:** el docente escribe en la pizarra seis datos de un formulario; el aula decide, para cada uno, si lo detiene HTML5, una regla propia o solo podría detectarlo el servidor (por ejemplo, un código que ya existe en la base de datos).

**Metacognición:** ¿qué parte del código de hoy podrías reescribir sin mirar, y cuál necesitas repasar en el laboratorio interactivo?

**Proyección:** en S4 el formulario se procesa: se leen los datos con `FormData`, se convierten a sus tipos, se registran y editan productos, y la interfaz maneja la espera y los errores.

## Bibliografía

- Haverbeke, M. (2024). *Eloquent JavaScript* (4.ª ed.). No Starch Press. https://eloquentjavascript.net
- Haverbeke, M. (2024). *JavaScript elocuente: una introducción moderna a la programación*. Anaya Multimedia.
- MDN Web Docs. (s. f.). *Introducción al DOM*. Mozilla. https://developer.mozilla.org/es/docs/Web/API/Document_Object_Model/Introduction
- MDN Web Docs. (s. f.). *Validación de datos de formularios*. Mozilla. https://developer.mozilla.org/es/docs/Learn/Forms/Form_validation
- Orós, J. (2022). *JavaScript: curso práctico de formación* (1.ª ed.). Alphaeditorial.
