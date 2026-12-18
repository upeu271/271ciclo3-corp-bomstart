# S9 - Gestión de objetos relacionados en aplicaciones MVC

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S9](../interactivo/s09/index.html){ .md-button .md-button--primary target=_blank } [📦 Código de ejemplo BomStart Spring](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring){ .md-button target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Hasta ahora cada producto vivía solo. En un sistema real los objetos se relacionan: un producto pertenece a una **categoría**, una venta tiene detalles, un detalle apunta a un producto. Hoy incorporas el objeto de clasificación de BomStart, lo asocias con el producto (muchos productos, una categoría), lo eliges con un `select` en el formulario, navegas de la categoría a sus productos y proteges la relación: no se guarda un producto sin categoría ni se elimina una categoría que todavía tiene productos. Como siempre, el DAO de cada objeto tiene su versión JDBC y su versión ORM.

### 1.2 Índice

1. La asociación muchos a uno en tablas y en objetos.
2. `@ManyToOne` y `@JoinColumn` (ORM) frente a `JOIN` y `RowMapper` (JDBC).
3. Elegir el objeto relacionado en el formulario.
4. Navegación entre objetos.
5. Reglas de asociación.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** un módulo MVC que registre, consulte y presente objetos relacionados, **asociando** la entidad principal con un objeto de clasificación mediante el DAO (JDBC y ORM), **seleccionándolo** en formularios y **validando** las reglas de asociación.

### 1.4 Producto de sesión

Módulo de categorías de BomStart: entidad `Categoria`; asociación `Producto → Categoria` con `@ManyToOne` y llave foránea `categoria_id`; `CategoriaDao` con `CategoriaDaoJdbc` y `CategoriaDaoJpa`; `ProductoDaoJdbc` con `JOIN`; `CategoriaService` con nombre único y "no eliminar si tiene productos"; CRUD de categorías con tarjetas responsive; `select` de categoría en el formulario de productos; filtro `/productos?categoria=id`; modal de eliminación como fragmento reutilizable; pruebas de contrato de la asociación.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Repasar el modelo de BD1: relación uno a muchos y llave foránea. Tener S8 funcionando. | Laboratorio interactivo S9, secciones 1 y 2. |
| Clase presencial | El docente agrega `Categoria` capa por capa y la conecta con `Producto`; cada estudiante replica con el objeto de clasificación de su proyecto. | Pasos 3.1 a 3.6 de esta guía; laboratorio interactivo S9, secciones 3 a 5. |
| Evaluación formativa | Demostración: registrar un producto eligiendo la categoría, filtrar por categoría e intentar eliminar una categoría con productos. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la categoría que dejó huérfanos

En un minimarket (caso hipotético), el administrador eliminó la categoría "Bebidas" para "ordenar el catálogo". La tabla no tenía llave foránea y la aplicación no revisaba nada: 40 productos quedaron apuntando a una categoría que ya no existía. El listado empezó a fallar con `NullPointerException` al mostrar el nombre de la categoría, y el reporte de ventas por categoría dejó de cuadrar con la caja.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En BD1, ¿qué es una llave foránea y qué impide?

**Comprensión**

1. ¿En qué capa debería estar la regla "no eliminar una categoría con productos"? ¿Basta con la llave foránea?
2. Al registrar un producto, ¿qué debería enviar el formulario: el nombre de la categoría o su id?

### 1.7 Ubicación en el curso

- Unidad: U2 - Desarrollo de Aplicaciones Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes.
- Avance del producto en esta sesión: **objetos relacionados** y sus reglas de asociación.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S6: Proyecto MVC y primer listado"] --> B["S7: CRUD con DAO"] --> C["S8: Validación y errores"] --> D["S9: Objetos relacionados"] --> E["S10: Cabecera–detalle y reportes"] --> F["S11: Otros frameworks MVC"] --> G["S12: Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C done;
    class D today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. La asociación en la base de datos y en los objetos**

```mermaid
erDiagram
    CATEGORIAS ||--o{ PRODUCTOS : "clasifica"
    CATEGORIAS {
        bigint id PK
        varchar nombre UK
        varchar descripcion
    }
    PRODUCTOS {
        bigint id PK
        varchar codigo UK
        varchar nombre
        decimal precio
        int stock
        bigint categoria_id FK
    }
```

Lectura del diagrama: una categoría clasifica cero o muchos productos; cada producto tiene exactamente una categoría. En la tabla eso es la columna `categoria_id`; en Java, el producto tiene un **objeto** `Categoria`, no un número: `producto.getCategoria().getNombre()`.

### 2.2 Muchos a uno con ORM y con JDBC

**Tabla 2. La misma asociación en las dos implementaciones del DAO**

| Necesidad | ORM (JPA) | JDBC |
|---|---|---|
| Declarar la relación | `@ManyToOne(optional = false)` y `@JoinColumn(name = "categoria_id")` en `Producto`. | La columna `categoria_id` en el `INSERT` y el `UPDATE`. |
| Leer el producto con su categoría | Automático: `@ManyToOne` carga la categoría (por defecto, junto con el producto). | `JOIN categorias c ON c.id = p.categoria_id` y el `RowMapper` arma el objeto `Categoria`. |
| Productos de una categoría | `findByCategoriaIdOrderByNombre(id)` (consulta derivada que navega la relación). | `... WHERE p.categoria_id = ? ORDER BY p.nombre`. |
| Contar productos de una categoría | `countByCategoriaId(id)`. | `SELECT COUNT(*) FROM productos WHERE categoria_id = ?`. |

!!! tip "Alias en el JOIN"
    Las dos tablas tienen columnas `id` y `nombre`. En el `SELECT` del DAO JDBC, `c.id AS categoria_id` y `c.nombre AS categoria_nombre` evitan que el `RowMapper` lea la columna equivocada.

### 2.3 Elegir el objeto relacionado en el formulario

El formulario no envía un objeto: envía **el id** de la categoría. Con `name="categoria.id"`, Spring crea `producto.categoria` y le pone ese id (enlace de propiedades anidadas). El servicio reemplaza esa categoría "vacía" por la completa, leída del DAO, y de paso verifica que exista. El `select` se llena con una lista que el controlador pone en el `Model` con un método `@ModelAttribute("categorias")`, que Spring ejecuta antes de cada método del controlador.

### 2.4 Navegación entre objetos

Desde una categoría se llega a sus productos con un enlace `GET /productos?categoria=2`. Como es un `GET`, el filtro queda en la URL: se puede recargar, guardar en favoritos o compartir. En sentido contrario, cada fila del listado de productos muestra su categoría como un enlace al mismo filtro.

### 2.5 Reglas de asociación

**Tabla 3. Reglas de la asociación Producto–Categoría**

| Regla | Dónde se revisa | Qué ve el usuario |
|---|---|---|
| Todo producto tiene categoría | `@NotNull` en `Producto` y el servicio (id vacío) | "Elige una categoría." junto al `select`. |
| La categoría elegida existe | Servicio (`categoriaDao.buscarPorId`) | "La categoría elegida ya no existe." |
| El nombre de categoría es único (sin importar mayúsculas) | Servicio (`existeNombre` con `LOWER` o `IgnoreCase`) | "Ya existe la categoría Bebidas." |
| No se elimina una categoría con productos | Servicio (`contarPorCategoria`) y llave foránea | "No se puede eliminar Abarrotes: tiene 3 productos." |

La llave foránea en la base de datos es la última defensa; la regla en el servicio da el mensaje claro.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** incorporar `Categoria` a BomStart, asociarla con `Producto` y proteger la asociación (Producto de la sesión en 1.4).

**Propósito de la actividad:** que el estudiante relacione dos objetos en todas las capas, con las dos implementaciones del DAO.

**Orientaciones metodológicas:** el docente construye `Categoria` como un CRUD más (repaso de S7 y S8) y dedica el tiempo a la asociación. Un commit por paso.

**Actividades para realizar:**

- **3.1** Crear la entidad `Categoria` y asociarla.
- **3.2** Crear el DAO de categorías (JDBC y JPA).
- **3.3** Leer el producto con su categoría.
- **3.4** Aplicar las reglas en los servicios.
- **3.5** Construir las vistas.
- **3.6** Probar la asociación.

### 3.1 Crear la entidad `Categoria` y asociarla

```java title="models/Categoria.java"
@Entity
@Table(name = "categorias")
@Getter @Setter @NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 40, message = "El nombre debe tener entre 3 y 40 caracteres.")
    @Column(nullable = false, unique = true, length = 40)
    private String nombre;

    @Size(max = 150, message = "La descripción admite hasta 150 caracteres.")
    @Column(length = 150)
    private String descripcion;

    public Categoria(Long id) { this.id = id; }
}
```

En `Producto`, el lado "muchos" de la relación:

```java title="models/Producto.java"
@NotNull(message = "Elige una categoría.")
@ManyToOne(optional = false)
@JoinColumn(name = "categoria_id", nullable = false)
private Categoria categoria;
```

En `import.sql`, primero las categorías y luego los productos con su `categoria_id`. Hibernate crea la llave foránea al generar las tablas.

**Producto del paso:** tablas `categorias` y `productos` relacionadas por `categoria_id`.

### 3.2 Crear el DAO de categorías (JDBC y JPA)

`CategoriaDao` tiene el mismo estilo que `ProductoDao`: `listar`, `buscarPorId`, `existeNombre`, `guardar`, `eliminar`. La versión JPA usa un repositorio con consultas derivadas sin distinguir mayúsculas:

```java title="repository/CategoriaRepository.java"
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
```

La versión JDBC escribe el mismo criterio con `LOWER`:

```java title="dao/CategoriaDaoJdbc.java"
Long total = (excluirId == null)
        ? jdbc.queryForObject("SELECT COUNT(*) FROM categorias WHERE LOWER(nombre) = LOWER(?)", Long.class, nombre)
        : jdbc.queryForObject("SELECT COUNT(*) FROM categorias WHERE LOWER(nombre) = LOWER(?) AND id <> ?", Long.class, nombre, excluirId);
```

**Producto del paso:** `CategoriaDaoJdbc` y `CategoriaDaoJpa`, elegidos con la misma propiedad `bomstart.persistencia`.

### 3.3 Leer el producto con su categoría

En JPA no hay nada que hacer: `@ManyToOne` trae la categoría. En JDBC, el `SELECT` pasa a ser un `JOIN` y el `RowMapper` arma los dos objetos:

```java title="dao/ProductoDaoJdbc.java"
private static final String SELECT = """
        SELECT p.id, p.codigo, p.nombre, p.descripcion, p.precio, p.stock, p.activo, p.creado,
               c.id AS categoria_id, c.nombre AS categoria_nombre
          FROM productos p
          JOIN categorias c ON c.id = p.categoria_id
        """;

// en el RowMapper, después de llenar el producto:
Categoria c = new Categoria(fila.getLong("categoria_id"));
c.setNombre(fila.getString("categoria_nombre"));
p.setCategoria(c);
```

Agrega `categoria_id` al `INSERT` (`usingColumns`) y al `UPDATE`, y los métodos nuevos del contrato: `listarPorCategoria(id)` y `contarPorCategoria(id)`.

**Producto del paso:** las dos implementaciones devuelven productos con su categoría.

### 3.4 Aplicar las reglas en los servicios

En `ProductoServiceImpl`, antes de guardar:

```java title="services/ProductoServiceImpl.java"
private Categoria categoriaValida(Categoria elegida) {
    if (elegida == null || elegida.getId() == null) {
        throw new ReglaNegocioException("categoria", "Elige una categoría.");
    }
    return categoriaDao.buscarPorId(elegida.getId())
            .orElseThrow(() -> new ReglaNegocioException("categoria", "La categoría elegida ya no existe."));
}
```

En `CategoriaServiceImpl`, la regla de asociación al eliminar:

```java title="services/CategoriaServiceImpl.java"
@Transactional
public void eliminar(Long id) {
    Categoria c = buscar(id);
    long enUso = productoDao.contarPorCategoria(id);
    if (enUso > 0) {
        throw new ReglaNegocioException("No se puede eliminar " + c.getNombre() + ": tiene " + enUso
                + (enUso == 1 ? " producto" : " productos") + ". Muévelos a otra categoría primero.");
    }
    dao.eliminar(id);
}
```

**Producto del paso:** la asociación no se puede romper desde la aplicación.

### 3.5 Construir las vistas

1. **Controlador de productos**: el método `@ModelAttribute("categorias")` pone la lista en el `Model`; `listar` recibe `@RequestParam(required = false) Long categoria` para filtrar; `nuevo` crea el producto con `new Categoria()` para el `select`.
2. **Formulario de productos**: el `select` envía `categoria.id` y marca la categoría actual.

    ```html title="templates/productos/formulario.html"
    <select id="categoria" name="categoria.id" class="form-select"
            th:classappend="${#fields.hasErrors('categoria')} ? 'is-invalid'">
      <option value="">Elige una categoría…</option>
      <option th:each="c : ${categorias}" th:value="${c.id}" th:text="${c.nombre}"
              th:selected="${producto.categoria != null and producto.categoria.id == c.id}">Abarrotes</option>
    </select>
    <div class="invalid-feedback" th:errors="*{categoria}">Elige una categoría.</div>
    ```

3. **Listado de productos**: columna de categoría como enlace (`@{/productos(categoria=${p.categoria.id})}`) y un filtro `GET` con `select`.
4. **Categorías**: tarjetas responsive (`col-12 col-md-6 col-lg-4`) con el número de productos de cada una y el enlace a ellos.
5. **Modal de eliminación**: ahora lo usan dos pantallas, así que pasa a ser un fragmento del layout que recibe el nombre de la entidad: `th:replace="~{fragments/layout :: modalEliminar('categoría')}"`.

**Producto del paso:** navegar de categorías a productos y de productos a su categoría.

### 3.6 Probar la asociación

Las pruebas de contrato crecen: cada producto trae su categoría, el servicio carga la categoría completa al guardar, rechaza un producto sin categoría o con una inexistente, no elimina una categoría con productos (sí la vacía) y el nombre es único sin importar mayúsculas. Deben pasar con `jdbc` y con `jpa`.

**Producto del paso:** pruebas de contrato que cubren la asociación.

**Evidencia de aprendizaje:** módulo de categorías con DAO JDBC y JPA, asociación con productos, selección en el formulario, navegación y reglas de asociación probadas (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Incorpora a tu proyecto el objeto de clasificación de tu dominio (categoría, tipo, área, marca...) con su CRUD, DAO JDBC y JPA, y validaciones.
2. Asócialo con la entidad principal (`@ManyToOne` y llave foránea) y elígelo con un `select` en el formulario.
3. Muestra la relación en los dos sentidos: el objeto relacionado en el listado principal y, desde cada objeto de clasificación, el enlace a sus registros.
4. Implementa al menos dos reglas de asociación con mensajes claros.
5. Agrega pruebas de contrato de la asociación.
6. Recorre el laboratorio interactivo S9 y resuelve su mini-quiz.

### 4.2 Propósito

Que tu sistema relacione objetos como lo hace el modelo de datos de BD1, sin que la aplicación pueda romper esas relaciones.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S09_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué pasaría en tu sistema si se pudiera eliminar el objeto de clasificación en uso?
¿Qué diferencia encontraste entre leer la relación con JDBC (JOIN) y con JPA (@ManyToOne)?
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
- El objeto de clasificación tiene CRUD, DAO JDBC y JPA y validaciones.
- La entidad principal se asocia con `@ManyToOne` y llave foránea; el formulario usa un `select`.
- El listado muestra el objeto relacionado y se puede filtrar por él.
- Al menos dos reglas de asociación con mensajes claros (captura de una categoría en uso que no se puede eliminar).
- Las pruebas de contrato de la asociación pasan con `jdbc` y con `jpa`.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Qué envía el `select` del formulario y cómo llega a ser un objeto `Categoria`?
2. ¿Para qué sirven los alias en el `JOIN` del DAO JDBC?
3. ¿Qué hace un método con `@ModelAttribute` en el controlador?
4. ¿Por qué la regla de eliminación va en el servicio si la base de datos ya tiene llave foránea?
5. ¿Por qué el filtro por categoría usa `GET`?

### 4.6 Rúbrica de evaluación

**Tabla 4. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Objeto relacionado y asociación | 30 | CRUD del objeto de clasificación y asociación muchos a uno en JDBC y JPA, con llave foránea. | Asociación correcta en una implementación con detalles en la otra. | Asociación solo en JPA o sin llave foránea. | Sin asociación real (se guarda texto). | |
| 2. Selección y presentación de datos relacionados | 25 | `select` en el formulario, relación visible en los dos sentidos y filtro por GET. | Selección y presentación con un detalle faltante. | Solo se muestra el id de la relación. | No se puede elegir el objeto relacionado. | |
| 3. Reglas de asociación | 25 | Dos o más reglas en el servicio con mensajes claros. | Una regla clara. | Reglas solo en la base de datos (error técnico). | Sin reglas. | |
| 4. Pruebas y comprensión* | 20 | Pruebas de contrato de la asociación en ambas implementaciones; explica el flujo con ejemplos propios. | Pruebas en una implementación o explicación con imprecisiones. | Pruebas mínimas o explicación superficial. | Sin pruebas; confunde conceptos. | |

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

**Resumen breve:** en la tabla, la relación es una llave foránea; en Java, un objeto dentro de otro. El formulario envía el id, el servicio carga el objeto y protege la relación, y el DAO la lee con `JOIN` o con `@ManyToOne`.

**Dinámica participativa:** el docente propone pares de objetos de los proyectos del aula (alumno–carrera, cita–médico, pedido–cliente) y el aula decide cuál es el lado "muchos", dónde va la llave foránea y qué regla de asociación protege la relación.

**Metacognición:** ¿qué objeto de tu dominio tiene más relaciones y cuál de ellas es la más delicada?

**Proyección:** en S10 BomStart registra su operación más importante: la **venta**, con una cabecera y varias líneas de detalle, que se guardan todas o ninguna.

## Bibliografía

- Richards, M., & Ford, N. (2025). *Fundamentals of software architecture: A modern engineering approach* (2.ª ed.). O'Reilly Media.
- Tudose, C. (2023). *Java persistence with Spring Data and Hibernate*. Manning.
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- Jakarta EE. (s. f.). *Jakarta Persistence: Entity relationships*. https://jakarta.ee/specifications/persistence/
- Spring. (s. f.). *Spring Data JPA: Query methods. Property expressions*. https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
