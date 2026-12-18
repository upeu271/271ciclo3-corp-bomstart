# S6 - Frameworks, Bootstrap y arquitectura Web MVC con Spring Boot

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S6](../interactivo/s06/index.html){ .md-button .md-button--primary target=_blank } [📦 Código de ejemplo BomStart Spring](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring){ .md-button target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

En la Unidad 1 escribiste a mano cada regla de CSS, repetiste la cabecera en cada página y guardaste los datos en el navegador. Funcionó, pero no escala: un sistema real tiene decenas de pantallas, varios usuarios al mismo tiempo y una base de datos compartida. Los **frameworks** existen para no resolver otra vez lo que ya está resuelto: la rejilla responsive, el enrutamiento de peticiones, la conexión a la base de datos, las plantillas. Hoy conoces el mapa de frameworks, rehaces la landing con Bootstrap en minutos y levantas BomStart en Spring Boot, leyendo los productos desde MySQL.

### 1.2 Índice

1. Frameworks y librerías: CSS, frontend y backend.
2. Bootstrap: rejilla, componentes y utilidades.
3. Spring Boot y la arquitectura Web MVC por capas.
4. Acceso a datos con el patrón DAO: JDBC y ORM.
5. Configuración por ambientes.
6. Vistas con Thymeleaf y plantillas reutilizables.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Distinguir** los frameworks de CSS, frontend y backend, **crear** un proyecto Web MVC con Spring Boot, **verificar** su conexión a la base de datos y **presentar** en una vista con Bootstrap el listado de una entidad obtenido desde la base de datos.

### 1.4 Producto de sesión

Proyecto `u2-bomstart-spring` (Spring Boot 4.1, Java 17, Maven) con perfiles `dev` (MySQL de Laragon) y `demo` (H2); entidad `Producto` con JPA y Lombok; `ProductoDao` con dos implementaciones, `ProductoDaoJdbc` (`JdbcTemplate`) y `ProductoDaoJpa` (Spring Data JPA); servicio, `HomeController` con la ruta de verificación `/estado`, `ProductoController` con `GET /productos`; vistas Thymeleaf con fragmentos reutilizables y Bootstrap 5: la landing (`/`) y el listado (`/productos`).

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Instalar IntelliJ IDEA (licencia educativa), JDK 17 y Laragon. Repasar la landing nativa de la Unidad 1 y las capas de POO. | Presentaciones *Frameworks CSS* y *Patrón de diseño MVC*; *Guía Spring Boot* (aula virtual); laboratorio interactivo S6, secciones 1 a 3. |
| Clase presencial | Exposición dialogada sobre el mapa de frameworks; el docente rehace la landing con Bootstrap y luego crea BomStart en Spring Boot paso a paso; cada estudiante replica con la entidad principal de su proyecto. | Pasos 3.1 a 3.7 de esta guía; laboratorio interactivo S6, secciones 4 a 6. |
| Evaluación formativa | Revisión de `/estado` y `/productos` funcionando con datos de MySQL, con las dos implementaciones del DAO. La evidencia se completa fuera del aula. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el sistema que nadie quería mantener

Una distribuidora (caso hipotético) tenía un sistema web hecho sin framework por un practicante: cada página abría su propia conexión a la base de datos, armaba el SQL pegando textos y mezclaba HTML, SQL y reglas de negocio en el mismo archivo. Cuando el practicante se fue, nadie se atrevió a tocarlo: cambiar el cálculo del IGV obligaba a revisar 40 archivos y un error de comillas en un formulario permitió que alguien borrara la tabla de clientes. La empresa pagó para rehacerlo con un framework y una arquitectura por capas.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En POO separaste tu programa en clases de modelo, de lógica y de interfaz. ¿Qué ganaste con esa separación?

**Comprensión**

1. ¿Qué problemas del caso resolvería separar el sistema en capas (vista, controlador, servicio, acceso a datos)?
2. ¿Qué cosas repetitivas de una aplicación web debería resolver un framework para que el equipo se concentre en el negocio?

### 1.7 Ubicación en el curso

- Unidad: U2 - Desarrollo de Aplicaciones Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes.
- Avance del producto en esta sesión: proyecto Spring Boot conectado a MySQL con el primer listado de la entidad principal.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S6: Proyecto MVC y primer listado"] --> B["S7: CRUD con DAO"] --> C["S8: Validación y errores"] --> D["S9: Objetos relacionados"] --> E["S10: Cabecera–detalle y reportes"] --> F["S11: Otros frameworks MVC"] --> G["S12: Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Arquitectura Web MVC por capas de BomStart**

```mermaid
flowchart TB
    N["Navegador"] -->|"GET /productos"| C["ProductoController<br/>(@Controller)"]
    C --> S["ProductoService<br/>(@Service: reglas)"]
    S --> D{{"ProductoDao<br/>(interfaz)"}}
    D -->|"bomstart.persistencia=jdbc"| J["ProductoDaoJdbc<br/>JdbcTemplate + SQL"]
    D -->|"bomstart.persistencia=jpa"| O["ProductoDaoJpa<br/>Spring Data JPA"]
    O --> H["Hibernate (ORM)"]
    J --> DB[("MySQL · productos")]
    H --> DB
    C -->|"Model + 'productos/listar'"| V["Thymeleaf + Bootstrap<br/>(vista)"]
    V -->|"HTML"| N
```

Lectura del diagrama: el controlador recibe la petición y delega en el servicio; el servicio aplica las reglas y pide los datos al DAO, sin saber cómo se obtienen. El DAO tiene dos implementaciones: una con JDBC, donde escribimos el SQL, y otra con un ORM, donde Hibernate lo genera. Con los datos, el controlador elige la vista; Thymeleaf la arma con Bootstrap y devuelve HTML.

### 2.2 Frameworks y librerías: CSS, frontend y backend

Una **librería** es código que tú llamas cuando lo necesitas. Un **framework** es una estructura que llama a tu código: define dónde va cada cosa y cuándo se ejecuta (*inversión de control*). Con una librería, tú tienes el control del flujo; con un framework, te adaptas a sus reglas a cambio de no reinventar lo común.

**Tabla 2. Tipos de frameworks en el desarrollo web**

| Tipo | Qué resuelve | Dónde corre | Ejemplos | En la carrera |
|---|---|---|---|---|
| CSS | Rejilla responsive, componentes visuales, utilidades de espaciado y color. | Navegador | Bootstrap, Tailwind CSS, Bulma | Bootstrap con Spring Boot (LP1). |
| Frontend (JavaScript) | Interfaces que se actualizan sin recargar; componentes y estado en el navegador. | Navegador | React, Angular, Vue | Angular (LP2). |
| Backend | Rutas, controladores, acceso a datos, seguridad, plantillas del servidor. | Servidor | Spring Boot (Java), Laravel (PHP), Django (Python), Express (Node.js) | Spring Boot (LP1); otros, a elección del docente (S11). |
| *Full stack* | Combina varios para un flujo completo. | Ambos | TALL: Tailwind + Alpine.js + Laravel + Livewire | Otros stacks, a elección del docente (S11). |

*Nota.* Adaptado de la presentación *Frameworks CSS* y de la infografía *Planos y gobernanza* del material del curso.

En el proyecto, BomStart usa **Bootstrap** (CSS) para la interfaz y **Spring Boot** (backend) para todo lo demás; no usa un framework de frontend, porque el servidor arma el HTML con Thymeleaf (monolito MVC).

### 2.3 Bootstrap: rejilla, componentes y utilidades

**Bootstrap 5** es un framework CSS: trae ya escrito lo que en la Unidad 1 hiciste a mano. Se usa con **clases** en el HTML, sin escribir CSS.

**Tabla 3. De CSS nativo (U1) a Bootstrap**

| En la Unidad 1 escribiste | En Bootstrap usas |
|---|---|
| `display: grid` + media queries para 1, 2 y 4 columnas | `row` + `col-12 col-md-6 col-lg-3` |
| `display: flex; justify-content: space-between` | `d-flex justify-content-between` |
| `padding`, `margin` en `rem` | `p-3`, `mt-4`, `gap-2` |
| Menú hamburguesa con `menu.js` | Componente `navbar` + `navbar-toggler` (su JavaScript ya viene) |
| `<dialog>` + CSS | Componente `modal` |
| Estilos de tabla con `:nth-child` y `:hover` | `table table-hover table-striped` |

La **rejilla** divide cada fila en 12 columnas y sus clases se leen "desde este ancho en adelante", igual que tus media queries `min-width`: es mobile first.

**Tabla 4. Puntos de quiebre de Bootstrap**

| Prefijo | Ancho mínimo | Dispositivo típico |
|---|---:|---|
| (ninguno) | 0 px | Celular |
| `sm` | 576 px | Celular horizontal |
| `md` | 768 px | Tablet |
| `lg` | 992 px | Laptop |
| `xl` | 1200 px | Escritorio |
| `xxl` | 1400 px | Pantalla grande |

Lo propio de la marca (colores, animaciones) va en un CSS propio cargado **después** de Bootstrap; nunca se modifica el archivo de Bootstrap.

### 2.4 Spring Boot y la arquitectura Web MVC por capas

**Spring Boot** es un framework backend para Java. Arranca con un servidor web embebido (Tomcat), se configura casi solo a partir de las dependencias que agregas (*autoconfiguración*) y crea e inyecta los objetos que tu aplicación necesita (*inversión de control* e *inyección de dependencias*): tú declaras que `ProductoController` necesita un `ProductoService` y Spring se lo entrega en el constructor.

La aplicación se organiza en **capas**; cada una tiene una sola responsabilidad.

**Tabla 5. Capas de BomStart**

| Capa (paquete) | Anotación | Responsabilidad | No debe |
|---|---|---|---|
| Controlador (`controller`) | `@Controller` | Recibir la petición, elegir la vista y pasarle datos en el `Model`. | Escribir SQL ni reglas de negocio. |
| Servicio (`services`) | `@Service` | Reglas de negocio y transacciones. | Conocer HTTP ni el HTML. |
| Acceso a datos (`dao`, `repository`) | `@Repository` | Leer y guardar en la base de datos. | Tener reglas de negocio. |
| Modelo (`models`) | `@Entity` | Representar los datos del dominio. | Conocer la vista. |
| Vista (`templates`) | — | Mostrar los datos con Thymeleaf y Bootstrap. | Consultar la base de datos. |

**MVC** (Modelo-Vista-Controlador) es el patrón de la capa de presentación: el controlador recibe, el modelo transporta los datos, la vista los muestra. Las capas de servicio y acceso a datos completan la arquitectura por capas.

### 2.5 Acceso a datos con el patrón DAO: JDBC y ORM

Un **DAO** (*Data Access Object*) es una interfaz que define **qué** operaciones de datos existen (`listar`, `contar`, más adelante `guardar`, `eliminar`), separadas de **cómo** se hacen. El servicio solo conoce la interfaz, así que se puede cambiar la tecnología sin tocar el resto.

BomStart tiene dos implementaciones del mismo DAO:

**Tabla 6. JDBC y ORM en BomStart**

| | JDBC (`ProductoDaoJdbc`) | ORM (`ProductoDaoJpa`) |
|---|---|---|
| Qué es | API estándar de Java para enviar SQL a la base de datos. `JdbcTemplate` de Spring quita el código repetitivo (abrir, cerrar, excepciones). | *Object-Relational Mapping*: mapea clases a tablas. JPA es la especificación, Hibernate la implementación y Spring Data genera los repositorios. |
| SQL | Lo escribes tú: `SELECT ... FROM productos ORDER BY nombre`. | Lo genera Hibernate: `findAll(Sort.by("nombre"))`, `countByStockLessThan(5)`. |
| Convertir filas en objetos | Manual, con un `RowMapper`. | Automático, con las anotaciones de la entidad (`@Entity`, `@Column`). |
| Ventaja | Control total del SQL y del rendimiento; ves exactamente qué se ejecuta. | Mucho menos código; cambios de tabla en un solo lugar. |
| Cuidado | Más código; usar siempre parámetros `?`, nunca concatenar texto (inyección SQL). | Hay que entender qué SQL genera (`show-sql`) para no hacer consultas de más. |

```java
// JDBC: el SQL es tuyo; el ? se envía aparte (sin inyección SQL)
jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE stock < ?", Long.class, limite);

// ORM: Spring Data arma el mismo SQL a partir del nombre del método
long countByStockLessThan(Integer limite);
```

En el proyecto, la línea `bomstart.persistencia=jdbc` o `=jpa` de `application.properties` decide qué implementación se usa (`@ConditionalOnProperty`). Las pruebas `ProductoDaoJdbcTests` y `ProductoDaoJpaTests` comprueban que ambas devuelven lo mismo.

### 2.6 Configuración por ambientes

Una aplicación corre en varios **ambientes**: el equipo del desarrollador, el laboratorio, el servidor de producción. Cada uno tiene su propia base de datos y sus credenciales. Spring Boot lo resuelve con **perfiles**: `application.properties` guarda lo común y `application-<perfil>.properties` lo propio de cada ambiente.

**Tabla 7. Perfiles de BomStart**

| Archivo | Contenido |
|---|---|
| `application.properties` | Perfil activo, implementación del DAO, opciones de JPA y Thymeleaf. |
| `application-dev.properties` | MySQL de Laragon: `jdbc:mysql://localhost:3306/bomstart`, usuario `root`. |
| `application-demo.properties` | H2 en memoria: no requiere instalar nada; los datos se pierden al detener. |

Las credenciales reales de producción nunca se suben al repositorio.

### 2.7 Vistas con Thymeleaf y plantillas reutilizables

**Thymeleaf** es el motor de plantillas del servidor: toma un HTML con atributos `th:*`, lo combina con los datos del `Model` y envía HTML normal al navegador. Es una *plantilla natural*: el archivo se puede abrir directamente en el navegador y se ve con datos de ejemplo.

**Tabla 8. Atributos de Thymeleaf usados en S6**

| Atributo | Qué hace | Ejemplo |
|---|---|---|
| `th:text` | Reemplaza el texto (escapado, seguro). | `<td th:text="${p.nombre}">Arroz</td>` |
| `th:each` | Repite el elemento por cada elemento de una lista. | `<tr th:each="p : ${productos}">` |
| `th:if` / `th:unless` | Muestra u oculta según una condición. | `<span th:if="${p.activo}">Activo</span>` |
| `th:classappend` | Agrega una clase según una condición. | `th:classappend="${p.stockBajo} ? 'text-danger'"` |
| `th:href`, `th:src` | Arma URL dentro de la aplicación. | `th:href="@{/productos}"` |
| `th:fragment` / `th:replace` | Define e inserta plantillas reutilizables. | `<nav th:replace="~{fragments/layout :: navbar('productos')}">` |

En el proyecto, `templates/fragments/layout.html` define la cabecera del documento, la barra de navegación y el pie **una sola vez**: es la plantilla reutilizable que en la Unidad 1 tuviste que copiar en cada página.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** rehacer la landing con Bootstrap y crear el proyecto Spring Boot de BomStart con arquitectura por capas, DAO con JDBC y ORM, verificación de la conexión y primer listado (Producto de la sesión en 1.4).

**Propósito de la actividad:** pasar de una página estática a una aplicación MVC conectada a la base de datos, con una estructura que soportará el CRUD de las siguientes sesiones.

**Orientaciones metodológicas:** el docente construye BomStart en vivo y verifica cada paso en el navegador; cada estudiante replica con la entidad principal de su proyecto integrador (la misma de BD1). Un commit por paso.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Rehacer la landing con Bootstrap.
- **3.3** Crear el proyecto con Spring Initializr.
- **3.4** Configurar los ambientes y la base de datos.
- **3.5** Crear el modelo, el repositorio y el DAO con JDBC y ORM.
- **3.6** Crear el servicio y los controladores.
- **3.7** Crear las vistas con Thymeleaf, fragmentos y Bootstrap.

### 3.1 Verificar el punto de partida

Comprueba que tienes IntelliJ IDEA, JDK 17 o superior y Laragon con MySQL encendido. En HeidiSQL (Laragon → Base de datos), crea la base vacía:

```sql
CREATE DATABASE bomstart CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**Producto del paso:** herramientas listas y base de datos `bomstart` creada.

### 3.2 Rehacer la landing con Bootstrap

Toma la landing nativa de la Unidad 1 y rehazla con clases de Bootstrap. Enlaza Bootstrap y Bootstrap Icons en el `<head>` y el JavaScript antes de cerrar el `<body>`:

```html
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
...
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
```

El hero, con texto e imagen en dos columnas desde `lg`:

```html
<section class="hero text-white py-5">
  <div class="container">
    <div class="row align-items-center g-4">
      <div class="col-lg-6">
        <h1 class="display-5 fw-bold">Tu bodega ordenada</h1>
        <p class="lead">Registra productos y controla el stock desde el celular.</p>
        <div class="d-flex flex-wrap gap-2">
          <a class="btn btn-warning btn-lg" href="#">Ver productos</a>
          <a class="btn btn-outline-light btn-lg" href="#como-funciona">¿Cómo funciona?</a>
        </div>
      </div>
      <div class="col-lg-6 text-center">
        <img class="img-fluid" src="img/hero.svg" alt="Ilustración de una bodega">
      </div>
    </div>
  </div>
</section>
```

Compara el tamaño de tu `app.css` de la Unidad 1 con el que necesitas ahora (solo colores de marca y animaciones). Este HTML será la vista `index.html` en el paso 3.7.

**Producto del paso:** landing con Bootstrap, responsive en 375, 768 y 1280 px.

### 3.3 Crear el proyecto con Spring Initializr

En IntelliJ IDEA: **File → New → Project → Spring Boot** (o en `https://start.spring.io`):

**Tabla 9. Datos del proyecto**

| Campo | Valor |
|---|---|
| Project / Language | Maven / Java |
| Spring Boot | La versión estable que ofrezca (4.1.x) |
| Group / Artifact | `com.upeu` / `bomstart` (usa el nombre de tu proyecto) |
| Packaging / Java | Jar / 17 |
| Dependencias | Spring Web, Thymeleaf, Spring Data JPA, JDBC API, MySQL Driver, H2 Database, Validation, Lombok, Spring Boot DevTools |

Al abrir el proyecto, crea los paquetes `models`, `dao`, `repository`, `services` y `controller` dentro de `com.upeu.bomstart`.

**Error frecuente:** la aplicación no arranca y dice `Failed to configure a DataSource: 'url' attribute is not specified`. Agregaste el driver de MySQL pero todavía no configuraste la conexión: es el paso 3.4.

**Producto del paso:** proyecto creado, con las dependencias descargadas y los paquetes de cada capa.

### 3.4 Configurar los ambientes y la base de datos

`application.properties` (común):

```properties
spring.application.name=bomstart
spring.profiles.active=dev
bomstart.persistencia=jpa

spring.jpa.hibernate.ddl-auto=create
spring.jpa.defer-datasource-initialization=true
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.hbm2ddl.charset_name=UTF-8
spring.thymeleaf.cache=false
```

`application-dev.properties` (MySQL de Laragon):

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bomstart?serverTimezone=America/Lima
spring.datasource.username=root
spring.datasource.password=
```

`application-demo.properties` (H2 en memoria, para el laboratorio o las pruebas):

```properties
spring.datasource.url=jdbc:h2:mem:bomstart;MODE=MySQL;DATABASE_TO_LOWER=TRUE
spring.datasource.username=sa
spring.datasource.password=
```

Con `ddl-auto=create`, Hibernate borra y crea las tablas en cada arranque y luego ejecuta `src/main/resources/import.sql` con los datos de prueba (los mismos de `data/productos.json` de la Unidad 1).

**Producto del paso:** configuración por ambientes y `import.sql` con al menos ocho registros.

### 3.5 Crear el modelo, el repositorio y el DAO con JDBC y ORM

1. **Modelo** (`models/Producto.java`): la entidad de POO, ahora mapeada a la tabla.

    ```java
    @Entity
    @Table(name = "productos")
    @Getter @Setter @NoArgsConstructor
    public class Producto {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(nullable = false, unique = true, length = 7)
        private String codigo;
        @Column(nullable = false, length = 60)
        private String nombre;
        private String descripcion;
        @Column(nullable = false, precision = 10, scale = 2)
        private BigDecimal precio;
        @Column(nullable = false)
        private Integer stock;
        @Column(nullable = false)
        private Boolean activo = true;
        private LocalDate creado;

        public boolean isStockBajo() { return stock != null && stock < 5; }
    }
    ```

2. **Repositorio de Spring Data** (`repository/ProductoRepository.java`):

    ```java
    public interface ProductoRepository extends JpaRepository<Producto, Long> {
        long countByStockLessThan(Integer limite);
        long countByActivoTrue();
    }
    ```

3. **Contrato del DAO** (`dao/ProductoDao.java`):

    ```java
    public interface ProductoDao {
        List<Producto> listar();
        long contar();
        long contarActivos();
        long contarStockBajo(int limite);
    }
    ```

4. **DAO con ORM** (`dao/ProductoDaoJpa.java`), la implementación por defecto:

    ```java
    @Repository
    @ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jpa", matchIfMissing = true)
    public class ProductoDaoJpa implements ProductoDao {
        private final ProductoRepository repositorio;
        public ProductoDaoJpa(ProductoRepository repositorio) { this.repositorio = repositorio; }

        public List<Producto> listar() { return repositorio.findAll(Sort.by("nombre")); }
        public long contarStockBajo(int limite) { return repositorio.countByStockLessThan(limite); }
        // contar() y contarActivos() igual, con count() y countByActivoTrue()
    }
    ```

5. **DAO con JDBC** (`dao/ProductoDaoJdbc.java`): el SQL lo escribes tú y un `RowMapper` convierte cada fila en un `Producto`.

    ```java
    @Repository
    @ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jdbc")
    public class ProductoDaoJdbc implements ProductoDao {
        private static final RowMapper<Producto> MAPEADOR = (fila, n) -> {
            Producto p = new Producto();
            p.setId(fila.getLong("id"));
            p.setCodigo(fila.getString("codigo"));
            p.setNombre(fila.getString("nombre"));
            p.setPrecio(fila.getBigDecimal("precio"));
            p.setStock(fila.getInt("stock"));
            p.setActivo(fila.getBoolean("activo"));
            // descripcion y creado igual
            return p;
        };
        private final JdbcTemplate jdbc;
        public ProductoDaoJdbc(JdbcTemplate jdbc) { this.jdbc = jdbc; }

        public List<Producto> listar() {
            return jdbc.query("SELECT id, codigo, nombre, descripcion, precio, stock, activo, creado "
                    + "FROM productos ORDER BY nombre", MAPEADOR);
        }
        public long contarStockBajo(int limite) {
            return jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE stock < ?", Long.class, limite);
        }
        // contar() y contarActivos() con SELECT COUNT(*)
    }
    ```

El código completo está en la carpeta [`dao`](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring/src/main/java/com/upeu/bomstart/dao) del ejemplo.

**Error frecuente:** `No qualifying bean of type 'ProductoDao' available` o `expected single matching bean but found 2`. La propiedad `bomstart.persistencia` no coincide con ninguna implementación, o falta `@ConditionalOnProperty` en una de ellas: debe quedar activa exactamente una.

**Producto del paso:** entidad, repositorio y DAO con sus dos implementaciones.

### 3.6 Crear el servicio y los controladores

1. **Servicio** (`services/ProductoService.java` y `ProductoServiceImpl.java`): depende del DAO, no del repositorio.

    ```java
    @Service
    @Transactional(readOnly = true)
    public class ProductoServiceImpl implements ProductoService {
        private static final int STOCK_MINIMO = 5;
        private final ProductoDao dao;
        public ProductoServiceImpl(ProductoDao dao) { this.dao = dao; }

        public List<Producto> listar() { return dao.listar(); }
        public long contarStockBajo() { return dao.contarStockBajo(STOCK_MINIMO); }
        // contar() y contarActivos() delegan en el DAO
    }
    ```

2. **Controlador de verificación** (`controller/HomeController.java`): antes de hacer vistas, comprueba que la aplicación llega a la base de datos.

    ```java
    @GetMapping("/estado")
    @ResponseBody
    public String estado() {
        return "OK: BomStart conectado a la base de datos. Productos registrados: " + servicio.contar();
    }
    ```

3. **Controlador de productos** (`controller/ProductoController.java`):

    ```java
    @Controller
    @RequestMapping("/productos")
    public class ProductoController {
        private final ProductoService servicio;
        public ProductoController(ProductoService servicio) { this.servicio = servicio; }

        @GetMapping
        public String listar(Model model) {
            model.addAttribute("productos", servicio.listar());
            model.addAttribute("stockBajo", servicio.contarStockBajo());
            return "productos/listar";   // templates/productos/listar.html
        }
    }
    ```

Ejecuta `BomstartApplication` y abre `http://localhost:8080/estado`. Luego cambia a `bomstart.persistencia=jdbc`, reinicia y vuelve a abrirlo: el resultado debe ser el mismo. Compara en la consola el SQL que genera Hibernate con el que escribiste.

**Error frecuente:** `Communications link failure`. MySQL no está encendido en Laragon o la base `bomstart` no existe.

**Producto del paso:** `/estado` responde con la cantidad de productos, con JPA y con JDBC.

### 3.7 Crear las vistas con Thymeleaf, fragmentos y Bootstrap

1. **Plantillas reutilizables** (`templates/fragments/layout.html`): define `head(titulo)`, `navbar(activo)`, `footer` y `scripts` con `th:fragment`. Por ejemplo, la barra de navegación:

    ```html
    <nav th:fragment="navbar(activo)" class="navbar navbar-expand-lg navbar-dark bg-bom">
      <div class="container">
        <a class="navbar-brand fw-bold" th:href="@{/}"><i class="bi bi-shop"></i> BomStart</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menu"
                aria-controls="menu" aria-expanded="false" aria-label="Abrir menú">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="menu">
          <ul class="navbar-nav ms-auto">
            <li class="nav-item"><a class="nav-link" th:classappend="${activo == 'inicio'} ? 'active'" th:href="@{/}">Inicio</a></li>
            <li class="nav-item"><a class="nav-link" th:classappend="${activo == 'productos'} ? 'active'" th:href="@{/productos}">Productos</a></li>
          </ul>
        </div>
      </div>
    </nav>
    ```

2. **Landing** (`templates/index.html`): el HTML del paso 3.2, usando los fragmentos y mostrando los indicadores que envía `HomeController`:

    ```html
    <head th:replace="~{fragments/layout :: head('Inicio')}"></head>
    <body>
    <nav th:replace="~{fragments/layout :: navbar('inicio')}"></nav>
    ...
    <p class="display-6 fw-bold" th:text="${totalProductos}">8</p>
    ```

3. **Listado** (`templates/productos/listar.html`):

    ```html
    <tr th:each="p : ${productos}" th:classappend="${!p.activo} ? 'table-secondary'">
      <td><code th:text="${p.codigo}">ABR-001</code></td>
      <td th:text="${p.nombre}">Arroz superior 5 kg</td>
      <td class="text-end text-nowrap"
          th:text="'S/ ' + ${#numbers.formatDecimal(p.precio, 1, 'COMMA', 2, 'POINT')}">S/ 24.90</td>
      <td class="text-end" th:classappend="${p.stockBajo} ? 'text-danger fw-bold'" th:text="${p.stock}">18</td>
      <td>
        <span th:if="${p.activo}" class="badge text-bg-success">Activo</span>
        <span th:unless="${p.activo}" class="badge text-bg-secondary">Inactivo</span>
      </td>
      <td th:text="${#temporals.format(p.creado, 'dd/MM/yyyy')}">01/03/2027</td>
    </tr>
    <tr th:if="${#lists.isEmpty(productos)}">
      <td colspan="6" class="text-center">No hay productos registrados.</td>
    </tr>
    ```

4. Copia tu `app.css` de marca a `static/css/` y la ilustración a `static/img/`.

Abre `http://localhost:8080/` y `http://localhost:8080/productos` y verifícalos en 375 y 1280 px.

**Error frecuente:** `TemplateInputException: Error resolving template [productos/listar]`. El nombre que devuelve el controlador no coincide con la ruta del archivo dentro de `templates/` (mayúsculas, carpeta o extensión).

**Producto del paso:** landing y listado servidos por Spring Boot, con datos de MySQL, fragmentos reutilizables y Bootstrap.

**Evidencia de aprendizaje:** proyecto Web MVC conectado a la base de datos que presenta el listado de una entidad, con DAO en JDBC y ORM (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Lleva la arquitectura a tu proyecto integrador.

1. Crea el proyecto Spring Boot de tu proyecto integrador con la entidad principal de tu dominio (la misma tabla que diseñaste en BD1) y su `import.sql` con al menos diez registros.
2. Implementa su DAO con las dos versiones (JDBC y ORM) y demuestra que `/estado` y el listado dan lo mismo con ambas.
3. Agrega al DAO un método propio del dominio (por ejemplo, contar los registros que cumplen una condición) en las dos implementaciones, y muéstralo en la vista.
4. Pasa tu landing de la Unidad 1 a Bootstrap como `index.html`, con los fragmentos `head`, `navbar` y `footer`.
5. Documenta el flujo de una petición `GET` de tu listado con un diagrama Mermaid como la Figura 2.
6. Recorre el laboratorio interactivo S6 y resuelve su mini-quiz.

### 4.2 Propósito

Que tu proyecto integrador tenga desde hoy la arquitectura por capas sobre la que construirás el CRUD, las validaciones, las relaciones y los reportes de la unidad.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S06_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
Compara el SQL que escribiste en el DAO JDBC con el que generó Hibernate en la consola.
¿Cuándo preferirías JDBC y cuándo un ORM en tu proyecto integrador? ¿Por qué el servicio no debe saberlo?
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
- El proyecto arranca con el perfil `dev` y se conecta a MySQL; `/estado` responde con la cantidad de registros.
- El DAO tiene una interfaz y dos implementaciones (JDBC y ORM) seleccionables por propiedad, y ambas devuelven lo mismo (capturas de las dos).
- El listado se genera con `th:each` desde la base de datos, con Bootstrap y los fragmentos reutilizables.
- La landing está hecha con Bootstrap y se ve bien en 375 y 1280 px.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Qué diferencia hay entre un framework de CSS, uno de frontend y uno de backend? Da un ejemplo de cada uno.
2. Sigue el recorrido de `GET /productos` por las capas de tu proyecto: ¿qué clase interviene en cada paso?
3. ¿Qué cambia y qué no cuando pasas de `bomstart.persistencia=jpa` a `jdbc`?
4. ¿Por qué el `?` del SQL en JDBC protege contra la inyección SQL?

### 4.6 Rúbrica de evaluación

**Tabla 10. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Proyecto MVC por capas y configuración por ambientes* | 25 | Paquetes por capa, perfiles `dev` y `demo`, conexión verificada con `/estado`. | Estructura correcta con un detalle de configuración. | Capas mezcladas o sin perfiles. | El proyecto no arranca. | |
| 2. DAO con JDBC y ORM* | 30 | Interfaz y dos implementaciones seleccionables por propiedad, con el mismo resultado; SQL con parámetros. | Dos implementaciones con un detalle (p. ej. un método solo en una). | Solo una implementación o SQL concatenado. | Acceso a datos en el controlador. | |
| 3. Listado con Thymeleaf, fragmentos y Bootstrap* | 25 | Listado con `th:each`, condicionales y formatos; fragmentos reutilizables; responsive. | Listado correcto sin fragmentos o con detalles de diseño. | Listado con datos fijos o sin Bootstrap. | Sin vista. | |
| 4. Comprensión de frameworks y arquitectura* | 20 | Distingue tipos de frameworks, explica el flujo por capas y JDBC vs ORM con ejemplos propios. | Explicación correcta con imprecisiones menores. | Explicación superficial. | Confunde los conceptos centrales. | |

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

**Resumen breve:** un framework resuelve lo repetitivo para que te concentres en el negocio: Bootstrap la interfaz, Spring Boot el servidor. BomStart ya es una aplicación MVC por capas que lee productos de MySQL con un DAO que puede usar JDBC u ORM sin que el resto lo note.

**Dinámica participativa:** el docente nombra una tecnología (Tailwind, Angular, Laravel, Hibernate, JdbcTemplate, Thymeleaf, React...) y el aula la ubica en la capa o el tipo de framework que corresponde.

**Metacognición:** ¿qué capa de tu proyecto podrías explicar ya sin mirar el código y cuál todavía no?

**Proyección:** en S7 completas el CRUD de la entidad principal: formularios con Thymeleaf, `@PostMapping`, y los métodos `guardar`, `buscarPorId` y `eliminar` del DAO en sus dos versiones.

## Bibliografía

- Richards, M., & Ford, N. (2025). *Fundamentals of software architecture: A modern engineering approach* (2.ª ed.). O'Reilly Media.
- Reddy, K. S. P., & Upadhyayula, S. (2022). *Beginning Spring Boot 3: Build dynamic cloud-native Java applications and microservices* (2.ª ed.). Apress. https://doi.org/10.1007/978-1-4842-8792-7
- Tudose, C. (2023). *Java persistence with Spring Data and Hibernate*. Manning.
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- Álvarez Caules, C. (2024). *Arquitectura Java sólida y patrones*. Arquitectura Java.
- Bootstrap Team. (s. f.). *Bootstrap 5.3 documentation*. https://getbootstrap.com/docs/5.3/
- Spring. (s. f.). *Spring Boot reference documentation*. https://docs.spring.io/spring-boot/
- Spring. (s. f.). *Spring Data JPA reference documentation*. https://docs.spring.io/spring-data/jpa/reference/
- Thymeleaf. (s. f.). *Tutorial: Using Thymeleaf*. https://www.thymeleaf.org/doc/tutorials/3.1/usingthymeleaf.html
