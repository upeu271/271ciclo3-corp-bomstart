# S13 - Autenticación, autorización y gestión de sesiones

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S13](../interactivo/s13/index.html){ .md-button .md-button--primary target=_blank } [📦 Código de ejemplo BomStart Spring](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring){ .md-button target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Hasta ahora, cualquiera que abría BomStart podía cambiar precios, borrar categorías y ver cuánto vende la tienda. Hoy el sistema empieza a saber **quién** lo usa (autenticación) y **qué** puede hacer cada uno (autorización). Agregas Spring Security, guardas a los usuarios con su contraseña convertida en **hash BCrypt**, creas la página de inicio de sesión, proteges las rutas por **rol** (ADMIN y VENDEDOR), muestras el menú según los permisos y registras cada venta a nombre de quien inició sesión. Con esto comienza la Unidad 3: el sistema web MVC empresarial.

### 1.2 Índice

1. Autenticación, autorización y sesión.
2. Contraseñas: por qué se guarda un hash y no el texto.
3. Spring Security: una cadena de filtros.
4. Reglas por ruta y por rol.
5. Navegación según permisos, CSRF e interceptores.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** la autenticación con usuarios almacenados mediante el DAO y contraseñas con hash, la **autorización** por roles sobre las rutas del sistema y la **gestión de sesiones** (inicio, cierre y expiración), **mostrando** a cada usuario solo la navegación que le corresponde.

### 1.4 Producto de sesión

Seguridad de BomStart: entidad `Usuario` con `Rol` (ADMIN, VENDEDOR) y `UsuarioDao` con `UsuarioDaoJdbc` y `UsuarioDaoJpa`; contraseñas con `BCryptPasswordEncoder`; `UsuarioDetailsServiceImpl`; `SeguridadConfig` con la cadena de filtros (rutas públicas, rutas por rol, login propio, logout por `POST`, página 403, sesión que expira); `UsuarioActualAdvice` para la navegación según permisos; `RegistroAccesosInterceptor`; módulo `/usuarios` (solo ADMIN); la venta se registra a nombre del usuario que inició sesión.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Repasar en S1 los códigos HTTP 401, 403 y 302 y qué es una cookie. Tener la Unidad 2 funcionando. | Laboratorio interactivo S13, secciones 1 y 2. |
| Clase presencial | El docente agrega Spring Security paso a paso y prueba cada regla con dos usuarios; cada estudiante replica en el proyecto del equipo con sus propios roles. | Pasos 3.1 a 3.7 de esta guía; laboratorio interactivo S13, secciones 3 y 4. |
| Evaluación formativa | Demostración con dos usuarios de distinto rol: rutas permitidas, rutas denegadas, cierre y expiración de sesión. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la contraseña en la tabla

En una pequeña empresa (caso hipotético), el sistema guardaba las contraseñas tal cual en la tabla `usuarios`. Un practicante exportó la base de datos para hacer pruebas en su laptop y la laptop se perdió. Muchos empleados usaban la misma contraseña en su correo personal y en su banca por internet. En un día, el problema dejó de ser del sistema de la tienda y pasó a ser de todas esas personas. Si la columna hubiera tenido hashes BCrypt, la base de datos perdida no habría revelado ninguna contraseña.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. ¿Qué diferencia hay entre los códigos HTTP 401 y 403?

**Comprensión**

1. ¿Por qué no basta con ocultar el botón "Eliminar" para que un vendedor no elimine productos?
2. ¿Por qué un hash no se puede "desencriptar"?

### 1.7 Ubicación en el curso

- Unidad: U3 - Proyecto Integrador Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Sistema Web MVC Empresarial con consultas, reportes, control de acceso, módulos integrados, pruebas y sustentación técnica.
- Avance del producto en esta sesión: control de acceso (autenticación, autorización por roles y sesiones).

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["U2: Aplicación Web MVC con DAO,<br/>cabecera–detalle y reportes"] --> B["S13: Autenticación, autorización y sesiones"] --> C["S14: Integración, pruebas y refinamiento"] --> D["S15: Evaluación U3"] --> E["S16: Continuación de la evaluación"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A done;
    class B today;
```

## 2. Explica

Tiempo: 30 min.

### 2.1 Tres palabras que no son lo mismo

**Tabla 2. Autenticación, autorización y sesión**

| Concepto | Pregunta que responde | En BomStart | Si falla |
|---|---|---|---|
| Autenticación | ¿Quién eres? | Usuario y contraseña en `/login`. | Vuelve a `/login?error`. |
| Autorización | ¿Qué puedes hacer? | Reglas por ruta y rol en `SeguridadConfig`. | 403: página "No tienes permiso". |
| Sesión | ¿Cómo te recuerdo entre peticiones? | Cookie `JSESSIONID` que apunta a la sesión en el servidor. | Expira tras 15 min sin actividad: `/login?expirada`. |

HTTP no tiene memoria: cada petición llega sola. Después de un inicio de sesión correcto, el servidor crea una **sesión**, guarda en ella quién eres y le entrega al navegador una cookie con su identificador. En cada petición siguiente, el navegador envía esa cookie y el servidor sabe quién es.

### 2.2 Contraseñas: se guarda un hash

Un **hash** es una función de un solo sentido: de `admin123` se obtiene `$2a$10$jXqd...`, pero del hash no se puede volver a la contraseña. Para iniciar sesión, el servidor calcula el hash de lo que escribiste y lo compara con el guardado.

**BCrypt** agrega dos defensas: una **sal** aleatoria (dos usuarios con la misma contraseña tienen hashes distintos) y un **costo** (el `10` de `$2a$10$`) que lo hace deliberadamente lento, para que probar millones de contraseñas tome demasiado tiempo.

```text
$2a$10$jXqdSdWk0WM8WMhVlBLj8.Bx3tD5qH99lce9cl7URbVbj2zbZcUqS
 │   │  └─ sal (22 caracteres) ─┘└──── hash (31 caracteres) ────┘
 │   └─ costo: 2^10 rondas
 └─ versión del algoritmo
```

### 2.3 Spring Security: una cadena de filtros

**Figura 2. El camino de una petición con Spring Security**

```mermaid
sequenceDiagram
    autonumber
    actor V as Vendedor
    participant F as Filtros de Spring Security
    participant I as RegistroAccesosInterceptor
    participant C as ProductoController
    V->>F: GET /productos/1/editar (cookie JSESSIONID)
    F->>F: ¿Hay sesión? Sí: vendedor, ROLE_VENDEDOR
    F->>F: Regla: /productos/** exige ROLE_ADMIN
    F-->>V: 403 → /acceso-denegado
    Note over C: El controlador nunca se ejecuta
    V->>F: GET /ventas/nueva
    F->>I: ROLE_VENDEDOR puede /ventas/**
    I->>C: preHandle (registra la hora)
    C-->>V: ventas/formulario.html
```

Los **filtros** de Spring Security se ejecutan antes que cualquier controlador: si la regla no se cumple, la petición se corta ahí. El **interceptor** de Spring MVC se ejecuta después, justo antes y después del controlador; en BomStart lo usamos para registrar quién accedió a qué y cuánto tardó.

**Tabla 3. Las reglas de BomStart (se evalúan en orden: la primera que coincide gana)**

| Orden | Rutas | Quién |
|---:|---|---|
| 1 | `/css/**`, `/js/**`, `/img/**`, `/login`, `/estado`, `/error` | Todos (públicas). |
| 2 | `GET /productos`, `GET /categorias` | ADMIN y VENDEDOR. |
| 3 | `/productos/**`, `/categorias/**`, `/reportes/**`, `/usuarios/**` | Solo ADMIN. |
| 4 | `/ventas/**` | ADMIN y VENDEDOR. |
| 5 | Todo lo demás | Cualquiera que haya iniciado sesión. |

!!! warning "Ocultar no es proteger"
    Ocultar el enlace "Reportes" al vendedor mejora la experiencia, pero no lo protege: puede escribir `/reportes/ventas` en la barra de direcciones. La protección real es la regla 3 de la Tabla 3.

### 2.4 CSRF: el token de cada formulario

Con la sesión abierta, otra página maliciosa podría hacer que tu navegador envíe un `POST /productos/1/eliminar` y el servidor lo aceptaría porque la cookie viaja sola. Spring Security lo evita con un **token CSRF**: un valor aleatorio que va oculto en cada formulario y que la otra página no conoce. Thymeleaf lo agrega solo en los formularios con `th:action`; en el modal de eliminar (cuya URL la pone JavaScript) lo agregamos a mano.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** agregar autenticación, autorización por roles y gestión de sesiones a BomStart (Producto de la sesión en 1.4).

**Propósito de la actividad:** que el sistema distinga usuarios y roles, guarde contraseñas de forma segura y proteja cada ruta.

**Orientaciones metodológicas:** prueba cada paso con dos ventanas: una normal (admin) y una de incógnito (vendedor).

**Actividades para realizar:**

- **3.1** Agregar Spring Security.
- **3.2** Modelar los usuarios con su DAO.
- **3.3** Conectar los usuarios con Spring Security.
- **3.4** Declarar las reglas de acceso.
- **3.5** Crear el inicio y el cierre de sesión.
- **3.6** Mostrar la navegación según permisos.
- **3.7** Administrar usuarios y registrar accesos.

### 3.1 Agregar Spring Security

```xml title="pom.xml"
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Reinicia y abre `http://localhost:8080`: **todo** pide iniciar sesión con una página que no diseñaste y un usuario `user` con una contraseña que aparece en la consola. Spring Security protege todo por defecto; ahora le dices qué proteger y cómo.

**Producto del paso:** dependencia agregada y la protección por defecto observada.

### 3.2 Modelar los usuarios con su DAO

```java title="models/Usuario.java (fragmento)"
@Entity @Table(name = "usuarios")
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Pattern(regexp = "^[a-z][a-z0-9._]{3,29}$", message = "De 4 a 30 caracteres: minúsculas, números, punto o guion bajo.")
    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @Column(nullable = false, length = 60)   // hash BCrypt: siempre 60 caracteres
    private String password;

    @Enumerated(EnumType.STRING)             // guarda "ADMIN", no 0
    @Column(nullable = false, length = 15)
    private Rol rol;

    @Column(nullable = false) private Boolean activo = true;
}
```

`UsuarioDao` sigue el patrón de la unidad: `buscarPorUsername`, `existeUsername`, `listar`, `guardar`, con `UsuarioDaoJdbc` y `UsuarioDaoJpa`. Los usuarios de prueba van en `import.sql` con su hash:

```sql title="import.sql"
-- admin / admin123 · vendedor / vendedor123 · lucia / lucia1234 (desactivada)
INSERT INTO usuarios (username, password, nombre, rol, activo)
VALUES ('admin', '$2a$10$jXqdSdWk0WM8WMhVlBLj8.Bx3tD5qH99lce9cl7URbVbj2zbZcUqS', 'Administrador BomStart', 'ADMIN', TRUE);
```

**Producto del paso:** tabla `usuarios` con tres usuarios y DAO en sus dos implementaciones.

### 3.3 Conectar los usuarios con Spring Security

Spring Security no sabe dónde están tus usuarios. Se lo dices con un `UserDetailsService` y le das el algoritmo de hash con un `PasswordEncoder`:

```java title="seguridad/UsuarioDetailsServiceImpl.java"
@Service
public class UsuarioDetailsServiceImpl implements UserDetailsService {
    private final UsuarioDao usuarioDao;
    // constructor...

    @Override
    public UserDetails loadUserByUsername(String username) {
        Usuario u = usuarioDao.buscarPorUsername(username.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("No existe " + username));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())       // el hash guardado
                .roles(u.getRol().name())        // ADMIN → ROLE_ADMIN
                .disabled(!u.getActivo())        // un usuario desactivado no entra
                .build();
    }
}
```

```java title="seguridad/SeguridadConfig.java (fragmento)"
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

Spring Boot detecta los dos beans y los usa al procesar `POST /login`.

**Producto del paso:** inicio de sesión con los usuarios de la tabla.

### 3.4 Declarar las reglas de acceso

```java title="seguridad/SeguridadConfig.java"
@Bean
public SecurityFilterChain cadenaDeFiltros(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(rutas -> rutas
            .requestMatchers("/css/**", "/js/**", "/img/**", "/login", "/estado", "/error").permitAll()
            .requestMatchers(HttpMethod.GET, "/productos", "/categorias").hasAnyRole("ADMIN", "VENDEDOR")
            .requestMatchers("/productos/**", "/categorias/**", "/reportes/**", "/usuarios/**").hasRole("ADMIN")
            .requestMatchers("/ventas/**").hasAnyRole("ADMIN", "VENDEDOR")
            .anyRequest().authenticated())
        .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/", false).failureUrl("/login?error").permitAll())
        .logout(salir -> salir.logoutUrl("/logout").logoutSuccessUrl("/login?salir").permitAll())
        .exceptionHandling(e -> e.accessDeniedPage("/acceso-denegado"))
        .sessionManagement(sesion -> sesion.invalidSessionUrl("/login?expirada"));
    return http.build();
}
```

```properties title="application.properties"
# La sesión expira tras 15 minutos sin actividad
server.servlet.session.timeout=15m
```

Prueba con el vendedor: `/productos` muestra la lista; `/productos/nuevo`, `/reportes/ventas` y `/usuarios` muestran la página 403.

**Producto del paso:** rutas protegidas por rol y página 403.

### 3.5 Crear el inicio y el cierre de sesión

El `POST /login` lo procesa Spring Security. Tu controlador solo muestra la vista:

```java title="controller/LoginController.java"
@GetMapping("/login")
public String login(Authentication auth) {
    if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
        return "redirect:/";   // ya inició sesión
    }
    return "login";
}
```

```html title="templates/login.html (fragmento)"
<div th:if="${param.error}" class="alert alert-danger">Usuario o contraseña incorrectos, o el usuario está desactivado.</div>
<div th:if="${param.expirada}" class="alert alert-warning">Tu sesión expiró por inactividad.</div>
<form th:action="@{/login}" method="post">          <!-- th:action agrega el token CSRF -->
  <input name="username" autocomplete="username" required>
  <input name="password" type="password" autocomplete="current-password" required>
  <button type="submit">Ingresar</button>
</form>
```

El mensaje de error no dice si falló el usuario o la contraseña: así nadie averigua qué usuarios existen. Para salir, el botón está en la barra de navegación y hace `POST /logout` (un `GET` permitiría cerrar la sesión de alguien con un simple enlace).

**Producto del paso:** inicio de sesión, cierre por `POST` y mensajes de error, salida y expiración.

### 3.6 Mostrar la navegación según permisos

Un `@ControllerAdvice` agrega a todas las vistas quién inició sesión y si es ADMIN:

```java title="seguridad/UsuarioActualAdvice.java"
@ControllerAdvice
public class UsuarioActualAdvice {
    @ModelAttribute("usuarioActual")
    public String usuarioActual(Authentication auth) { return auth == null ? null : auth.getName(); }

    @ModelAttribute("esAdmin")
    public boolean esAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
```

```html title="fragments/layout.html (fragmentos)"
<li class="nav-item" th:if="${esAdmin}"><a class="nav-link" th:href="@{/reportes/ventas}">Reportes</a></li>
<form th:if="${usuarioActual}" th:action="@{/logout}" method="post">
  <span th:text="${usuarioActual}">admin</span> <button type="submit">Salir</button>
</form>
<!-- modal de eliminar: su URL la pone JavaScript, así que el token CSRF va a mano -->
<input type="hidden" th:if="${_csrf}" th:name="${_csrf.parameterName}" th:value="${_csrf.token}">
```

En `productos/listar.html` y `categorias/listar.html`, los botones Nuevo, Editar y Eliminar quedan dentro de `th:if="${esAdmin}"`. Y la venta se registra a nombre de quien inició sesión, nunca de un dato del formulario:

```java title="controller/VentaController.java (fragmento)"
public String registrar(@Valid @ModelAttribute("venta") Venta venta, BindingResult resultado,
                        Principal principal, RedirectAttributes flash) {
    venta.setVendedor(principal.getName());
```

**Producto del paso:** menú y botones según el rol; ventas con vendedor real.

### 3.7 Administrar usuarios y registrar accesos

El módulo `/usuarios` (solo ADMIN) lista usuarios, registra nuevos y los activa o desactiva. El servicio convierte la contraseña en hash antes de guardar:

```java title="services/UsuarioServiceImpl.java (fragmento)"
usuario.setPassword(encoder.encode(passwordPlano)); // el texto plano no se guarda nunca
```

El controlador impide la **asignación masiva**: nadie puede enviar `id`, `password` o `activo` desde el formulario.

```java title="controller/UsuarioController.java (fragmento)"
@InitBinder("usuario")
void campos(WebDataBinder binder) {
    binder.setDisallowedFields("id", "password", "activo");
}
```

Finalmente, `RegistroAccesosInterceptor` (registrado en `WebConfig`) escribe en la consola una línea por petición:

```text
[acceso] vendedor POST /ventas/registrar → 302 (48 ms)
[acceso] vendedor GET /acceso-denegado → 200 (6 ms)
```

**Producto del paso:** administración de usuarios y registro de accesos.

**Evidencia de aprendizaje:** BomStart con inicio y cierre de sesión, usuarios con hash BCrypt, rutas protegidas por rol, página 403, navegación según permisos, sesión que expira y ventas a nombre del usuario (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Agrega Spring Security al proyecto del equipo con al menos dos roles propios de tu dominio (por ejemplo, ADMIN y CAJERO, o DOCENTE y ESTUDIANTE).
2. Crea la tabla de usuarios con su DAO (JDBC y JPA) y los usuarios de prueba con hash BCrypt.
3. Declara las reglas de acceso de todas tus rutas y crea la página 403.
4. Muestra el menú y los botones según el rol, y registra las operaciones a nombre del usuario que inició sesión.
5. Prueba y documenta: credenciales válidas e inválidas, usuario desactivado, cierre de sesión, expiración (baja el tiempo a `1m` para probar), una ruta permitida y una denegada por rol.
6. Recorre el laboratorio interactivo S13 y resuelve su mini-quiz.

### 4.2 Propósito

Que tu sistema solo permita a cada usuario lo que le corresponde y que ninguna contraseña quede expuesta en la base de datos.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S13_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** tabla de pruebas de acceso (caso, usuario, ruta, resultado esperado, resultado obtenido) con su captura, y capturas del código, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado (por ejemplo, un 403 inesperado por el orden de las reglas o un formulario sin token CSRF).

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué protegería y qué no protegería ocultar los botones según el rol?
¿Qué pasaría si la base de datos de tu proyecto se filtrara hoy?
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
- Las contraseñas están guardadas como hash BCrypt (captura de la tabla).
- Los usuarios se leen mediante el DAO; funciona con JDBC y con JPA.
- Hay reglas para todas las rutas, una página 403 propia y login propio.
- El cierre de sesión es por `POST` y la sesión expira.
- El menú cambia según el rol y las operaciones se registran con el usuario de la sesión.
- La tabla de pruebas de acceso tiene al menos 8 casos.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Qué diferencia hay entre autenticación y autorización? Muéstralo en tu código.
2. ¿Por qué no se puede obtener la contraseña a partir del hash? ¿Para qué sirve la sal?
3. ¿Qué pasa si pones la regla `anyRequest().authenticated()` antes que las demás?
4. ¿Por qué el cierre de sesión es por `POST`?
5. ¿Qué es el token CSRF y por qué el modal de eliminar lo lleva a mano?
6. ¿Qué diferencia hay entre un filtro de Spring Security y un interceptor?

### 4.6 Rúbrica de evaluación

**Tabla 4. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Autenticación con usuarios y contraseñas con hash | 25 | Usuarios por DAO (JDBC y JPA), hash BCrypt, login propio, mensajes de error, salida y expiración. | Falta un mensaje o una implementación del DAO. | Login por defecto de Spring o usuarios en memoria. | Contraseñas en texto plano o sin login. | |
| 2. Autorización por roles y protección de rutas | 30 | Todas las rutas con regla, dos o más roles, página 403 y operaciones a nombre del usuario. | Alguna ruta sin regla específica. | Solo "con sesión o sin sesión", sin roles. | Rutas sin proteger. | |
| 3. Navegación según permisos y CSRF* | 20 | Menú y botones según el rol; todos los formularios con token CSRF; cierre por `POST`. | Un detalle. | Botones visibles sin permiso o CSRF desactivado. | Sin navegación según permisos. | |
| 4. Pruebas de acceso documentadas* | 15 | Ocho o más casos con resultado esperado y obtenido, incluidas expiración y usuario desactivado. | Cinco a siete casos. | Menos de cinco. | Sin pruebas. | |
| 5. Comprensión | 10 | Responde las preguntas de defensa con su propio código. | Imprecisiones menores. | Respuestas superficiales. | No explica. | |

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

**Resumen breve:** la autenticación dice quién eres, la autorización qué puedes hacer y la sesión lo recuerda entre peticiones. La contraseña se guarda como hash; las reglas viven en la cadena de filtros, no en los botones.

**Dinámica participativa:** el docente inicia sesión como vendedor y escribe rutas en la barra de direcciones; el aula predice si verá la página, el 403 o el login, y por qué.

**Metacognición:** ¿qué ruta de tu proyecto estaba más expuesta antes de hoy?

**Proyección:** en S14 integras los módulos, haces que cada vendedor vea solo sus ventas, escribes pruebas automáticas de acceso con usuarios simulados y registras las incidencias que encuentres.

## Bibliografía

- OWASP Foundation. (2025). *OWASP Top 10:2025*. https://owasp.org/Top10/
- Spilcă, L. (2024). *Spring Security in action* (2.ª ed.). Manning.
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- OWASP Foundation. (s. f.). *Password storage cheat sheet*. https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
- Spring. (s. f.). *Spring Security reference*. https://docs.spring.io/spring-security/reference/
