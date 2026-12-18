# S11 - Otros frameworks MVC y stacks para aplicaciones web

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S11](../interactivo/s11/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

En cinco sesiones construiste BomStart con Spring Boot: rutas, controladores, servicios, DAO, ORM, plantillas, validación, transacciones. Ninguna de esas ideas es exclusiva de Java. Hoy miras la **misma arquitectura MVC** en otros frameworks y stacks para aplicaciones web, y descubres que lo que aprendiste se traslada: cambian el lenguaje y los nombres, no las responsabilidades.

!!! info "Sesión a elección del docente"
    El sílabo deja que cada docente elija cómo trabajar esta sesión: **desarrollar el CRUD de BomStart en otro framework o stack** (por ejemplo, Laravel con TALL stack, Django, ASP.NET Core MVC, Ruby on Rails o Express) **o profundizar en Spring Boot**. Esta guía da el marco común (comparar la arquitectura) y una ruta para cada opción. Si el docente desarrolla otro framework, el examen de la Unidad II (S12) también se rinde en ese framework.

### 1.2 Índice

1. Lo que es igual en todos: el patrón MVC.
2. Cinco frameworks MVC lado a lado.
3. Frameworks frente a stacks.
4. Cómo elegir un framework.
5. Ruta A: el CRUD en el framework elegido. Ruta B: profundizar en Spring Boot.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Identificar** las capas MVC (rutas, controladores, modelos y ORM, vistas y plantillas) en otros frameworks y stacks web, **comparándolas** con su implementación en Spring Boot y, según la ruta que elija el docente, **reproducir** el CRUD de una entidad de BomStart en otro framework o **profundizar** en Spring Boot.

### 1.4 Producto de sesión

Cuadro comparativo de la arquitectura MVC de BomStart en Spring Boot y en al menos otros dos frameworks (rutas, controlador, modelo y ORM, vista, validación, migraciones). Según la ruta elegida por el docente: el CRUD de productos de BomStart en el framework elegido (ruta A) o una mejora de Spring Boot aplicada a BomStart (ruta B).

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Repasar las capas de BomStart (S6 a S10) y el mapa de frameworks de S6. Si el docente anunció un framework, instalar su entorno. | Laboratorio interactivo S11, secciones 1 y 2. |
| Clase presencial | El docente muestra el CRUD de productos en Spring Boot y en el framework elegido, capa por capa, y luego cada estudiante lo reproduce (ruta A) o aplica la mejora de Spring Boot (ruta B). | Secciones 2 y 3 de esta guía; laboratorio interactivo S11, secciones 3 y 4. |
| Evaluación formativa | Cuadro comparativo completo y demostración del CRUD (ruta A) o de la mejora (ruta B). | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la oferta de trabajo en otro lenguaje

Una egresada (caso hipotético) aprendió Spring Boot en la universidad. Su primera oferta de trabajo pedía Laravel; la segunda, Django; la tercera, ASP.NET Core. Pensó que tenía que empezar de cero tres veces. En la entrevista técnica de la primera le pidieron explicar cómo validaría un formulario y cómo evitaría una venta a medias. Respondió con lo que sabía de Spring: `@Valid`, servicio, `@Transactional`. El entrevistador le dijo: "En Laravel es `$request->validate()` y `DB::transaction()`. La idea es la misma: estás contratada".

**Preguntas de análisis**

**Activación de conocimientos previos**

1. ¿Qué responsabilidad tiene cada capa de BomStart: controlador, servicio, DAO, vista?

**Comprensión**

1. ¿Qué cambia y qué se mantiene al pasar de un framework MVC a otro?
2. ¿Qué criterios usarías para elegir un framework para tu proyecto?

### 1.7 Ubicación en el curso

- Unidad: U2 - Desarrollo de Aplicaciones Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes.
- Avance del producto en esta sesión: visión comparada de la arquitectura MVC y, según la ruta, el CRUD en otro framework o una mejora de Spring Boot.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S6: Proyecto MVC y primer listado"] --> B["S7: CRUD con DAO"] --> C["S8: Validación y errores"] --> D["S9: Objetos relacionados"] --> E["S10: Cabecera–detalle y reportes"] --> F["S11: Otros frameworks MVC"] --> G["S12: Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C,D,E done;
    class F today;
```

## 2. Explica

Tiempo: 30 min.

### 2.1 Lo que es igual en todos: el patrón MVC

**Figura 2. El mismo recorrido en cualquier framework MVC**

```mermaid
flowchart LR
    N["Navegador"] -->|"GET /productos"| R["Rutas<br/>(router)"]
    R --> C["Controlador"]
    C --> M["Modelo + ORM<br/>(o DAO)"]
    M --> B[("Base de datos")]
    C --> V["Vista<br/>(plantilla)"]
    V -->|HTML| N
```

Todos los frameworks MVC de servidor reciben una petición, la **enrutan** a un controlador, que usa el **modelo** (casi siempre con un ORM) y elige una **vista** que genera el HTML. Lo que cambia es el lenguaje, los nombres y cuánto decide el framework por ti (convención sobre configuración).

### 2.2 Cinco frameworks MVC lado a lado

**Tabla 2. El CRUD de productos de BomStart en cinco frameworks**

| Pieza | Spring Boot (Java) | Laravel (PHP) | Django (Python) | ASP.NET Core MVC (C#) | Ruby on Rails (Ruby) |
|---|---|---|---|---|---|
| Rutas | `@GetMapping("/productos")` en el controlador | `routes/web.php`: `Route::resource('productos', ...)` | `urls.py`: `path('productos/', views.listar)` | Atributos `[HttpGet]` o rutas convencionales | `config/routes.rb`: `resources :productos` |
| Controlador | `@Controller` + métodos | `ProductoController` con `index`, `create`, `store`... | Vistas (funciones o clases) | `ProductosController : Controller` | `ProductosController` con `index`, `new`, `create`... |
| Modelo y ORM | Entidad JPA + Spring Data (Hibernate) | Modelo Eloquent | Modelo del ORM de Django | Entity Framework Core | Active Record |
| Acceso nativo | `JdbcTemplate` | `DB::select(...)` | `connection.cursor()` | ADO.NET / Dapper | `ActiveRecord::Base.connection` |
| Vista | Thymeleaf | Blade (o componentes Livewire) | Plantillas de Django | Razor (`.cshtml`) | ERB |
| Validación | `@Valid` + Bean Validation | `$request->validate([...])` o Form Request | Formularios (`forms.Form`) | Data annotations + `ModelState` | `validates` en el modelo |
| Transacción | `@Transactional` | `DB::transaction(fn () => ...)` | `transaction.atomic()` | `BeginTransaction()` | `ActiveRecord::Base.transaction do` |
| Esquema de la BD | `ddl-auto` / Flyway | Migraciones | Migraciones | Migraciones | Migraciones |
| Proyecto nuevo | Spring Initializr | `laravel new` | `django-admin startproject` | `dotnet new mvc` | `rails new` |

!!! tip "El DAO existe en todos"
    En BomStart el DAO es explícito para que veas la diferencia entre JDBC y ORM. En Laravel, Django o Rails el modelo del ORM suele hacer de DAO; cuando la lógica crece, se agregan "servicios" o "repositorios", igual que en Spring.

### 2.3 Frameworks frente a stacks

Un **stack** es el conjunto de tecnologías que se usan juntas de punta a punta. Algunos ejemplos:

**Tabla 3. Stacks web frecuentes**

| Stack | Componentes | Estilo de aplicación |
|---|---|---|
| Spring Boot + Thymeleaf + Bootstrap (BomStart) | Java, plantillas en el servidor, framework CSS | MVC renderizado en el servidor |
| TALL | Tailwind CSS, Alpine.js, Laravel, Livewire | MVC con componentes reactivos sin escribir una API |
| LAMP | Linux, Apache, MySQL, PHP | Clásico de servidor |
| MERN / MEAN | MongoDB, Express, React o Angular, Node.js | API en el servidor + aplicación de una sola página (SPA) |
| Django + HTMX | Python, plantillas, peticiones parciales | Servidor con partes dinámicas sin SPA |

En MVC de servidor (lo que hiciste) el HTML se arma en el servidor. En una SPA, el servidor solo entrega datos (JSON) y el navegador arma la página: eso lo verás en cursos posteriores (LP2 y Distribuidas).

### 2.4 Cómo elegir un framework

**Tabla 4. Criterios para elegir**

| Criterio | Preguntas |
|---|---|
| Lenguaje y equipo | ¿Qué lenguaje domina el equipo? ¿Quién mantendrá el sistema? |
| Ecosistema | ¿Tiene librerías para lo que necesito (seguridad, reportes, pagos)? |
| Comunidad y documentación | ¿Hay documentación oficial clara y respuestas a los problemas comunes? |
| Empleabilidad local | ¿Qué piden las empresas de la región? |
| Despliegue y costo | ¿Dónde y con cuánto se puede publicar? |
| Tipo de proyecto | ¿Un sistema administrativo, una API, una aplicación en tiempo real? |

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** comparar la arquitectura MVC de BomStart con otros frameworks y, según la ruta que elija el docente, reproducir el CRUD de productos en otro framework (ruta A) o profundizar en Spring Boot (ruta B) (Producto de la sesión en 1.4).

**Propósito de la actividad:** que el estudiante reconozca las mismas responsabilidades en tecnologías distintas y transfiera lo aprendido.

**Orientaciones metodológicas:** todos hacen el paso 3.1. Luego el docente desarrolla una sola ruta con el aula.

**Actividades para realizar:**

- **3.1** Construir el cuadro comparativo.
- **3.2** Ruta A: el CRUD de productos en el framework elegido.
- **3.3** Ruta B: profundizar en Spring Boot.

### 3.1 Construir el cuadro comparativo

Con el laboratorio interactivo (sección 2), completa para BomStart y al menos dos frameworks más: dónde se declaran las rutas, cómo se llama el controlador del listado, cómo se define el modelo, cómo se valida un campo obligatorio, cómo se hace una transacción y qué plantilla genera el HTML. Señala en cada fila qué **responsabilidad** es la misma.

**Producto del paso:** cuadro comparativo de tres frameworks.

### 3.2 Ruta A: el CRUD de productos en el framework elegido

El docente elige el framework y guía la instalación. La meta es la misma en cualquiera: el CRUD de `productos` de BomStart (listar, registrar, editar, eliminar), sobre la **misma** base de datos MySQL, con validación en el servidor. El orden sugerido es el mismo que seguiste en Spring Boot:

1. **Crear el proyecto** y configurar la conexión a MySQL.
2. **Modelo y esquema**: el modelo del ORM y, si el framework usa migraciones, la migración de la tabla (o apuntar a la tabla existente).
3. **Rutas y controlador**: las rutas del CRUD y el controlador con listar, formulario nuevo, guardar, editar y eliminar (eliminar con `POST`/`DELETE`, nunca con un enlace `GET`).
4. **Vistas**: listado y formulario con el layout del framework.
5. **Validación**: las mismas reglas de S8 (código con patrón, nombre obligatorio, precio mínimo, stock no negativo) y el código único.
6. **Comparar**: cuenta archivos y líneas frente a la versión Spring Boot y anota qué decidió el framework por ti.

Como referencia, así se ve la validación y el guardado en Laravel con un controlador clásico (en TALL stack, la misma lógica va en un componente Livewire):

```php title="app/Http/Controllers/ProductoController.php (Laravel, referencia)"
public function store(Request $request)
{
    $datos = $request->validate([
        'codigo' => ['required', 'regex:/^[A-Za-z]{3}-\d{3}$/', 'unique:productos,codigo'],
        'nombre' => ['required', 'min:3', 'max:60'],
        'precio' => ['required', 'numeric', 'min:0.10'],
        'stock'  => ['required', 'integer', 'min:0'],
        'categoria_id' => ['required', 'exists:categorias,id'],
    ]);
    $datos['codigo'] = strtoupper($datos['codigo']);
    Producto::create($datos);
    return redirect()->route('productos.index')->with('exito', 'Producto registrado: ' . $datos['nombre']);
}
```

Fíjate: `validate` hace lo de `@Valid`, `unique` y `exists` hacen lo que en BomStart hacía el servicio, `redirect()->with()` es el patrón PRG con mensaje flash. Las responsabilidades son las mismas.

**Producto del paso:** CRUD de productos en el framework elegido, con validación y PRG.

### 3.3 Ruta B: profundizar en Spring Boot

El docente elige una mejora y la aplica sobre BomStart. Algunas opciones:

**Tabla 5. Mejoras sugeridas para la ruta B**

| Mejora | Qué aprende el aula |
|---|---|
| Paginación y ordenamiento del listado (`Pageable`, `Page<Producto>`) | Consultas paginadas en JPA (`findAll(Pageable)`) y en JDBC (`LIMIT ? OFFSET ?`). |
| Búsqueda por texto en productos (`?q=arroz`) | Consultas parametrizadas con `LIKE`, sin inyección SQL, en ambas implementaciones. |
| Exportar el reporte de ventas a CSV | Una respuesta que no es HTML (`text/csv`) desde un controlador. |
| Migraciones con Flyway en lugar de `ddl-auto=create` | Versionar el esquema de la base de datos como se hace en producción. |
| Perfil `prod` con variables de entorno | Configuración segura de la conexión sin contraseñas en el código. |

**Producto del paso:** una mejora aplicada a BomStart en las dos implementaciones del DAO cuando corresponda.

**Evidencia de aprendizaje:** cuadro comparativo de tres frameworks y, según la ruta, el CRUD en otro framework o una mejora de Spring Boot (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Completa el cuadro comparativo con tu entidad principal: cómo se vería tu CRUD en dos frameworks distintos de Spring Boot.
2. **Ruta A:** reproduce el CRUD de tu entidad principal en el framework trabajado en clase, con validación y PRG. **Ruta B:** aplica a tu proyecto la mejora trabajada en clase.
3. Escribe una recomendación justificada: qué framework usarías para tu proyecto si lo empezaras hoy y por qué (criterios de la Tabla 4).
4. Recorre el laboratorio interactivo S11 y resuelve su mini-quiz.

### 4.2 Propósito

Que identifiques la arquitectura MVC por encima de la tecnología y puedas justificar la elección de un framework.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S11_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** el cuadro comparativo y las capturas de la ruta trabajada, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué te resultó igual y qué te resultó distinto entre Spring Boot y el otro framework?
¿Qué framework elegirías para tu proyecto y con qué criterios?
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
- El cuadro comparativo cubre tres frameworks y las seis piezas (rutas, controlador, modelo y ORM, vista, validación, transacción).
- Ruta A: el CRUD funciona en el otro framework con validación y PRG. Ruta B: la mejora funciona en el proyecto.
- La recomendación de framework está justificada con criterios.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Señala en el otro framework (o en tu mejora) dónde está el controlador, el modelo y la vista.
2. ¿Qué hace en ese framework lo que en Spring hace `@Valid`? ¿Y `@Transactional`?
3. ¿Qué es "convención sobre configuración"? Da un ejemplo.
4. ¿Qué diferencia hay entre un framework y un stack?
5. ¿Qué diferencia hay entre una aplicación MVC de servidor y una SPA?

### 4.6 Rúbrica de evaluación

**Tabla 6. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Identificación de las capas MVC en otros frameworks | 30 | Cuadro de tres frameworks completo y correcto, con las responsabilidades comunes señaladas. | Cuadro completo con imprecisiones menores. | Cuadro de dos frameworks o incompleto. | Sin cuadro o con errores de concepto. | |
| 2. Desarrollo de la ruta trabajada* | 35 | Ruta A: CRUD completo con validación y PRG. Ruta B: mejora completa en ambas implementaciones cuando corresponde. | Funciona con un detalle faltante. | Funciona parcialmente. | No funciona. | |
| 3. Criterio para elegir un framework* | 15 | Recomendación justificada con tres o más criterios aplicados a su proyecto. | Justificada con dos criterios. | Opinión con un criterio. | Sin justificación. | |
| 4. Comprensión* | 20 | Explica qué cambia y qué se mantiene con ejemplos propios y responde las preguntas de defensa. | Explicación con imprecisiones. | Explicación superficial. | Confunde conceptos. | |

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

**Resumen breve:** rutas, controlador, modelo con ORM, vista, validación y transacción existen en todos los frameworks MVC. Si entiendes las responsabilidades, cambiar de tecnología es aprender nombres nuevos.

**Dinámica participativa:** el docente muestra una línea de código de cualquiera de los cinco frameworks (`Route::resource`, `transaction.atomic()`, `validates :nombre, presence: true`, `[HttpPost]`, `@Transactional`) y el aula dice a qué capa pertenece y cuál es su equivalente en Spring Boot.

**Metacognición:** ¿qué parte de lo aprendido en la unidad te costaría más llevar a otro framework?

**Proyección:** en S12 demuestras la unidad: un CRUD de una tabla asignada en 3 horas con Spring Boot (y con el framework de esta sesión, si el docente trabajó la ruta A), más la sustentación del producto de la unidad.

## Bibliografía

- Richards, M., & Ford, N. (2025). *Fundamentals of software architecture: A modern engineering approach* (2.ª ed.). O'Reilly Media.
- Stauffer, M. (2023). *Laravel: Up & running. A framework for building modern PHP apps* (3.ª ed.). O'Reilly Media.
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- Django Software Foundation. (s. f.). *Django documentation*. https://docs.djangoproject.com/
- Laravel. (s. f.). *Laravel documentation*. https://laravel.com/docs
- Microsoft. (s. f.). *Overview of ASP.NET Core MVC*. https://learn.microsoft.com/aspnet/core/mvc/overview
- Rails. (s. f.). *Ruby on Rails guides*. https://guides.rubyonrails.org/
