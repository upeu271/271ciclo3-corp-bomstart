# S10 - Operaciones del dominio con cabecera–detalle, consultas y reportes

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S10](../interactivo/s10/index.html){ .md-button .md-button--primary target=_blank } [📦 Código de ejemplo BomStart Spring](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring){ .md-button target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Un sistema de ventas existe para **vender**. Hoy BomStart registra su operación del dominio: una **venta** con una cabecera (fecha, cliente, total) y varias líneas de **detalle** (producto, cantidad, precio, subtotal). Al registrarla, el sistema toma los precios de la base de datos, calcula subtotales y total, descuenta el stock y guarda todo **en una sola transacción**: si una línea falla, no queda nada a medias. Después, esas ventas alimentan un **reporte** con filtro de fechas, totales, ventas por día y productos más vendidos, calculados con `SUM` y `GROUP BY` en JDBC y con JPQL en el ORM.

### 1.2 Índice

1. Cabecera–detalle: el modelo uno a muchos.
2. El formulario compuesto y las filas dinámicas.
3. El registro atómico: transacciones.
4. Control de existencias sin carreras.
5. Consultas y reportes: agregaciones en SQL y JPQL.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Implementar** el registro de una operación cabecera–detalle **calculando** subtotales y total, **controlando** existencias y **persistiendo** de forma atómica mediante el DAO (JDBC y ORM), y **construir** un reporte con filtros y totales sobre las operaciones registradas.

### 1.4 Producto de sesión

Módulo de ventas de BomStart: entidades `Venta` y `DetalleVenta` (`@OneToMany` con `cascade`); `VentaDao` con `VentaDaoJdbc` (`SimpleJdbcInsert` y `batchUpdate`) y `VentaDaoJpa` (`save` en cascada y `join fetch`); `ProductoDao.descontarStock` con `UPDATE ... WHERE stock >= ?`; `VentaServiceImpl.registrar` con `@Transactional`; formulario compuesto con filas dinámicas (`venta.js`); comprobante imprimible; reporte `/reportes/ventas` con resumen, ventas por día y productos más vendidos (SQL con `GROUP BY` y JPQL con `select new`); pruebas de contrato que verifican cálculos, stock, atomicidad y reportes.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Repasar en BD1 las transacciones (ACID) y las consultas con `GROUP BY`. Tener S9 funcionando. | Laboratorio interactivo S10, secciones 1 y 2. |
| Clase presencial | El docente construye la venta de abajo hacia arriba (modelo, DAO, servicio transaccional, formulario) y luego el reporte; cada estudiante replica con la operación principal de su proyecto. | Pasos 3.1 a 3.7 de esta guía; laboratorio interactivo S10, secciones 3 a 5. |
| Evaluación formativa | Demostración: una venta de varias líneas que descuenta stock, una venta rechazada por falta de stock sin cambios en la base de datos y el reporte de un rango de fechas. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la venta a medias

En una distribuidora (caso hipotético), registrar un pedido eran tres pasos separados: guardar la cabecera, guardar cada línea y descontar el stock. Un día se cortó la conexión después de guardar dos de las cinco líneas. Quedó un pedido con total de S/ 480 y detalles que sumaban S/ 190, y un stock que no coincidía con el almacén. Otro día, dos vendedores vendieron al mismo tiempo las últimas 3 unidades de un producto: ambos vieron "stock 3", ambos vendieron 3 y el sistema terminó con stock −3.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En BD1, ¿qué significa la "A" de ACID?

**Comprensión**

1. ¿Cómo se evita que una venta quede guardada a medias?
2. ¿Por qué "leer el stock, comparar y luego actualizar" no basta cuando dos personas venden a la vez?

### 1.7 Ubicación en el curso

- Unidad: U2 - Desarrollo de Aplicaciones Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes.
- Avance del producto en esta sesión: **operación cabecera–detalle**, **consultas** y **reportes**.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S6: Proyecto MVC y primer listado"] --> B["S7: CRUD con DAO"] --> C["S8: Validación y errores"] --> D["S9: Objetos relacionados"] --> E["S10: Cabecera–detalle y reportes"] --> F["S11: Otros frameworks MVC"] --> G["S12: Evaluación U2"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B,C,D done;
    class E today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. El modelo de la venta**

```mermaid
erDiagram
    VENTAS ||--|{ DETALLE_VENTA : "tiene"
    PRODUCTOS ||--o{ DETALLE_VENTA : "aparece en"
    VENTAS {
        bigint id PK
        datetime fecha
        varchar cliente
        decimal total
        varchar vendedor
    }
    DETALLE_VENTA {
        bigint id PK
        bigint venta_id FK
        bigint producto_id FK
        int cantidad
        decimal precio_unitario
        decimal subtotal
    }
    PRODUCTOS {
        bigint id PK
        varchar codigo UK
        decimal precio
        int stock
    }
```

Lectura del diagrama: una venta tiene **uno o más** detalles; cada detalle apunta a un producto. El detalle guarda una **copia** del precio (`precio_unitario`): si mañana el producto sube de precio, la venta de hoy conserva lo que se cobró.

**Figura 3. Registrar una venta en una transacción**

```mermaid
sequenceDiagram
    autonumber
    participant C as VentaController
    participant S as VentaService (@Transactional)
    participant P as ProductoDao
    participant V as VentaDao
    participant B as MySQL
    C->>S: registrar(venta del formulario)
    S->>S: junta líneas, descarta vacías, valida cantidades
    loop por cada producto
        S->>P: buscarPorId(id)
        P->>B: SELECT precio, stock, activo
        S->>P: descontarStock(id, cantidad)
        P->>B: UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?
        alt 0 filas actualizadas
            S-->>C: ReglaNegocioException "Stock insuficiente" (ROLLBACK de todo)
        end
    end
    S->>V: guardar(venta con detalles y total)
    V->>B: INSERT ventas + INSERT detalle_venta (x n)
    S-->>C: venta con id (COMMIT)
```

### 2.2 El formulario compuesto

La cabecera y todas las líneas viajan en **un solo** `POST`. Spring llena la lista `venta.detalles` a partir de nombres con índice:

```text
cliente=María Quispe
detalles[0].producto.id=6   detalles[0].cantidad=2
detalles[1].producto.id=4   detalles[1].cantidad=3
```

Un pequeño script agrega y quita filas, **vuelve a numerar** los índices (Spring los necesita seguidos) y muestra una vista previa del total. Esa vista previa es solo ayuda: el servidor vuelve a calcular todo con los precios de la base de datos y nunca confía en un precio que mande el navegador.

### 2.3 Transacciones: todo o nada

`@Transactional` en el método del servicio abre una transacción al entrar y, al salir: hace **commit** si todo salió bien o **rollback** si salió una excepción no controlada (`RuntimeException`). Como `ReglaNegocioException` es una `RuntimeException`, "stock insuficiente en la tercera línea" deshace también el descuento de stock de las dos primeras. Los DAO no abren transacciones: participan de la del servicio, por eso funciona igual con JDBC y con JPA.

### 2.4 Control de existencias sin carreras

**Tabla 2. Dos formas de descontar stock**

| Forma | Qué hace | Riesgo |
|---|---|---|
| Leer, comparar en Java y luego `UPDATE stock = 0` | Dos ventas simultáneas leen "3", ambas pasan la comparación, ambas descuentan. | Stock negativo. |
| `UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?` | La base de datos compara y descuenta en **una** sentencia; si no alcanza, actualiza 0 filas. | Ninguno: la segunda venta ve 0 filas actualizadas y se rechaza. |

En JDBC es un `jdbc.update(...)` que devuelve el número de filas; en JPA, un método del repositorio con `@Modifying` y `@Query` en JPQL.

### 2.5 Consultas y reportes

**Tabla 3. El reporte de ventas en las dos implementaciones**

| Dato del reporte | JDBC (SQL) | JPA (JPQL) |
|---|---|---|
| Ventas del rango | `WHERE fecha >= ? AND fecha < ?` | consulta derivada `findByFechaGreaterThanEqualAndFechaLessThan...` |
| Unidades vendidas | `SELECT COALESCE(SUM(d.cantidad), 0) ... JOIN ventas` | `select coalesce(sum(d.cantidad), 0) from DetalleVenta d where d.venta.fecha ...` |
| Productos más vendidos | `GROUP BY p.codigo, p.nombre ORDER BY unidades DESC LIMIT ?` | `select new ...VentaPorProducto(...) ... group by ... order by sum(d.cantidad) desc` + `setMaxResults` |
| Ventas por día | — | — (se agrupa en el servicio con Java, para comparar) |

Los resultados de una agregación no son entidades: se devuelven en **records** de Java (`ResumenVentas`, `VentaPorProducto`, `VentaPorDia`). El rango usa "desde el inicio del día *desde* hasta antes del inicio del día siguiente a *hasta*" para incluir todo el último día.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** registrar ventas de BomStart con cabecera–detalle, control de stock y transacción, y construir el reporte de ventas (Producto de la sesión en 1.4).

**Propósito de la actividad:** que el estudiante implemente una operación que toca varias tablas sin dejar datos inconsistentes, y que consulte esa información de forma agregada.

**Orientaciones metodológicas:** el docente demuestra primero la venta "a medias" quitando `@Transactional` y luego la corrige. Un commit por paso.

**Actividades para realizar:**

- **3.1** Modelar la cabecera y el detalle.
- **3.2** Descontar stock de forma segura.
- **3.3** Guardar la venta con JDBC y con JPA.
- **3.4** Registrar la venta en una transacción.
- **3.5** Construir el formulario compuesto.
- **3.6** Construir el reporte.
- **3.7** Probar cálculos, atomicidad y reportes.

### 3.1 Modelar la cabecera y el detalle

```java title="models/Venta.java (extracto)"
@Entity
@Table(name = "ventas")
public class Venta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @NotBlank(message = "Escribe el nombre del cliente o \"Cliente varios\".")
    @Column(nullable = false, length = 80)
    private String cliente;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<DetalleVenta> detalles = new ArrayList<>();

    public void agregar(DetalleVenta detalle) {   // mantiene los dos lados de la relación
        detalle.setVenta(this);
        detalles.add(detalle);
    }
}
```

`DetalleVenta` tiene `@ManyToOne` a `Venta` (columna `venta_id`) y a `Producto` (columna `producto_id`), y los campos `cantidad`, `precioUnitario` y `subtotal`.

**Producto del paso:** tablas `ventas` y `detalle_venta` con sus llaves foráneas.

### 3.2 Descontar stock de forma segura

Agrega al contrato `ProductoDao` el método `boolean descontarStock(Long productoId, int cantidad)`.

```java title="dao/ProductoDaoJdbc.java"
public boolean descontarStock(Long productoId, int cantidad) {
    int filas = jdbc.update("UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?",
            cantidad, productoId, cantidad);
    return filas == 1;
}
```

```java title="repository/ProductoRepository.java"
@Modifying(flushAutomatically = true, clearAutomatically = true)
@Query("update Producto p set p.stock = p.stock - :cantidad where p.id = :id and p.stock >= :cantidad")
int descontarStock(@Param("id") Long id, @Param("cantidad") int cantidad);
```

**Producto del paso:** el stock nunca queda negativo, aunque dos ventas ocurran a la vez.

### 3.3 Guardar la venta con JDBC y con JPA

En JDBC, guardar una venta son varias sentencias: la cabecera (para obtener su `id`) y las líneas en un lote:

```java title="dao/VentaDaoJdbc.java (guardar)"
v.setId(insertarVenta.executeAndReturnKey(cabecera).longValue());

List<Object[]> lineas = v.getDetalles().stream()
        .map(d -> new Object[]{v.getId(), d.getProducto().getId(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()})
        .toList();
jdbc.batchUpdate("""
        INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal)
        VALUES (?, ?, ?, ?, ?)""", lineas);
```

En JPA, `repositorio.save(venta)` guarda la cabecera y, por `cascade = ALL`, los detalles. Para mostrar la venta con sus detalles fuera de la transacción, el repositorio la trae con `join fetch`:

```java title="repository/VentaRepository.java"
@Query("""
        select distinct v from Venta v
          left join fetch v.detalles d
          left join fetch d.producto
         where v.id = :id""")
Optional<Venta> buscarConDetalles(@Param("id") Long id);
```

**Producto del paso:** `VentaDaoJdbc` y `VentaDaoJpa` con el mismo contrato.

### 3.4 Registrar la venta en una transacción

```java title="services/VentaServiceImpl.java (resumen)"
@Override
@Transactional
public Venta registrar(Venta formulario) {
    // 1. Juntar líneas: ignorar las vacías y sumar las de un mismo producto
    Map<Long, Integer> cantidades = new LinkedHashMap<>();
    for (DetalleVenta d : formulario.getDetalles()) {
        if (d == null || d.getProducto() == null || d.getProducto().getId() == null) continue;
        if (d.getCantidad() == null || d.getCantidad() <= 0)
            throw new ReglaNegocioException("detalles", "Cada línea debe tener una cantidad mayor que cero.");
        cantidades.merge(d.getProducto().getId(), d.getCantidad(), Integer::sum);
    }
    if (cantidades.isEmpty()) throw new ReglaNegocioException("detalles", "Agrega al menos un producto a la venta.");

    // 2. Armar la venta con datos de la base de datos
    Venta venta = new Venta();
    venta.setCliente(formulario.getCliente().trim());
    venta.setFecha(LocalDateTime.now());
    BigDecimal total = BigDecimal.ZERO;
    for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
        Producto p = productoDao.buscarPorId(linea.getKey()).orElseThrow(...);
        int cantidad = linea.getValue();
        // 3. Descontar stock SOLO si alcanza; si no, la excepción deshace todo
        if (!productoDao.descontarStock(p.getId(), cantidad))
            throw new ReglaNegocioException("detalles", "Stock insuficiente para " + p.getNombre() + "...");
        DetalleVenta d = new DetalleVenta();
        d.setProducto(p);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(p.getPrecio());
        d.setSubtotal(p.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        venta.agregar(d);
        total = total.add(d.getSubtotal());
    }
    venta.setTotal(total);
    return ventaDao.guardar(venta);   // 4. cabecera + detalles
}
```

!!! warning "Haz la prueba"
    Comenta `@Transactional`, vende una línea con stock y otra sin stock, y mira la tabla `productos`: la primera línea quedó descontada aunque la venta falló. Vuelve a poner la anotación y repite.

**Producto del paso:** una venta se guarda completa o no se guarda.

### 3.5 Construir el formulario compuesto

El controlador prepara una venta con una fila vacía y la lista de productos activos (`@ModelAttribute("productosVenta")`). Cada fila de la tabla del formulario usa índices:

```html title="templates/ventas/formulario.html (fila)"
<tr th:each="d, i : *{detalles}" data-fila>
  <td>
    <select th:name="|detalles[${i.index}].producto.id|" data-producto>
      <option value="">Elige…</option>
      <option th:each="p : ${productosVenta}" th:value="${p.id}" th:text="${p.codigo + ' · ' + p.nombre}"
              th:attr="data-precio=${p.precio},data-stock=${p.stock}"
              th:selected="${d.producto != null and d.producto.id == p.id}"></option>
    </select>
  </td>
  <td data-precio-celda>—</td>
  <td><input type="number" min="1" th:name="|detalles[${i.index}].cantidad|" th:value="${d.cantidad}" data-cantidad></td>
  <td data-subtotal>—</td>
  <td><button type="button" data-quitar-fila>✕</button></td>
</tr>
```

`static/js/venta.js` clona la primera fila para agregar, quita filas con delegación de eventos, renumera `detalles[i]` y recalcula la vista previa (con aviso visual si la cantidad supera el stock). Los errores del servicio se muestran como error general con `resultado.reject(...)` y `#fields.globalErrors()`. Al registrar, se redirige al **comprobante** `/ventas/{id}`, que se puede imprimir (`@media print` oculta la navegación).

**Producto del paso:** registrar ventas de varias líneas desde el navegador.

### 3.6 Construir el reporte

```java title="dao/VentaDaoJdbc.java (productos más vendidos)"
SELECT p.codigo, p.nombre, SUM(d.cantidad) AS unidades, SUM(d.subtotal) AS importe
  FROM detalle_venta d
  JOIN ventas v    ON v.id = d.venta_id
  JOIN productos p ON p.id = d.producto_id
 WHERE v.fecha >= ? AND v.fecha < ?
 GROUP BY p.codigo, p.nombre
 ORDER BY unidades DESC, importe DESC
 LIMIT ?
```

```java title="dao/VentaDaoJpa.java (productos más vendidos)"
select new com.upeu.bomstart.dto.VentaPorProducto(
         d.producto.codigo, d.producto.nombre, sum(d.cantidad), sum(d.subtotal))
  from DetalleVenta d
 where d.venta.fecha >= :desde and d.venta.fecha < :hasta
 group by d.producto.codigo, d.producto.nombre
 order by sum(d.cantidad) desc, sum(d.subtotal) desc
```

`ReporteController` recibe `desde`, `hasta` y `top` por `GET` (`@DateTimeFormat(iso = DATE)`) y la vista muestra cuatro indicadores (ventas, unidades, total, ticket promedio), la tabla de más vendidos con una barra proporcional hecha solo con CSS y la tabla de ventas por día.

**Producto del paso:** `/reportes/ventas?desde=2027-03-01&hasta=2027-03-31`.

### 3.7 Probar cálculos, atomicidad y reportes

Las pruebas de contrato agregan: total y stock después de una venta (con un producto repetido en dos líneas), rechazo de una venta vacía o con un producto inactivo, **atomicidad** (una línea sin stock deshace la otra) y los números del reporte de marzo con los datos de `import.sql` (5 ventas, 33 unidades, S/ 288.10).

!!! info "La prueba de atomicidad corre fuera de la transacción de la prueba"
    Las pruebas con `@Transactional` deshacen todo al terminar. Para comprobar que es el **servicio** quien deshace la venta fallida, esa prueba usa `@Transactional(propagation = Propagation.NOT_SUPPORTED)`.

**Producto del paso:** cálculos, stock, atomicidad y reportes verificados con JDBC y con JPA.

**Evidencia de aprendizaje:** venta cabecera–detalle registrada de forma atómica con control de stock, comprobante, reporte con filtro de fechas y totales, y pruebas que pasan con ambas implementaciones (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Implementa la operación cabecera–detalle de tu proyecto (pedido, matrícula, préstamo, orden de compra...) con DAO JDBC y JPA.
2. Calcula en el servidor los importes con datos de la base de datos y aplica al menos dos reglas (cantidades, existencias, cupos, disponibilidad...).
3. Garantiza la atomicidad con `@Transactional` y demuéstrala con una operación que falle a mitad.
4. Construye un reporte con filtro por fechas, al menos un total y una agregación con `GROUP BY` (SQL y JPQL).
5. Escribe pruebas de contrato de la operación y del reporte.
6. Recorre el laboratorio interactivo S10 y resuelve su mini-quiz.

### 4.2 Propósito

Que tu sistema registre su operación más importante sin dejar datos inconsistentes y que convierta esos datos en información para decidir.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S10_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6). Incluye las tablas de la base de datos antes y después de una operación fallida.

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué pasaría en tu sistema si la operación se guardara a medias?
¿Por qué los precios o importes se toman de la base de datos y no del formulario?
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
- La operación guarda una cabecera y varias líneas con DAO JDBC y JPA.
- Los importes se calculan en el servidor con datos de la base de datos.
- Una operación que falla a mitad no deja cambios (captura de las tablas antes y después).
- El control de existencias o cupos no permite valores negativos.
- El reporte filtra por fechas y muestra al menos un total y una agregación con `GROUP BY`.
- Las pruebas de contrato pasan con `jdbc` y con `jpa`.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Qué pasa con el stock de la primera línea si la tercera no tiene stock? ¿Por qué?
2. ¿Por qué `UPDATE ... WHERE stock >= ?` es más seguro que leer el stock y compararlo en Java?
3. ¿Cómo llena Spring la lista `detalles` desde el formulario? ¿Por qué hay que renumerar los índices?
4. ¿Qué hace `cascade = CascadeType.ALL` y qué hace `join fetch`?
5. ¿Qué diferencia hay entre una consulta SQL con `GROUP BY` y una JPQL con `select new`?

### 4.6 Rúbrica de evaluación

**Tabla 4. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Operación cabecera–detalle y cálculos | 30 | Cabecera y varias líneas con DAO JDBC y JPA; importes calculados en el servidor con datos de la base. | Operación completa con un detalle en una implementación. | Una sola implementación o importes tomados del formulario. | Solo se guarda la cabecera. | |
| 2. Consistencia y persistencia atómica | 25 | `@Transactional` demostrado con una operación fallida; existencias sin negativos con actualización condicional. | Atomicidad correcta sin control de concurrencia. | Atomicidad no demostrada. | La operación puede quedar a medias. | |
| 3. Consultas y reportes | 25 | Filtro por fechas, totales y agregaciones con `GROUP BY` en SQL y JPQL, presentados con claridad. | Reporte correcto en una implementación. | Reporte sin filtro o sin agregaciones. | Sin reporte. | |
| 4. Pruebas y comprensión* | 20 | Pruebas de cálculos, atomicidad y reportes en ambas implementaciones; explica la transacción con ejemplos propios. | Pruebas parciales o explicación con imprecisiones. | Pruebas mínimas o explicación superficial. | Sin pruebas; confunde conceptos. | |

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

**Resumen breve:** una operación del dominio es un todo: se calcula en el servidor, se valida contra la base de datos y se guarda en una transacción. Después, `SUM` y `GROUP BY` la convierten en información.

**Dinámica participativa:** el docente narra una venta que falla en distintos puntos (antes de guardar, en la segunda línea, al guardar los detalles) y el aula dice qué queda en cada tabla.

**Metacognición:** ¿cuál es la operación de tu sistema que más daño haría si quedara a medias?

**Proyección:** en S11 miras la misma arquitectura MVC en otros frameworks y stacks; en S12 demuestras todo lo construido en la unidad.

## Bibliografía

- Tudose, C. (2023). *Java persistence with Spring Data and Hibernate*. Manning.
- Cosmina, I., Harrop, R., Schaefer, C., & Ho, C. (2023). *Pro Spring 6: An in-depth guide to the Spring Framework* (6.ª ed.). Apress. https://doi.org/10.1007/978-1-4842-8640-1
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- Spring. (s. f.). *Spring Framework: Transaction management*. https://docs.spring.io/spring-framework/reference/data-access/transaction.html
- Spring. (s. f.). *Spring Data JPA: Modifying queries*. https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html#jpa.modifying-queries
