# S7 - Modelo, DAO y CRUD Web MVC con Spring Boot

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S7](../interactivo/s07/index.html){ .md-button .md-button--primary target=_blank } [📦 Código de ejemplo BomStart Spring](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring){ .md-button target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

En S6 BomStart aprendió a leer: lista los productos desde MySQL con un DAO que puede usar JDBC u ORM. Un sistema de ventas también tiene que registrar, corregir y dar de baja. Hoy completas el **CRUD** (*Create, Read, Update, Delete*) de la entidad principal: el contrato del DAO crece con `buscarPorId`, `guardar`, `eliminar` y `existeCodigo`, cada operación se implementa en JDBC y en JPA, el servicio aplica las primeras reglas de negocio y el controlador conecta formularios Thymeleaf con rutas `GET` y `POST`. Al final, las mismas pruebas automáticas validan las dos implementaciones.

### 1.2 Índice

1. Las operaciones CRUD sobre HTTP.
2. El contrato del DAO y sus dos implementaciones.
3. Reglas de negocio y excepciones en el servicio.
4. Formularios con Thymeleaf: `th:object` y `th:field`.
5. El patrón Post/Redirect/Get y los mensajes flash.
6. Eliminar con seguridad: `POST` y confirmación.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** el CRUD completo de una entidad principal mediante un DAO con dos implementaciones (JDBC y ORM), servicios, controladores, formularios y vistas, **aplicando** reglas de negocio con errores controlados y **verificando** con pruebas automáticas que ambas implementaciones se comportan igual.

### 1.4 Producto de sesión

Módulo de productos de BomStart con: `ProductoDao` ampliado (`buscarPorId`, `existeCodigo`, `guardar`, `eliminar`) en `ProductoDaoJdbc` (`JdbcTemplate`, `SimpleJdbcInsert`) y `ProductoDaoJpa` (`JpaRepository`, consultas derivadas); `ProductoServiceImpl` con normalización, código único y transacciones; excepciones `ReglaNegocioException` y `RecursoNoEncontradoException`; `ProductoController` con las rutas `/productos`, `/nuevo`, `/{id}/editar`, `/guardar` y `/{id}/eliminar`; vista `formulario.html` (registrar y editar), listado con acciones y modal de confirmación, mensajes flash; pruebas de contrato que corren con JDBC y con JPA.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Tener funcionando el proyecto de S6 (listado con JDBC y JPA). Repasar los formularios y la validación de la Unidad 1 (S3 y S4). | *Guía Spring Boot* (aula virtual); laboratorio interactivo S7, secciones 1 y 2. |
| Clase presencial | El docente completa el CRUD de BomStart capa por capa, probando cada operación en el navegador y en las pruebas; cada estudiante replica con la entidad principal de su proyecto. | Pasos 3.1 a 3.7 de esta guía; laboratorio interactivo S7, secciones 3 a 6. |
| Evaluación formativa | Demostración de las cuatro operaciones con `jdbc` y con `jpa`, incluido un código repetido rechazado. La evidencia se completa fuera del aula. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el F5 que duplicó un pedido

En una tienda en línea (caso hipotético), el formulario de registro de productos respondía al `POST` mostrando directamente la página de éxito. Un vendedor, con la conexión lenta, presionó F5 tres veces: el navegador reenvió el formulario y el catálogo terminó con tres productos idénticos. Otro día, un buscador interno siguió los enlaces `eliminar.php?id=...` del panel y borró media tabla, porque eliminar se hacía con un simple `GET`. Ninguno de los dos errores era de la base de datos: eran errores de **diseño del flujo HTTP**.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En la Unidad 1, ¿cómo evitabas que se registraran dos productos con el mismo código en el `localStorage`?

**Comprensión**

1. ¿Qué debería responder el servidor después de guardar para que F5 no vuelva a enviar el formulario?
2. ¿Por qué una operación que cambia datos nunca debería poder ejecutarse con solo abrir un enlace?

### 1.7 Ubicación en el curso

- Unidad: U2 - Desarrollo de Aplicaciones Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes.
- Avance del producto en esta sesión: CRUD completo de la entidad principal con el DAO en sus dos implementaciones.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S6: Proyecto MVC y primer listado"] --> B["S7: CRUD con DAO"] --> C["S8: Validación y errores"] --> D["S9: Objetos relacionados"] --> E["S10: Cabecera–detalle y reportes"] --> F["S11: Otros frameworks MVC"] --> G["S12: Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A done;
    class B today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Registrar un producto: POST, servicio, DAO y redirección**

```mermaid
sequenceDiagram
    autonumber
    participant N as Navegador
    participant C as ProductoController
    participant S as ProductoService
    participant D as ProductoDao (JDBC o JPA)
    participant B as MySQL
    N->>C: GET /productos/nuevo
    C-->>N: formulario.html (Producto vacío)
    N->>C: POST /productos/guardar (codigo, nombre, precio...)
    C->>S: guardar(producto)
    S->>S: normaliza código y valida reglas
    S->>D: existeCodigo("ABR-009", null)
    D->>B: SELECT COUNT(*) ... WHERE codigo = ?
    B-->>D: 0
    S->>D: guardar(producto)
    D->>B: INSERT INTO productos ...
    B-->>D: id = 9
    S-->>C: producto con id
    C-->>N: 302 redirect:/productos + mensaje flash
    N->>C: GET /productos
    C-->>N: listado con "Producto registrado"
```

Lectura del diagrama: el navegador pide el formulario y lo envía con `POST`. El controlador no valida ni guarda: delega en el servicio, que normaliza los datos, aplica las reglas y usa el DAO. Al terminar, el controlador no muestra una página: **redirige** al listado (patrón PRG). El mensaje "Producto registrado" viaja como atributo *flash*, que vive solo hasta la siguiente petición.

### 2.2 Las operaciones CRUD sobre HTTP

Cada operación tiene una ruta, un verbo HTTP y un método en cada capa. Los verbos importan: `GET` solo consulta y se puede repetir sin riesgo; `POST` cambia datos y nunca debe dispararse con un enlace.

**Tabla 2. CRUD de productos en BomStart**

| Operación | Petición | Controlador | Servicio | DAO | SQL (JDBC) |
|---|---|---|---|---|---|
| Listar | `GET /productos` | `listar` | `listar()` | `listar()` | `SELECT ... ORDER BY nombre` |
| Formulario nuevo | `GET /productos/nuevo` | `nuevo` | — | — | — |
| Formulario editar | `GET /productos/{id}/editar` | `editar` | `buscar(id)` | `buscarPorId(id)` | `SELECT ... WHERE id = ?` |
| Registrar | `POST /productos/guardar` (sin `id`) | `guardar` | `guardar(p)` | `existeCodigo`, `guardar` | `INSERT INTO productos ...` |
| Actualizar | `POST /productos/guardar` (con `id`) | `guardar` | `guardar(p)` | `existeCodigo`, `guardar` | `UPDATE productos SET ... WHERE id = ?` |
| Eliminar | `POST /productos/{id}/eliminar` | `eliminar` | `eliminar(id)` | `eliminar(id)` | `DELETE FROM productos WHERE id = ?` |

Un solo formulario sirve para registrar y para editar: si el campo oculto `id` llega vacío es un registro; si trae valor, es una actualización.

### 2.3 El contrato del DAO y sus dos implementaciones

El contrato crece, pero el servicio sigue sin saber quién lo cumple.

**Tabla 3. Las operaciones nuevas en JDBC y en ORM**

| Método del DAO | `ProductoDaoJdbc` (SQL a mano) | `ProductoDaoJpa` (ORM) |
|---|---|---|
| `buscarPorId(id)` | `jdbc.query("... WHERE id = ?", MAPEADOR, id)` y el primero de la lista | `repositorio.findById(id)` |
| `existeCodigo(codigo, excluirId)` | `SELECT COUNT(*) ... WHERE codigo = ? [AND id <> ?]` | `existsByCodigo` / `existsByCodigoAndIdNot` |
| `guardar(p)` | `SimpleJdbcInsert` (INSERT y devuelve el id) o `jdbc.update("UPDATE ...")` | `repositorio.save(p)`: INSERT si `id` es `null`, si no UPDATE |
| `eliminar(id)` | `jdbc.update("DELETE ... WHERE id = ?", id)` | `repositorio.deleteById(id)` |

`Optional<Producto>` obliga a quien llama a pensar en el caso "no existe". `existeCodigo` recibe el id a excluir porque, al editar, el producto puede conservar su propio código sin que cuente como repetido.

### 2.4 Reglas de negocio y excepciones en el servicio

El servicio es el único lugar donde viven las reglas. En S7 son tres: el código se guarda en mayúsculas y sin espacios, no puede repetirse y la fecha de registro la pone el sistema (y no se edita). Cuando una regla se rompe, el servicio lanza una excepción con un mensaje para el usuario:

- `ReglaNegocioException`: el dato no cumple una regla (código repetido). El controlador vuelve al formulario con lo que el usuario escribió.
- `RecursoNoEncontradoException`: se pidió un id que no existe. El controlador redirige al listado con el mensaje.

Las operaciones que escriben llevan `@Transactional`: si algo falla a la mitad, la base de datos vuelve al estado anterior (*rollback*). En S10 esto será clave para la operación cabecera–detalle.

### 2.5 Formularios con Thymeleaf

**Tabla 4. Atributos de Thymeleaf para formularios**

| Atributo | Qué hace | Ejemplo en BomStart |
|---|---|---|
| `th:action="@{...}"` | Arma la URL del formulario respetando el contexto de la aplicación. | `th:action="@{/productos/guardar}"` |
| `th:object="${...}"` | Enlaza el formulario con un objeto del `Model`. | `th:object="${producto}"` |
| `th:field="*{campo}"` | Genera `id`, `name` y `value` a partir del objeto. El `*` se refiere al objeto de `th:object`. | `th:field="*{codigo}"` |
| `th:field` en checkbox | Agrega el campo oculto `_activo`: si no se marca, llega `false`. | `th:field="*{activo}"` |
| `@{/ruta/{id}(id=${p.id})}` | URL con variables de ruta. | `@{/productos/{id}/editar(id=${p.id})}` |
| `th:data-*` | Atributos `data-` para JavaScript. | `th:data-url`, `th:data-nombre` |

Al enviar, Spring hace el camino inverso (*data binding*): cada `name` del formulario se copia al objeto con su `set` (`name="precio"` → `setPrecio(...)`), convirtiendo el texto al tipo de la propiedad (`BigDecimal`, `Integer`, `Boolean`).

### 2.6 El patrón Post/Redirect/Get y los mensajes flash

Después de un `POST` exitoso, el controlador responde `redirect:/productos`. El navegador hace un `GET` nuevo, así F5 solo recarga el listado. Como la redirección es una petición distinta, el mensaje de éxito no puede ir en el `Model`: va en `RedirectAttributes.addFlashAttribute`, que Spring guarda en la sesión solo hasta la siguiente petición. El fragmento `alertas` del layout lo muestra con una alerta de Bootstrap.

Si el `POST` falla por una regla de negocio, no se redirige: el controlador devuelve la vista `productos/formulario` con el objeto y el mensaje en el `Model`, para que el usuario no pierda lo que escribió.

### 2.7 Eliminar con seguridad

Eliminar es irreversible, por eso: va por `POST` (un enlace o un buscador no puede dispararlo), pide confirmación en un modal de Bootstrap y el servicio comprueba que el registro exista. Un solo modal sirve para todas las filas: cada botón trae `data-url` y `data-nombre`, y un pequeño script (`confirmar.js`) los copia al formulario del modal cuando se abre.

**Tabla 5. GET frente a POST**

| | `GET` | `POST` |
|---|---|---|
| Uso | Consultar, mostrar formularios | Crear, modificar, eliminar |
| Datos | En la URL (`?q=arroz`) | En el cuerpo de la petición |
| Repetirlo (F5, enlace, buscador) | Sin efecto en los datos | Repite el cambio: hay que evitarlo con PRG |
| En BomStart | `/productos`, `/nuevo`, `/{id}/editar` | `/guardar`, `/{id}/eliminar` |

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** completar el CRUD de productos de BomStart con el DAO en JDBC y JPA, reglas en el servicio, formulario Thymeleaf, mensajes flash y eliminación con confirmación (Producto de la sesión en 1.4).

**Propósito de la actividad:** construir el ciclo completo de vida de un registro respetando las capas, de modo que cambiar la implementación del DAO no altere nada más.

**Orientaciones metodológicas:** el docente avanza de abajo hacia arriba (DAO → servicio → controlador → vista) y prueba cada capa antes de seguir; cada estudiante replica con la entidad principal de su proyecto. Un commit por paso.

**Actividades para realizar:**

- **3.1** Ampliar el contrato del DAO.
- **3.2** Implementar las operaciones con JDBC.
- **3.3** Implementar las operaciones con JPA.
- **3.4** Aplicar las reglas en el servicio.
- **3.5** Crear las rutas del controlador.
- **3.6** Crear el formulario y los mensajes flash.
- **3.7** Eliminar con confirmación y probar las dos implementaciones.

### 3.1 Ampliar el contrato del DAO

Agrega a `ProductoDao` las operaciones de escritura:

```java title="dao/ProductoDao.java"
/** Busca por id. Optional obliga a pensar en el caso "no existe". */
Optional<Producto> buscarPorId(Long id);

/** ¿Otro producto ya usa este código? Al editar se excluye el propio id (puede ser null). */
boolean existeCodigo(String codigo, Long excluirId);

/** Inserta si id es null; si no, actualiza. Devuelve el producto con su id. */
Producto guardar(Producto producto);

void eliminar(Long id);
```

El proyecto dejará de compilar: `ProductoDaoJdbc` y `ProductoDaoJpa` todavía no cumplen el contrato. Es lo esperado; los dos pasos siguientes lo arreglan.

**Producto del paso:** contrato del DAO con las operaciones CRUD.

### 3.2 Implementar las operaciones con JDBC

En `ProductoDaoJdbc`, prepara un `SimpleJdbcInsert` en el constructor: arma el `INSERT` por ti y devuelve el id que generó `AUTO_INCREMENT`.

```java title="dao/ProductoDaoJdbc.java (constructor)"
this.insertar = new SimpleJdbcInsert(jdbc)
        .withTableName("productos")
        .usingColumns("codigo", "nombre", "descripcion", "precio", "stock", "activo", "creado")
        .usingGeneratedKeyColumns("id");
```

Luego implementa las cuatro operaciones. Todos los valores van como parámetros `?`, nunca concatenados:

```java title="dao/ProductoDaoJdbc.java"
@Override
public Optional<Producto> buscarPorId(Long id) {
    List<Producto> filas = jdbc.query("SELECT " + COLUMNAS + " FROM productos WHERE id = ?", MAPEADOR, id);
    return filas.stream().findFirst();
}

@Override
public boolean existeCodigo(String codigo, Long excluirId) {
    Long total = (excluirId == null)
            ? jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE codigo = ?", Long.class, codigo)
            : jdbc.queryForObject("SELECT COUNT(*) FROM productos WHERE codigo = ? AND id <> ?", Long.class, codigo, excluirId);
    return total != null && total > 0;
}

@Override
public Producto guardar(Producto p) {
    if (p.getId() == null) {
        Map<String, Object> valores = new HashMap<>();
        valores.put("codigo", p.getCodigo());
        valores.put("nombre", p.getNombre());
        valores.put("descripcion", p.getDescripcion());
        valores.put("precio", p.getPrecio());
        valores.put("stock", p.getStock());
        valores.put("activo", p.getActivo());
        valores.put("creado", p.getCreado() != null ? Date.valueOf(p.getCreado()) : null);
        p.setId(insertar.executeAndReturnKey(valores).longValue());
    } else {
        jdbc.update("""
                UPDATE productos
                   SET codigo = ?, nombre = ?, descripcion = ?, precio = ?, stock = ?, activo = ?
                 WHERE id = ?""",
                p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getStock(), p.getActivo(), p.getId());
    }
    return p;
}

@Override
public void eliminar(Long id) {
    jdbc.update("DELETE FROM productos WHERE id = ?", id);
}
```

!!! tip "¿Por qué `query` y no `queryForObject` en `buscarPorId`?"
    `queryForObject` lanza `EmptyResultDataAccessException` si no hay fila. Con `query` obtienes una lista vacía y la conviertes en un `Optional` vacío: el "no existe" deja de ser un error técnico y pasa a ser un caso que el servicio decide cómo tratar.

**Producto del paso:** `ProductoDaoJdbc` con el CRUD completo.

### 3.3 Implementar las operaciones con JPA

En el repositorio, agrega dos **consultas derivadas**: Spring lee el nombre del método y genera el SQL.

```java title="repository/ProductoRepository.java"
boolean existsByCodigo(String codigo);                  // ... WHERE codigo = ?
boolean existsByCodigoAndIdNot(String codigo, Long id); // ... WHERE codigo = ? AND id <> ?
```

`ProductoDaoJpa` solo delega en lo que `JpaRepository` ya trae:

```java title="dao/ProductoDaoJpa.java"
@Override
public Optional<Producto> buscarPorId(Long id) {
    return repositorio.findById(id);
}

@Override
public boolean existeCodigo(String codigo, Long excluirId) {
    return (excluirId == null)
            ? repositorio.existsByCodigo(codigo)
            : repositorio.existsByCodigoAndIdNot(codigo, excluirId);
}

@Override
public Producto guardar(Producto producto) {
    return repositorio.save(producto); // INSERT si id es null; si no, UPDATE
}

@Override
public void eliminar(Long id) {
    repositorio.deleteById(id);
}
```

Compara las dos implementaciones: con JDBC escribiste unas 40 líneas y controlas cada columna; con JPA, ocho, y Hibernate genera el SQL (míralo en la consola con `show-sql`).

**Producto del paso:** el proyecto vuelve a compilar con las dos implementaciones completas.

### 3.4 Aplicar las reglas en el servicio

Crea las excepciones en el paquete `services`:

```java title="services/ReglaNegocioException.java"
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
```

`RecursoNoEncontradoException` es igual, con otro nombre. Agrega a `ProductoService` los métodos `buscar`, `guardar` y `eliminar`, e impleméntalos:

```java title="services/ProductoServiceImpl.java"
@Override
public Producto buscar(Long id) {
    return dao.buscarPorId(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id + "."));
}

@Override
@Transactional
public Producto guardar(Producto p) {
    // 1. Normalizar
    p.setCodigo(p.getCodigo() == null ? null : p.getCodigo().trim().toUpperCase());
    p.setNombre(p.getNombre() == null ? null : p.getNombre().trim());
    if (p.getActivo() == null) {
        p.setActivo(false);
    }
    // 2. Reglas de negocio
    if (p.getId() != null) {
        Producto actual = buscar(p.getId());   // ¿existe lo que se quiere editar?
        p.setCreado(actual.getCreado());       // la fecha de registro no se edita
    }
    if (dao.existeCodigo(p.getCodigo(), p.getId())) {
        throw new ReglaNegocioException("El código " + p.getCodigo() + " ya está registrado en otro producto.");
    }
    // 3. Datos que pone el sistema
    if (p.getId() == null) {
        p.setCreado(LocalDate.now());
    }
    return dao.guardar(p);
}

@Override
@Transactional
public void eliminar(Long id) {
    buscar(id); // lanza RecursoNoEncontradoException si no existe
    dao.eliminar(id);
}
```

La clase conserva `@Transactional(readOnly = true)` para las consultas; los métodos que escriben lo sobrescriben con `@Transactional`.

**Producto del paso:** servicio con reglas de negocio y errores controlados.

### 3.5 Crear las rutas del controlador

```java title="controller/ProductoController.java"
@GetMapping("/nuevo")
public String nuevo(Model model) {
    model.addAttribute("producto", new Producto());
    return "productos/formulario";
}

@GetMapping("/{id}/editar")
public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
    try {
        model.addAttribute("producto", servicio.buscar(id));
        return "productos/formulario";
    } catch (RecursoNoEncontradoException e) {
        flash.addFlashAttribute("error", e.getMessage());
        return "redirect:/productos";
    }
}

@PostMapping("/guardar")
public String guardar(@ModelAttribute("producto") Producto producto, Model model, RedirectAttributes flash) {
    boolean esNuevo = producto.getId() == null;
    try {
        Producto guardado = servicio.guardar(producto);
        flash.addFlashAttribute("exito", (esNuevo ? "Producto registrado: " : "Producto actualizado: ") + guardado.getNombre());
        return "redirect:/productos";                 // PRG
    } catch (ReglaNegocioException e) {
        model.addAttribute("error", e.getMessage());  // vuelve con lo que escribió
        return "productos/formulario";
    } catch (RecursoNoEncontradoException e) {
        flash.addFlashAttribute("error", e.getMessage());
        return "redirect:/productos";
    }
}

@PostMapping("/{id}/eliminar")
public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
    try {
        String nombre = servicio.buscar(id).getNombre();
        servicio.eliminar(id);
        flash.addFlashAttribute("exito", "Producto eliminado: " + nombre);
    } catch (RecursoNoEncontradoException e) {
        flash.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/productos";
}
```

Prueba en el navegador `http://localhost:8080/productos/99/editar`: debe volver al listado con el mensaje "No existe el producto con id 99.", no con una página de error.

**Producto del paso:** cinco rutas del CRUD con PRG y errores controlados.

### 3.6 Crear el formulario y los mensajes flash

Agrega al layout el fragmento de alertas:

```html title="templates/fragments/layout.html"
<div th:fragment="alertas" class="mb-3">
  <div th:if="${exito}" class="alert alert-success alert-dismissible fade show" role="alert">
    <i class="bi bi-check-circle"></i> <span th:text="${exito}">Producto registrado</span>
    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
  </div>
  <div th:if="${error}" class="alert alert-danger alert-dismissible fade show" role="alert">
    <i class="bi bi-exclamation-octagon"></i> <span th:text="${error}">Ocurrió un error</span>
    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Cerrar"></button>
  </div>
</div>
```

Crea `templates/productos/formulario.html`. Lo esencial:

```html title="templates/productos/formulario.html (extracto)"
<form th:action="@{/productos/guardar}" th:object="${producto}" method="post">
  <input type="hidden" th:field="*{id}">
  <div class="row g-3">
    <div class="col-12 col-sm-4">
      <label for="codigo" class="form-label">Código</label>
      <input type="text" class="form-control text-uppercase" th:field="*{codigo}"
             required maxlength="7" pattern="[A-Za-z]{3}-[0-9]{3}">
    </div>
    <div class="col-12 col-sm-8">
      <label for="nombre" class="form-label">Nombre</label>
      <input type="text" class="form-control" th:field="*{nombre}" required maxlength="60">
    </div>
    <div class="col-6 col-md-4">
      <label for="precio" class="form-label">Precio (S/)</label>
      <input type="number" class="form-control" th:field="*{precio}" required min="0.10" step="0.01">
    </div>
    <div class="col-6 col-md-4">
      <label for="stock" class="form-label">Stock</label>
      <input type="number" class="form-control" th:field="*{stock}" required min="0" step="1">
    </div>
    <div class="col-12 col-md-4 form-check form-switch">
      <input class="form-check-input" type="checkbox" role="switch" th:field="*{activo}">
      <label class="form-check-label" th:for="${#ids.prev('activo')}">Activo</label>
    </div>
  </div>
  <button type="submit" class="btn btn-primary"
          th:text="${producto.id == null} ? 'Registrar' : 'Guardar cambios'">Registrar</button>
</form>
```

Los atributos `required`, `pattern`, `min` y `step` son la validación del navegador que ya conoces de la Unidad 1. **No bastan**: cualquiera puede enviar el `POST` sin el formulario. En S8 agregas la validación del lado del servidor con Bean Validation.

En el listado, el botón **Nuevo producto** apunta a `@{/productos/nuevo}`, cada fila tiene **Editar** (`@{/productos/{id}/editar(id=${p.id})}`) y se incluye el fragmento `alertas` arriba de la tabla.

**Producto del paso:** registrar y editar desde el navegador, con mensajes de éxito y de error.

### 3.7 Eliminar con confirmación y probar las dos implementaciones

En cada fila, el botón de eliminar abre el modal y lleva los datos:

```html title="templates/productos/listar.html (fila)"
<button type="button" class="btn btn-outline-danger btn-sm"
        data-bs-toggle="modal" data-bs-target="#modalEliminar"
        th:data-url="@{/productos/{id}/eliminar(id=${p.id})}" th:data-nombre="${p.nombre}">
  <i class="bi bi-trash"></i><span class="visually-hidden">Eliminar</span>
</button>
```

Un único modal, fuera de la tabla, con un formulario `POST`; y `static/js/confirmar.js` copia la URL y el nombre cuando se abre:

```javascript title="static/js/confirmar.js"
document.addEventListener('DOMContentLoaded', () => {
  const modal = document.getElementById('modalEliminar');
  if (!modal) return;
  modal.addEventListener('show.bs.modal', (evento) => {
    const boton = evento.relatedTarget;              // el botón que abrió el modal
    modal.querySelector('[data-form-eliminar]').action = boton.dataset.url;
    modal.querySelector('[data-nombre-eliminar]').textContent = boton.dataset.nombre;
  });
});
```

Por último, las **pruebas de contrato**: una clase abstracta `ProductoServiceContrato` con las pruebas (registrar, código repetido, editar sin cambiar la fecha, no usar el código de otro, eliminar, id inexistente) y dos clases que la heredan y solo cambian la propiedad:

```java title="src/test/java/.../ProductoDaoJdbcTests.java"
@SpringBootTest(properties = "bomstart.persistencia=jdbc")
@ActiveProfiles("demo")
class ProductoDaoJdbcTests extends ProductoServiceContrato {
}
```

En IntelliJ: clic derecho sobre `src/test/java` → **Run 'All Tests'**. Deben pasar las 8 pruebas dos veces, una por implementación. La anotación `@Transactional` del contrato deshace los cambios al terminar cada prueba.

**Producto del paso:** CRUD completo verificado con JDBC y con JPA.

**Evidencia de aprendizaje:** CRUD completo de la entidad principal con DAO en JDBC y ORM, reglas de negocio, PRG, mensajes flash, eliminación con `POST` y confirmación, y pruebas que pasan con ambas implementaciones (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Lleva el CRUD a tu proyecto integrador.

1. Implementa el CRUD completo de la entidad principal de tu proyecto con el DAO en sus dos versiones (JDBC y ORM).
2. Define en el servicio al menos dos reglas de negocio propias de tu dominio (por ejemplo, un dato único y un valor que pone el sistema) con mensajes claros.
3. Usa un solo formulario para registrar y editar, con PRG y mensajes flash de éxito y de error.
4. Elimina con `POST` y confirmación en un modal.
5. Escribe las pruebas de contrato de tu DAO y demuestra que pasan con `jdbc` y con `jpa`.
6. Recorre el laboratorio interactivo S7 y resuelve su mini-quiz.

### 4.2 Propósito

Que tu proyecto integrador tenga el ciclo de vida completo de su entidad principal, construido por capas y verificado con pruebas, como base para las validaciones (S8) y las relaciones (S9).

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S07_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué pasaría en tu sistema si eliminaras con un enlace GET o si después de guardar no redirigieras?
¿Qué regla de negocio de tu dominio pusiste en el servicio y por qué no en el controlador ni en el DAO?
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
- Las cuatro operaciones funcionan desde el navegador con `bomstart.persistencia=jdbc` y con `jpa` (capturas de ambas).
- El DAO JDBC usa parámetros `?` en todo el SQL; el DAO JPA usa el repositorio y al menos una consulta derivada.
- Las reglas de negocio están en el servicio y producen mensajes claros (captura de un dato repetido rechazado sin perder lo escrito).
- Después de registrar, editar o eliminar se redirige al listado con un mensaje flash.
- Eliminar usa `POST` y pide confirmación.
- Las pruebas de contrato pasan con las dos implementaciones (captura del panel de pruebas).
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. Recorre las capas de tu proyecto al registrar un registro nuevo: ¿qué hace cada una?
2. ¿Cómo sabe tu formulario si debe registrar o actualizar?
3. ¿Qué diferencia hay entre `SimpleJdbcInsert` y `repositorio.save()`? ¿Cuál genera el SQL?
4. ¿Por qué el mensaje de éxito usa `addFlashAttribute` y el de error de regla de negocio usa `model.addAttribute`?
5. ¿Por qué eliminar no puede hacerse con `GET`?

### 4.6 Rúbrica de evaluación

**Tabla 6. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. CRUD con DAO en JDBC y ORM | 30 | Cuatro operaciones en las dos implementaciones, intercambiables por propiedad; SQL con parámetros. | CRUD completo con un detalle en una implementación. | CRUD en una sola implementación o con SQL concatenado. | Operaciones incompletas o acceso a datos en el controlador. | |
| 2. Reglas de negocio y errores controlados | 25 | Dos o más reglas propias en el servicio, excepciones con mensajes claros, sin páginas de error técnicas. | Reglas correctas con un mensaje poco claro. | Una regla o reglas en el controlador. | Sin reglas; los errores muestran trazas. | |
| 3. Formularios, PRG, mensajes y eliminación segura* | 25 | Un formulario para registrar y editar con `th:object`/`th:field`; PRG, flash, eliminar con `POST` y confirmación. | Funciona con un detalle (p. ej. sin confirmación). | Formularios separados sin PRG o eliminar con `GET`. | Formularios que no guardan. | |
| 4. Pruebas y comprensión* | 20 | Pruebas de contrato que pasan con JDBC y JPA; explica el flujo y las diferencias con ejemplos propios. | Pruebas en una implementación o explicación con imprecisiones. | Pruebas mínimas o explicación superficial. | Sin pruebas; confunde conceptos. | |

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

**Resumen breve:** el CRUD recorre todas las capas: el controlador traduce HTTP, el servicio decide con reglas, el DAO persiste con JDBC o JPA sin que nadie más lo note. `GET` consulta, `POST` cambia; después de cambiar, se redirige.

**Dinámica participativa:** el docente muestra una línea de código (`redirect:/productos`, `th:field="*{codigo}"`, `existsByCodigoAndIdNot`, `@Transactional`, `jdbc.update("DELETE ...")`) y el aula dice en qué capa va y para qué sirve.

**Metacognición:** si mañana te piden cambiar MySQL por otra base de datos, ¿qué clases de tu proyecto tendrías que tocar?

**Proyección:** en S8 el servidor deja de confiar en el navegador: validaciones con Bean Validation (`@NotBlank`, `@Positive`...), mensajes por campo con `th:errors`, manejo global de excepciones y páginas de error propias.

## Bibliografía

- Reddy, K. S. P., & Upadhyayula, S. (2022). *Beginning Spring Boot 3: Build dynamic cloud-native Java applications and microservices* (2.ª ed.). Apress. https://doi.org/10.1007/978-1-4842-8792-7
- Tudose, C. (2023). *Java persistence with Spring Data and Hibernate*. Manning.
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- MDN Web Docs. (s. f.). *Métodos de petición HTTP*. Mozilla. https://developer.mozilla.org/es/docs/Web/HTTP/Methods
- Spring. (s. f.). *Spring Data JPA: Query methods*. https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
- Spring. (s. f.). *Spring Framework: Data access with JDBC*. https://docs.spring.io/spring-framework/reference/data-access/jdbc.html
- Thymeleaf. (s. f.). *Tutorial: Thymeleaf + Spring*. https://www.thymeleaf.org/doc/tutorials/3.1/thymeleafspring.html
