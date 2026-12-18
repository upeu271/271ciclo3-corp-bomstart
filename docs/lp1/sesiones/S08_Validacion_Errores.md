# S8 - Validación, manejo de errores y presentación del CRUD MVC

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S8](../interactivo/s08/index.html){ .md-button .md-button--primary target=_blank } [📦 Código de ejemplo BomStart Spring](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring){ .md-button target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

El CRUD de S7 funciona cuando el usuario se porta bien. Pero el navegador no protege nada: cualquiera puede enviar el formulario sin pasar por sus `required`, con un precio negativo o un código de diez letras, o pedir `/productos/999/editar`. Hoy el servidor deja de confiar: valida cada dato con **Bean Validation**, devuelve los errores junto al campo que los causó, atiende las excepciones en un solo lugar con `@ControllerAdvice` y muestra páginas de error propias en lugar de la traza de Java.

### 1.2 Índice

1. Por qué validar en el servidor.
2. Bean Validation: anotaciones en el modelo.
3. `@Valid` y `BindingResult` en el controlador.
4. Errores por campo en Thymeleaf.
5. Reglas de negocio con campo.
6. Manejo global de excepciones y páginas de error.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Robustecer** el CRUD de la entidad principal **aplicando** validaciones del lado del servidor con Bean Validation, mensajes de error por campo, manejo global de excepciones y páginas de error propias, **manteniendo** una presentación consistente y responsive.

### 1.4 Producto de sesión

Módulo de productos de BomStart con: anotaciones de validación en `Producto` (`@NotBlank`, `@Pattern`, `@Size`, `@DecimalMin`, `@PositiveOrZero`...); controlador con `@Valid` y `BindingResult`; formulario con `th:errorclass` y `th:errors`; `ReglaNegocioException` con campo (código repetido junto al campo); `ManejadorGlobalErrores` con `@ControllerAdvice`; páginas `error/404`, `error/409` y `error/500`; pruebas de validación sin arrancar Spring.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Tener el CRUD de S7 funcionando. Repasar la validación del navegador de la Unidad 1 (S4: `required`, `pattern`, `validity`). | Laboratorio interactivo S8, secciones 1 y 2. |
| Clase presencial | El docente "ataca" el CRUD de S7 (formulario sin `required`, URL inexistente) y lo blinda paso a paso; cada estudiante replica en su entidad principal. | Pasos 3.1 a 3.6 de esta guía; laboratorio interactivo S8, secciones 3 a 5. |
| Evaluación formativa | Demostración: el formulario rechaza datos inválidos aunque se quite la validación del navegador, y una URL inexistente muestra la página 404 propia. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el precio que pasó por debajo de la mesa

En una tienda en línea (caso hipotético), el formulario de productos tenía `min="0.10"` en el precio. Un usuario abrió las herramientas del navegador (F12), borró ese atributo y guardó un producto a S/ −5.00. El sistema lo aceptó: el servidor confiaba en que el navegador ya había revisado. Durante una semana, cada venta de ese producto *restó* dinero de la caja. Ese mismo sistema, al pedir un id que no existía, mostraba una página blanca con 80 líneas de `NullPointerException`, el nombre de las tablas y la versión del servidor.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En la Unidad 1, ¿qué hacía `required` y quién lo verificaba?

**Comprensión**

1. ¿Por qué la validación del navegador no basta para proteger los datos?
2. ¿Qué información de la traza de error le sirve a un atacante?

### 1.7 Ubicación en el curso

- Unidad: U2 - Desarrollo de Aplicaciones Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes.
- Avance del producto en esta sesión: CRUD **validado** con manejo de errores y presentación consistente.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S6: Proyecto MVC y primer listado"] --> B["S7: CRUD con DAO"] --> C["S8: Validación y errores"] --> D["S9: Objetos relacionados"] --> E["S10: Cabecera–detalle y reportes"] --> F["S11: Otros frameworks MVC"] --> G["S12: Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B done;
    class C today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Dónde se valida cada cosa**

```mermaid
flowchart LR
    N["Navegador<br/>required, pattern, min<br/>(comodidad)"] -->|POST| B["Data binding<br/>texto → BigDecimal, Integer"]
    B --> V["@Valid: Bean Validation<br/>@NotBlank, @Pattern, @DecimalMin<br/>(formato)"]
    V -->|errores| F["Vuelve al formulario<br/>th:errors junto al campo"]
    V -->|sin errores| S["Servicio<br/>reglas de negocio<br/>(código único)"]
    S -->|ReglaNegocioException| F
    S --> D[("DAO → MySQL<br/>NOT NULL, UNIQUE<br/>(última defensa)")]
    C["Controlador"] -.->|excepción no capturada| G["@ControllerAdvice<br/>página 404 / 409 / 500"]
```

Lectura del diagrama: el dato pasa por cuatro filtros. El navegador ayuda al usuario honesto; Bean Validation revisa el **formato** de cada campo; el servicio revisa las **reglas que necesitan la base de datos** (¿el código ya existe?); y las restricciones de la tabla (`NOT NULL`, `UNIQUE`) son la última defensa. Lo que nadie capturó termina en el manejador global, que muestra una página clara y registra el detalle en el log.

### 2.2 Bean Validation: las reglas viven en el modelo

Bean Validation (Jakarta Validation, implementada por Hibernate Validator) permite escribir las reglas de formato **una sola vez**, como anotaciones del modelo. Las usa el controlador con `@Valid`, y también JPA antes de guardar.

**Tabla 2. Anotaciones más usadas**

| Anotación | Qué exige | Ejemplo en `Producto` |
|---|---|---|
| `@NotNull` | Que no sea `null` (para números, fechas, objetos). | `precio`, `stock` |
| `@NotBlank` | Texto no vacío ni solo espacios. | `codigo`, `nombre` |
| `@Size(min, max)` | Largo de un texto o tamaño de una lista. | `nombre` entre 3 y 60 |
| `@Pattern(regexp)` | Que el texto cumpla una expresión regular. | `codigo`: `^[A-Za-z]{3}-\d{3}$` |
| `@DecimalMin` / `@DecimalMax` | Límites para decimales (`BigDecimal`). | `precio` entre 0.10 y 99 999.99 |
| `@PositiveOrZero`, `@Positive`, `@Min`, `@Max` | Límites para enteros. | `stock` ≥ 0 |
| `@Email`, `@Past`, `@Future` | Correo válido, fecha pasada o futura. | (clientes, fechas de vencimiento) |

Cada anotación lleva su `message` en español. Así no dependes del idioma del servidor.

### 2.3 `@Valid` y `BindingResult`

En el controlador, `@Valid` antes del `@ModelAttribute` pide validar el objeto. Los errores (de conversión, como "abc" en el precio, y de validación) quedan en `BindingResult`, que **debe ir justo después** del objeto validado. Si lo olvidas, Spring lanza una excepción en lugar de dejarte manejar los errores.

Con errores, el controlador **no redirige**: devuelve la vista del formulario con el objeto (lo que el usuario escribió) y los errores.

### 2.4 Errores por campo en Thymeleaf

**Tabla 3. Atributos de Thymeleaf para errores**

| Atributo o expresión | Qué hace |
|---|---|
| `th:errorclass="is-invalid"` | Agrega la clase al campo solo si tiene errores (Bootstrap lo pinta en rojo). |
| `th:errors="*{codigo}"` | Escribe el o los mensajes de error del campo. Va en un `div.invalid-feedback`. |
| `${#fields.hasErrors('codigo')}` | `true` si el campo tiene errores (para `th:if` o `th:classappend`). |
| `${#fields.hasAnyErrors()}` | `true` si hay algún error en el formulario (para un aviso general). |
| `${#fields.globalErrors()}` | Errores que no son de un campo (`resultado.reject(...)`). |

### 2.5 Reglas de negocio con campo

"El código ya existe" no lo puede saber una anotación: necesita consultar la base de datos, así que lo revisa el servicio. Para mostrarlo junto al campo, `ReglaNegocioException` ahora lleva el **nombre del campo**, y el controlador lo agrega a `BindingResult` con `rejectValue`. Así el usuario ve el mismo estilo de error, venga de una anotación o del servicio.

### 2.6 Manejo global de excepciones y páginas de error

**Tabla 4. Qué pasa con cada error**

| Situación | Quién la atiende | Respuesta |
|---|---|---|
| Campo inválido | `@Valid` + `BindingResult` en el controlador | El formulario con el mensaje junto al campo (200). |
| Código repetido | Servicio → `ReglaNegocioException("codigo", ...)` → `rejectValue` | El formulario con el mensaje junto al campo (200). |
| `/productos/999/editar` | `RecursoNoEncontradoException` → `ManejadorGlobalErrores` | `error/404.html` con el mensaje (404). |
| Regla rota fuera de un formulario | `ReglaNegocioException` → `ManejadorGlobalErrores` | `error/409.html` (409). |
| URL que no existe (`/productoss`) | Spring Boot | `error/404.html` (404). |
| Fallo inesperado (base de datos caída, bug) | Spring Boot | `error/500.html` (500). El detalle va al log, no al usuario. |

`@ControllerAdvice` es un componente que se aplica a todos los controladores: sus métodos `@ExceptionHandler` reciben las excepciones que nadie capturó. Spring Boot, además, busca sola las plantillas `templates/error/404.html` y `templates/error/500.html` para sus propios errores.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** blindar el CRUD de productos de BomStart con validación en el servidor, errores por campo, manejo global de excepciones y páginas de error (Producto de la sesión en 1.4).

**Propósito de la actividad:** que ningún dato inválido llegue a la base de datos y que ningún error muestre la traza al usuario.

**Orientaciones metodológicas:** antes de cada paso, el docente provoca el error (quita `required` con F12, pide un id inexistente) y después lo corrige. Un commit por paso.

**Actividades para realizar:**

- **3.1** Comprobar el problema.
- **3.2** Anotar el modelo.
- **3.3** Validar en el controlador.
- **3.4** Mostrar los errores en el formulario.
- **3.5** Llevar la regla de negocio al campo.
- **3.6** Centralizar las excepciones y crear las páginas de error.

### 3.1 Comprobar el problema

Abre `/productos/nuevo`, presiona F12, borra los atributos `required` y `min` del precio, escribe `-5` y guarda. Con el código de S7, el producto se registra o la aplicación muestra una página de error técnica. Después visita `/productos/999/editar`. Anota lo que ves: es lo que vas a corregir.

**Producto del paso:** lista de los fallos encontrados (para el informe).

### 3.2 Anotar el modelo

La dependencia `spring-boot-starter-validation` ya está en el `pom.xml` desde S6. Agrega las anotaciones a `Producto`:

```java title="models/Producto.java"
@NotBlank(message = "El código es obligatorio.")
@Pattern(regexp = "^[A-Za-z]{3}-\\d{3}$", message = "Usa tres letras, un guion y tres números. Ejemplo: ABR-001.")
@Column(nullable = false, unique = true, length = 7)
private String codigo;

@NotBlank(message = "El nombre es obligatorio.")
@Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres.")
@Column(nullable = false, length = 60)
private String nombre;

@NotNull(message = "El precio es obligatorio.")
@DecimalMin(value = "0.10", message = "El precio mínimo es S/ 0.10.")
@DecimalMax(value = "99999.99", message = "El precio máximo es S/ 99 999.99.")
@Column(nullable = false, precision = 10, scale = 2)
private BigDecimal precio;

@NotNull(message = "El stock es obligatorio.")
@PositiveOrZero(message = "El stock no puede ser negativo.")
@Max(value = 100000, message = "El stock máximo es 100 000 unidades.")
@Column(nullable = false)
private Integer stock;
```

Fíjate en la diferencia: `@Column(nullable = false)` es una restricción **de la tabla**; `@NotNull` es una regla **de validación** que se revisa antes de llegar a la tabla, con un mensaje para el usuario.

**Producto del paso:** reglas de formato escritas una sola vez en el modelo.

### 3.3 Validar en el controlador

```java title="controller/ProductoController.java"
@PostMapping("/guardar")
public String guardar(@Valid @ModelAttribute("producto") Producto producto, BindingResult resultado,
                      Model model, RedirectAttributes flash) {
    if (resultado.hasErrors()) {
        return "productos/formulario";   // sin redirigir: se muestran los errores
    }
    // ... igual que en S7
}
```

Y como el manejo de "no existe" pasa a ser global (paso 3.6), `editar` y `eliminar` quedan más cortos:

```java title="controller/ProductoController.java"
@GetMapping("/{id}/editar")
public String editar(@PathVariable Long id, Model model) {
    model.addAttribute("producto", servicio.buscar(id)); // si no existe → página 404
    return "productos/formulario";
}
```

**Producto del paso:** el servidor rechaza datos inválidos aunque el navegador no los revise.

### 3.4 Mostrar los errores en el formulario

Agrega `novalidate` al `<form>` para ver la validación del servidor (en producción puedes dejar ambas), un aviso general y, en cada campo, `th:errorclass` y `th:errors`:

```html title="templates/productos/formulario.html"
<form th:action="@{/productos/guardar}" th:object="${producto}" method="post" novalidate>
  <div class="alert alert-danger" th:if="${#fields.hasAnyErrors()}" role="alert">
    <i class="bi bi-exclamation-octagon"></i> Revisa los campos marcados en rojo.
  </div>

  <label for="codigo" class="form-label">Código</label>
  <input type="text" class="form-control text-uppercase" th:field="*{codigo}" th:errorclass="is-invalid">
  <div class="invalid-feedback" th:errors="*{codigo}">El código es obligatorio.</div>
  <!-- igual para nombre, descripcion, precio y stock -->
</form>
```

Prueba: envía el formulario vacío, con `AB-1` en el código, con `abc` en el precio. Cada error aparece junto a su campo y los demás datos se conservan.

**Producto del paso:** errores claros, en español, junto al campo que los causó.

### 3.5 Llevar la regla de negocio al campo

```java title="services/ReglaNegocioException.java"
public class ReglaNegocioException extends RuntimeException {
    private final String campo;

    public ReglaNegocioException(String mensaje) { this(null, mensaje); }

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public String getCampo() { return campo; }
}
```

En el servicio: `throw new ReglaNegocioException("codigo", "El código " + p.getCodigo() + " ya está registrado en otro producto.");`. En el controlador:

```java title="controller/ProductoController.java"
} catch (ReglaNegocioException e) {
    if (e.getCampo() != null) {
        resultado.rejectValue(e.getCampo(), "regla", e.getMessage()); // junto al campo
    } else {
        model.addAttribute("error", e.getMessage());                 // arriba del formulario
    }
    return "productos/formulario";
}
```

**Producto del paso:** el código repetido se muestra igual que un error de formato.

### 3.6 Centralizar las excepciones y crear las páginas de error

```java title="controller/ManejadorGlobalErrores.java"
@ControllerAdvice
public class ManejadorGlobalErrores {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(RecursoNoEncontradoException e, Model model) {
        model.addAttribute("mensaje", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(ReglaNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String reglaNegocio(ReglaNegocioException e, Model model) {
        model.addAttribute("mensaje", e.getMessage());
        return "error/409";
    }
}
```

Crea `templates/error/404.html`, `409.html` y `500.html` con el layout de siempre, un código grande, un mensaje y botones para volver. El mensaje usa el operador Elvis de Thymeleaf para tener un texto por defecto:

```html title="templates/error/404.html (extracto)"
<p class="error-codigo text-primary">404</p>
<h1 class="h3"><i class="bi bi-search"></i> No encontramos lo que buscas</h1>
<p class="text-secondary" th:text="${mensaje} ?: 'La página o el registro que pediste no existe.'"></p>
```

Prueba `/productos/999/editar` y `/productoss`. Por último, corre las pruebas: `ProductoValidacionTests` usa el validador directamente, sin arrancar Spring, y comprueba los mensajes en español.

**Producto del paso:** ningún error muestra la traza; cada uno tiene su página y su código HTTP.

**Evidencia de aprendizaje:** CRUD que rechaza datos inválidos en el servidor con mensajes por campo, código repetido junto al campo, páginas 404/409/500 propias y pruebas de validación (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Agrega Bean Validation a la entidad principal de tu proyecto: al menos cinco reglas con mensajes en español, incluida una `@Pattern`.
2. Valida con `@Valid` y `BindingResult` y muestra los errores por campo con `th:errorclass` y `th:errors`.
3. Lleva tus reglas de negocio al campo con `ReglaNegocioException(campo, mensaje)`.
4. Crea el `@ControllerAdvice` y las páginas 404, 409 y 500 con el estilo de tu proyecto.
5. Escribe al menos cuatro pruebas de validación sin arrancar Spring.
6. Recorre el laboratorio interactivo S8 y resuelve su mini-quiz.

### 4.2 Propósito

Que tu sistema sea confiable aunque el usuario se equivoque o intente engañarlo, y que sus errores se vean profesionales.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S08_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6). Incluye una captura con F12 mostrando que quitaste `required` y el servidor igual rechazó el dato.

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué regla validaste con una anotación y cuál necesitó el servicio? ¿Por qué esa diferencia?
¿Qué información NO debe mostrar nunca una página de error y por qué?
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
- La entidad principal tiene al menos cinco reglas de Bean Validation con mensajes en español.
- El formulario rechaza datos inválidos aunque se quite la validación del navegador (captura con F12).
- Los errores se muestran junto al campo y se conservan los datos escritos.
- Al menos una regla de negocio se muestra junto a su campo.
- Las páginas 404 y 500 son propias y no muestran la traza.
- Las pruebas de validación pasan (captura del panel de pruebas).
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Por qué `BindingResult` debe ir justo después del objeto con `@Valid`?
2. ¿Qué diferencia hay entre `@NotNull` y `@Column(nullable = false)`?
3. ¿Por qué con errores el controlador devuelve la vista y no hace `redirect`?
4. ¿Qué hace `@ControllerAdvice` y qué ventaja tiene sobre un `try/catch` en cada método?
5. ¿Qué es un código HTTP 404, 409 y 500?

### 4.6 Rúbrica de evaluación

**Tabla 5. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Validación en el servidor | 30 | Cinco o más reglas con mensajes en español; rechaza datos aunque se quite la validación del navegador. | Reglas correctas con algún mensaje genérico. | Pocas reglas o solo en el navegador. | Sin validación en el servidor. | |
| 2. Errores por campo y reglas de negocio | 25 | Errores junto a cada campo, datos conservados, regla de negocio en su campo. | Errores visibles pero generales. | Errores que borran los datos escritos. | Sin mensajes de error. | |
| 3. Manejo global y páginas de error* | 25 | `@ControllerAdvice` y páginas 404/409/500 propias, sin traza y con código HTTP correcto. | Páginas propias con un detalle faltante. | Solo una página propia. | Se muestra la traza al usuario. | |
| 4. Pruebas y comprensión* | 20 | Cuatro o más pruebas de validación; explica el recorrido del dato con ejemplos propios. | Pruebas mínimas o explicación con imprecisiones. | Una prueba o explicación superficial. | Sin pruebas; confunde conceptos. | |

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

**Resumen breve:** el navegador ayuda, el servidor decide. El formato se valida con anotaciones, las reglas que necesitan datos en el servicio, y todo error termina en una página clara con su código HTTP.

**Dinámica participativa:** el docente muestra un dato (`""`, `"ab-12"`, `-3`, `"abc"` en el precio, `/productos/999`) y el aula dice qué filtro lo detiene y qué ve el usuario.

**Metacognición:** ¿qué dato de tu proyecto, si llegara inválido a la base de datos, causaría más daño?

**Proyección:** en S9 el producto deja de estar solo: cada uno pertenece a una **categoría**. Aprenderás a relacionar objetos, a elegirlos en un formulario y a proteger esa relación.

## Bibliografía

- Reddy, K. S. P., & Upadhyayula, S. (2022). *Beginning Spring Boot 3: Build dynamic cloud-native Java applications and microservices* (2.ª ed.). Apress. https://doi.org/10.1007/978-1-4842-8792-7
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- Hoffman, A. (2024). *Web application security: Exploitation and countermeasures for modern web applications* (2.ª ed.). O'Reilly Media.
- Hibernate. (s. f.). *Hibernate Validator: Reference guide*. https://docs.jboss.org/hibernate/validator/9.0/reference/en-US/html_single/
- Spring. (s. f.). *Spring Boot: Error handling*. https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.spring-mvc.error-handling
- Thymeleaf. (s. f.). *Tutorial: Thymeleaf + Spring. Validation and error messages*. https://www.thymeleaf.org/doc/tutorials/3.1/thymeleafspring.html#validation-and-error-messages
