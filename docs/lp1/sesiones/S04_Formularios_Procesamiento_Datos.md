# S4 - Formularios, procesamiento de datos e interacción web

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S4](../interactivo/s04/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Un formulario validado todavía no hace nada: los datos siguen en la pantalla. Procesarlos significa leerlos, convertirlos al tipo correcto (el precio que escribió el usuario es texto, no número), aplicar las reglas del negocio, enviarlos, esperar la respuesta y mostrarle al usuario qué pasó. Si algo falla en el camino, el usuario no debe perder lo que escribió. Con esta sesión se cierra el ciclo del formulario y queda listo el producto de la Unidad 1.

### 1.2 Índice

1. El ciclo de vida del envío de un formulario.
2. Captura de datos con `FormData` y conversión de tipos.
3. Métodos de envío: GET, POST y `fetch` con JSON.
4. Estados de la interfaz: espera, éxito y error.
5. Procesamiento básico de datos: cálculos y resúmenes.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Integrar** la landing page, los formularios, las validaciones y el procesamiento básico de datos en una página web interactiva.

### 1.4 Producto de sesión

Página `productos.html` de BomStart con registro, edición y eliminación de productos: envío controlado con `preventDefault`, lectura con `FormData` y conversión de tipos, regla de negocio (código no repetido), persistencia simulada con `js/api.js` (`crear`, `actualizar`, `eliminar` sobre `localStorage`), botón en estado de carga, avisos (*toast*) de éxito y error, y resúmenes recalculados (valor del inventario y stock bajo en `index.html`).

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Revisar los tipos de `input` de HTML5 y el formulario validado de S3. | Presentación *Dominando formularios web: HTML, CSS y JavaScript* (aula virtual); laboratorio interactivo S4, secciones 1 y 2. |
| Clase presencial | El docente completa en vivo el ciclo de registro y edición de BomStart, provocando errores a propósito; cada equipo replica con su entidad principal. | Pasos 3.1 a 3.6 de esta guía; laboratorio interactivo S4, secciones 3 a 5. |
| Evaluación formativa | Revisión del flujo completo con casos de éxito y de error. La evidencia se completa fuera del aula y forma parte del producto U1. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el doble clic que duplicó el inventario

En una ferretería (caso hipotético), el botón **Guardar** tardaba unos segundos en responder cuando la conexión estaba lenta. Los vendedores, impacientes, hacían clic otra vez. Cada clic registraba el producto de nuevo. Además, cuando el servidor fallaba, el formulario se limpiaba y había que volver a escribir todo. En un mes aparecieron 140 productos duplicados y varios con stock "105" porque el sistema concatenó `"10"` y `"5"` en lugar de sumarlos.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En S3, ¿qué tipo de dato tenía `campo.value` cuando el usuario escribía un número?

**Comprensión**

1. ¿Qué debería hacer el botón mientras se espera la respuesta del servidor?
2. ¿Por qué `"10" + "5"` da `"105"` y cómo se evita al procesar un formulario?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos del Desarrollo Web.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Página web interactiva: landing page responsive y formularios, con HTML, CSS y JavaScript nativos.
- Avance del producto en esta sesión: formularios procesados e integrados; el producto de la unidad queda completo para S5.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S1: Estructura y primer recurso web"] --> B["S2: Landing responsive con CSS nativo"] --> C["S3: Vistas dinámicas y validación"] --> D["S4: Formularios procesados"] --> E["S5: Evaluación U1"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C done;
    class D today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Ciclo de vida del envío del formulario de productos**

```mermaid
flowchart LR
    F["Formulario<br/>submit"] -->|preventDefault| V{"¿Válido?"}
    V -->|no| F
    V -->|sí| D["FormData →<br/>objeto tipado"]
    D --> R{"¿Código<br/>repetido?"}
    R -->|sí| F
    R -->|no| A["Api.crear /<br/>Api.actualizar"]
    A -->|ok| T["Repintar tabla<br/>+ aviso de éxito"]
    A -->|error| E["Aviso de error<br/>(datos intactos)"]
```

Lectura del diagrama: el envío se intercepta, se valida, los datos se leen y convierten, se aplica la regla de negocio y recién entonces se envían. Según la respuesta, la tabla se actualiza o se muestra el error sin perder lo escrito. Hoy `Api` simula el servidor en el navegador; en la Unidad 2 la misma llamada llegará a un controlador de Spring Boot.

### 2.2 El ciclo de vida del envío de un formulario

Cuando el usuario presiona un botón `type="submit"`, el navegador dispara el evento `submit` y, por defecto, envía los datos a la dirección del atributo `action` y **recarga** la página con la respuesta. Con `evento.preventDefault()` se cancela ese comportamiento y el código toma el control: valida, procesa, envía con `fetch` y actualiza solo la parte de la página que cambió.

En el proyecto, el `submit` del formulario de productos sigue siempre el mismo orden: prevenir, validar, leer, convertir, aplicar la regla, enviar y reaccionar a la respuesta.

### 2.3 Captura de datos con `FormData` y conversión de tipos

`new FormData(formulario)` recoge el valor de todos los campos que tienen atributo `name`. Con `Object.fromEntries` se convierte en un objeto simple. Dos detalles importan:

- **Todo llega como texto.** `"5.50"` no es `5.5`: hay que convertir con `Number()` antes de calcular o comparar.
- **Un checkbox sin marcar no aparece.** Se convierte con `datos.activo === 'on'`.

**Tabla 2. De FormData al objeto del dominio**

| Campo | En `FormData` | Conversión | En el objeto |
|---|---|---|---|
| `codigo` | `"beb-003 "` | `.trim().toUpperCase()` | `"BEB-003"` |
| `precio` | `"5.50"` | `Number(Number(v).toFixed(2))` | `5.5` |
| `stock` | `"12"` | `Number(v)` | `12` |
| `categoriaId` | `"2"` | `Number(v)` | `2` |
| `activo` | (no aparece) | `v === 'on'` | `false` |

En el proyecto, la función `leerProducto(form)` hace esa conversión en un solo lugar.

### 2.4 Métodos de envío: GET, POST y `fetch` con JSON

**Tabla 3. Tres formas de enviar un formulario**

| Forma | Dónde viajan los datos | Recarga la página | Úsala para |
|---|---|---|---|
| `<form method="get">` | En la URL: `?nombre=leche&categoria=3` | Sí | Buscar y filtrar (la URL se puede compartir). |
| `<form method="post">` | En el cuerpo: `codigo=BEB-003&precio=5.50` | Sí | Crear o modificar datos. Así enviarás los formularios a Spring Boot en la U2. |
| `fetch` con JSON | En el cuerpo: `{"codigo":"BEB-003","precio":5.5}` | No | Interfaces que se actualizan sin recargar. Es lo que simula `api.js`. |

Nunca envíes contraseñas ni datos personales con GET: quedan en el historial del navegador y en los registros del servidor.

### 2.5 Estados de la interfaz: espera, éxito y error

Un servidor tarda y a veces falla. La interfaz debe comunicar en qué estado está:

**Tabla 4. Estados del formulario y respuesta de la interfaz**

| Estado | Qué ve el usuario |
|---|---|
| Enviando | Botón deshabilitado con indicador de carga (evita el doble envío). |
| Éxito | Diálogo cerrado, tabla actualizada, aviso verde. |
| Error de datos (400, 409) | Campo marcado con el mensaje; el diálogo sigue abierto. |
| Error del servidor (500) o sin conexión | Aviso rojo; los datos escritos se conservan para reintentar. |

Con `async/await`, el código espera la promesa dentro de un `try/catch`; el `finally` reactiva el botón pase lo que pase.

### 2.6 Procesamiento básico de datos: cálculos y resúmenes

Procesar datos también es **calcular**: totales, cantidades por grupo, promedios, alertas. `reduce` recorre un arreglo acumulando un resultado:

```js
const valorInventario = productos.reduce((suma, p) => suma + p.precio * p.stock, 0);
const stockBajo = productos.filter((p) => p.stock < 5).length;
```

En el proyecto, el pie de la tabla de productos y los indicadores de `index.html` se recalculan cada vez que cambian los datos. En la Unidad 2 estos resúmenes los hará SQL con `SUM`, `COUNT` y `GROUP BY` (BD1).

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** completar el registro, la edición y la eliminación de la entidad principal, con procesamiento de datos, regla de negocio, estados de la interfaz y resúmenes (Producto de la sesión en 1.4).

**Propósito de la actividad:** que el formulario de tu sistema funcione de punta a punta como lo haría con un servidor real, y que esté listo para conectarse al backend en la Unidad 2.

**Orientaciones metodológicas:** el docente completa cada paso con BomStart y provoca errores a propósito (doble clic, servidor caído, código repetido) para mostrar cómo responde la interfaz. Cada equipo replica con su entidad principal.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Interceptar el envío y leer los datos con `FormData`.
- **3.3** Aplicar la regla de negocio y registrar.
- **3.4** Editar con el mismo formulario.
- **3.5** Eliminar con confirmación y regla de asociación.
- **3.6** Recalcular los resúmenes.

### 3.1 Verificar el punto de partida

La tabla de S3 se genera desde los datos, los filtros responden y el formulario valida en vivo. Reemplaza tu `js/api.js` por la versión completa del ejemplo ([`js/api.js`](https://github.com/upeu271/271ciclo3-corp-bomstart/blob/main/lp1/u1-bomstart-web/js/api.js)), que agrega `crear`, `actualizar` y `eliminar` con persistencia en `localStorage` y una pequeña latencia, como un servidor.

En la consola, prueba:

```js
await Api.crear('productos', { codigo: 'TST-001', nombre: 'Prueba', precio: 1, stock: 1, categoriaId: 1, activo: true });
(await Api.listar('productos')).length
```

**Producto del paso:** `Api` completo funcionando en la consola.

### 3.2 Interceptar el envío y leer los datos con `FormData`

```js
function leerProducto(form) {
  const datos = Object.fromEntries(new FormData(form));
  return {
    codigo: datos.codigo.trim().toUpperCase(),
    nombre: datos.nombre.trim(),
    precio: Number(Number(datos.precio).toFixed(2)),
    stock: Number(datos.stock),
    categoriaId: Number(datos.categoriaId),
    activo: datos.activo === 'on', // un checkbox sin marcar no viaja en el FormData
  };
}

formulario.addEventListener('submit', async (evento) => {
  evento.preventDefault();                        // sin recarga: tomamos el control
  if (!validarTodo()) {
    formulario.querySelector('.es-invalido')?.focus();
    return;
  }
  const producto = leerProducto(formulario);
  console.log('Producto listo para enviar:', producto);
});
```

Envía el formulario con y sin marcar "Producto activo" y compara lo que muestra la consola.

**Error frecuente:** la página se recarga al guardar y se pierde todo. El `preventDefault()` no se ejecuta: revisa que el listener esté en el `<form>` (evento `submit`) y no en el botón (evento `click`).

**Producto del paso:** el envío se intercepta y se obtiene un objeto con los tipos correctos.

### 3.3 Aplicar la regla de negocio y registrar

Antes de enviar, verifica que el código no esté repetido. Luego registra con el botón en estado de carga y avisa el resultado:

```js
const repetido = productos.some((p) => p.codigo === producto.codigo && p.id !== Number(id));
if (repetido) {
  formulario.codigo.classList.add('es-invalido');
  formulario.codigo.closest('.campo').querySelector('.ayuda-error').textContent = 'Ese código ya existe.';
  formulario.codigo.focus();
  return;
}

try {
  await UI.conCarga(botonGuardar, async () => {
    productos.push(await Api.crear('productos', producto));
  });
  dialogo.close();
  pintar();
  UI.avisar('Producto registrado.');
} catch (e) {
  UI.avisar(e.message, 'peligro');              // el diálogo sigue abierto, con los datos
}
```

`UI.conCarga` deshabilita el botón y muestra un indicador mientras espera; `UI.avisar` muestra un aviso flotante hecho con CSS (`@keyframes entrar` y `salir`) ([`js/ui.js`](https://github.com/upeu271/271ciclo3-corp-bomstart/blob/main/lp1/u1-bomstart-web/js/ui.js)). Recarga la página: el producto sigue ahí, guardado en `localStorage`.

**Producto del paso:** registro con regla de negocio, botón en estado de carga y aviso del resultado.

### 3.4 Editar con el mismo formulario

El mismo formulario sirve para registrar y para editar. Un campo oculto `<input type="hidden" name="id">` indica el caso: vacío es nuevo; con valor es edición.

```js
function abrirFormulario(producto) {
  formulario.reset();
  Validaciones.limpiar(formulario);
  tituloDialogo.textContent = producto ? 'Editar producto' : 'Nuevo producto';
  formulario.id.value = producto?.id ?? '';
  if (producto) {
    formulario.codigo.value = producto.codigo;
    formulario.nombre.value = producto.nombre;
    formulario.precio.value = producto.precio;
    formulario.stock.value = producto.stock;
    formulario.categoriaId.value = producto.categoriaId;
    formulario.activo.checked = producto.activo;
  }
  dialogo.showModal();
}
```

En el `submit`, si hay `id`, llama a `Api.actualizar('productos', id, producto)` y reemplaza el producto en la lista; si no, a `Api.crear`. El código completo está en [`js/productos.js`](https://github.com/upeu271/271ciclo3-corp-bomstart/blob/main/lp1/u1-bomstart-web/js/productos.js).

**Producto del paso:** edición desde el botón de cada fila, con el formulario precargado.

### 3.5 Eliminar con confirmación y regla de asociación

1. En la delegación de la tabla (S3), la acción `eliminar` pide confirmación, llama a `Api.eliminar` y repinta.
2. En `categorias.html`, una categoría con productos **no** se puede eliminar: es la misma regla que una clave foránea en BD1.

    ```js
    if (productos.some((p) => p.categoriaId === id)) {
      UI.avisar(`No puedes eliminar "${categoria.nombre}": tiene productos asociados.`, 'danger');
      return;
    }
    ```

3. Agrega en `categorias.html` el formulario de nueva categoría (nombre obligatorio y no repetido).

**Producto del paso:** eliminación con confirmación y regla de asociación entre las dos entidades.

### 3.6 Recalcular los resúmenes

1. Al pie de la tabla, muestra cuántos productos se ven y el valor del inventario filtrado:

    ```js
    const valorInventario = lista.reduce((suma, p) => suma + p.precio * p.stock, 0);
    resumen.textContent = `${lista.length} de ${productos.length} productos · Inventario: ${UI.soles(valorInventario)}`;
    ```

2. En `index.html`, muestra indicadores calculados (productos activos, categorías, productos con stock bajo, valor del inventario) y la lista de productos con stock bajo.
3. Registra, edita y elimina productos, y comprueba que los indicadores cambian.

Ejecuta la Tabla 5 completa.

**Tabla 5. Casos de prueba del producto de la unidad**

| Caso | Acción | Resultado esperado |
|---|---|---|
| Registro válido | Nuevo producto con datos correctos. | Fila nueva, aviso verde, indicadores actualizados. |
| Código repetido | Registrar `ABR-001` otra vez. | "Ese código ya existe."; diálogo abierto. |
| Edición | Cambiar el precio del arroz. | Fila actualizada sin recargar. |
| Doble clic | Clic rápido dos veces en Guardar. | Un solo registro (botón deshabilitado). |
| Persistencia | Recargar la página. | Los cambios siguen ahí. |
| Asociación | Eliminar una categoría con productos. | Aviso rojo; la categoría no se elimina. |
| Reinicio | Botón "Reiniciar datos". | Vuelven los datos de `data/*.json`. |

**Error frecuente:** el valor del inventario muestra `NaN`. Algún producto tiene `precio` o `stock` como texto: revisa la conversión en `leerProducto`.

**Producto del paso:** resúmenes que se recalculan con cada cambio y la tabla de casos de prueba ejecutada.

**Evidencia de aprendizaje:** página web interactiva con landing responsive, formularios validados y procesados, regla de negocio y resúmenes (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Completa el producto de la Unidad 1 sobre el dominio de tu proyecto integrador y prepara la evidencia para S5.

1. Implementa en tu entidad principal el registro, la edición y la eliminación con `FormData`, conversión de tipos, una regla de negocio propia y estados de carga, éxito y error.
2. Implementa la regla de asociación en tu entidad de clasificación.
3. Muestra al menos dos resúmenes calculados con `reduce` o `filter` (por ejemplo, total por categoría).
4. Ejecuta tu propia tabla de casos de prueba (al menos siete casos, como la Tabla 5) y registra los resultados.
5. Completa el archivo [`lp1-producto.md`](../../proyecto-integrador/u1/lp1-producto.md) del producto U1 con tu dominio.
6. Recorre el laboratorio interactivo S4, resuelve el reto del editor y su mini-quiz.

### 4.2 Propósito

Que tu página web interactiva cumpla el ciclo completo de un formulario real y quede lista para presentarse y sustentarse como producto de la Unidad 1.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S04_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
Hoy api.js simula el servidor en el navegador. ¿Qué partes de tu código cambiarán cuando en la
Unidad 2 los datos vengan de Spring Boot y una base de datos, y cuáles se mantendrán igual?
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
- Registro, edición y eliminación funcionan sin recargar la página y persisten al recargar.
- Los datos se leen con `FormData` y se convierten a sus tipos; hay al menos una regla de negocio propia.
- El botón Guardar se deshabilita mientras espera y los errores se muestran sin perder los datos escritos.
- La entidad de clasificación aplica la regla de asociación al eliminar.
- Hay al menos dos resúmenes calculados y una tabla con siete o más casos de prueba.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Qué pasa en tu código desde que presiono Guardar hasta que veo la fila nueva?
2. ¿Por qué conviertes los valores del `FormData`? Muestra un caso donde fallaría sin convertir.
3. Simula que el servidor falla: ¿qué ve el usuario y qué pasa con lo que escribió?
4. ¿Cuándo usarías `method="get"` y cuándo `method="post"` en un formulario?

### 4.6 Rúbrica de evaluación

**Tabla 6. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Procesamiento del formulario* | 30 | `preventDefault`, `FormData`, conversión de tipos y registro y edición con el mismo formulario, sin recargar. | Flujo completo con detalles de conversión menores. | Solo registro, o la página se recarga. | El formulario no procesa datos. | |
| 2. Reglas de negocio y asociación* | 25 | Regla propia (p. ej. código único) y regla de asociación al eliminar, con mensajes claros. | Una de las dos reglas. | Reglas presentes pero sin mensaje al usuario. | Sin reglas. | |
| 3. Estados de la interfaz y resúmenes* | 25 | Estado de carga, avisos de éxito y error sin pérdida de datos; dos o más resúmenes que se recalculan. | Estados y un resumen. | Sin estado de carga o resúmenes fijos. | Sin manejo de estados. | |
| 4. Pruebas y comprensión del ciclo* | 20 | Siete o más casos de prueba con resultados y explicación precisa del ciclo de envío y de GET vs POST. | Casos y explicación con imprecisiones menores. | Pocos casos o explicación superficial. | Sin pruebas o confunde los conceptos. | |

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

**Resumen breve:** el formulario ya completa su ciclo: se intercepta, valida, lee, convierte, aplica reglas, envía y reacciona a la respuesta, mientras los resúmenes se recalculan. Ese es tu producto de la Unidad 1.

**Dinámica participativa:** el docente "apaga el servidor" (activa el modo de error en el laboratorio S4) y un equipo demuestra en vivo que su interfaz conserva los datos y avisa el error.

**Metacognición:** si tuvieras que explicar el ciclo de envío en un minuto durante la sustentación, ¿qué pasos nombrarías y en qué orden?

**Proyección:** en S5 presentas y sustentas la página web interactiva y rindes la evaluación teórico-práctica de la Unidad 1. Repasa con el laboratorio interactivo S5.

## Bibliografía

- Haverbeke, M. (2024). *Eloquent JavaScript* (4.ª ed.). No Starch Press. https://eloquentjavascript.net
- MDN Web Docs. (s. f.). *FormData*. Mozilla. https://developer.mozilla.org/es/docs/Web/API/FormData
- MDN Web Docs. (s. f.). *Enviar los datos de un formulario*. Mozilla. https://developer.mozilla.org/es/docs/Learn/Forms/Sending_and_retrieving_form_data
- MDN Web Docs. (s. f.). *Usando Fetch*. Mozilla. https://developer.mozilla.org/es/docs/Web/API/Fetch_API/Using_Fetch
