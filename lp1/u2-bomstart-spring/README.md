# BomStart · Unidades 2 y 3 · Spring Boot (ejemplo del docente)

Sistema de ventas **BomStart** como aplicación web MVC: **Spring Boot 4.1**, **Thymeleaf**, **Bootstrap 5**, **Spring Security** y **MySQL**. El acceso a datos sigue el **patrón DAO** con dos implementaciones intercambiables: **JDBC** (`JdbcTemplate`, SQL escrito a mano) y **ORM** (JPA/Hibernate con Spring Data). El mismo proyecto crece de S6 a S14.

| Sesión | Qué se agregó |
|---|---|
| S6 | Landing con Bootstrap, listado de productos desde la base de datos y ruta `/estado`. |
| S7 | CRUD completo de productos (registrar, editar, eliminar) con el DAO en JDBC y JPA, mensajes flash, confirmación con modal y regla de código único. |
| S8 | Bean Validation con errores por campo, reglas de negocio con campo, `@ControllerAdvice` con páginas 404, 409 y 500. |
| S9 | Categorías: `@ManyToOne`, JOIN en JDBC, CRUD de categorías, combo en el formulario de productos, filtro por categoría y regla "no eliminar con productos". |
| S10 | Ventas cabecera–detalle con `@Transactional` y descuento de stock atómico; comprobante imprimible; reporte de ventas (resumen, por día, más vendidos) con SQL y JPQL. |
| S13 | Spring Security: usuarios con hash BCrypt mediante el DAO, roles ADMIN y VENDEDOR, login propio, logout por `POST`, página 403, CSRF, expiración de sesión, navegación según permisos, módulo de usuarios e interceptor de accesos. |
| S14 | Ventas protegidas según el usuario activo (listado y comprobante), pruebas funcionales con MockMvc y Spring Security Test, contrato de usuarios, registro de incidencias ([`INCIDENCIAS.md`](INCIDENCIAS.md)). |

## Requisitos

- JDK 17 o superior (IntelliJ IDEA lo descarga si no lo tienes).
- IntelliJ IDEA (licencia educativa con el correo de la UPeU).
- Laragon con MySQL encendido, para el perfil `dev`.

## Cómo ejecutarlo

1. Abre la carpeta `u2-bomstart-spring` en IntelliJ IDEA (**File → Open**). IntelliJ reconoce el `pom.xml` y descarga las dependencias.
2. En Laragon, crea la base de datos vacía `bomstart` (HeidiSQL o `CREATE DATABASE bomstart;`).
3. Ejecuta `BomstartApplication` (botón ▶).
4. Abre `http://localhost:8080/` e inicia sesión:

| Usuario | Contraseña | Rol | Qué puede hacer |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | Todo: catálogo, ventas, reportes y usuarios. |
| `vendedor` | `vendedor123` | VENDEDOR | Ver el catálogo y registrar y consultar sus propias ventas. |
| `lucia` | `lucia1234` | VENDEDOR | Está desactivada: no puede iniciar sesión (sirve para probarlo). |

Rutas principales: `/estado` (pública), `/productos`, `/categorias`, `/ventas`, `/ventas/nueva`, `/reportes/ventas`, `/usuarios`.

Hibernate crea las tablas a partir de las entidades y carga `import.sql` en cada arranque (`ddl-auto=create`): categorías, productos, ventas de marzo de 2027 y usuarios.

## Ambientes (perfiles)

| Perfil | Base de datos | Cuándo usarlo |
|---|---|---|
| `dev` (por defecto) | MySQL de Laragon (`application-dev.properties`) | En tu equipo, con Laragon. |
| `demo` | H2 en memoria (`application-demo.properties`) | Laboratorio sin MySQL, pruebas. Los datos se pierden al detener. |

Para cambiar de perfil, edita `spring.profiles.active` en `application.properties`.

## DAO: JDBC u ORM

Cambia una sola línea en `application.properties` y vuelve a arrancar:

```properties
bomstart.persistencia=jpa    # *DaoJpa  → Spring Data JPA (Hibernate genera el SQL)
bomstart.persistencia=jdbc   # *DaoJdbc → JdbcTemplate (SQL escrito a mano)
```

Aplica a todos los DAO: productos, categorías, ventas y usuarios. Con `spring.jpa.show-sql=true` verás en la consola el SQL que genera Hibernate; compáralo con el que está escrito en las clases `*DaoJdbc`.

## Estructura

```text
src/main/java/com/upeu/bomstart/
├── BomstartApplication.java
├── models/            Producto, Categoria, Venta, DetalleVenta, Usuario, Rol
├── dto/               ResumenVentas, VentaPorDia, VentaPorProducto (records para reportes)
├── dao/               *Dao (contratos) con *DaoJdbc y *DaoJpa
├── repository/        repositorios de Spring Data JPA (usados por los *DaoJpa)
├── services/          reglas de negocio, @Transactional, excepciones
├── seguridad/         SeguridadConfig (cadena de filtros), UsuarioDetailsServiceImpl,
│                      UsuarioActualAdvice, RegistroAccesosInterceptor, WebConfig
└── controller/        Home, Login, Producto, Categoria, Venta, Reporte, Usuario,
                       ManejadorGlobalErrores (@ControllerAdvice)
src/main/resources/
├── application*.properties   configuración por ambientes y tiempo de sesión
├── import.sql                datos de prueba (usuarios con hash BCrypt)
├── templates/                fragments/layout, login, index, productos/, categorias/,
│                             ventas/, reportes/, usuarios/, error/ (403, 404, 409, 500)
└── static/                   css/app.css, js/confirmar.js, js/venta.js, img/
```

## Pruebas

```bash
./mvnw test
```

| Clase | Qué verifica |
|---|---|
| `ProductoServiceContrato` + `ProductoDaoJdbcTests` / `ProductoDaoJpaTests` | Catálogo, categorías, ventas (totales, stock, atomicidad) y reportes con cada implementación del DAO. |
| `ProductoValidacionTests` | Reglas de Bean Validation del producto. |
| `UsuarioServiceContrato` + `UsuarioServiceJdbcTests` / `UsuarioServiceJpaTests` | Hash BCrypt, usuario único, contraseña mínima, activar y desactivar. |
| `SeguridadWebTests` | MockMvc con la cadena de filtros real: login, roles, CSRF, ventas según el usuario y venta ajena con 403. |

Todas arrancan con el perfil `demo` (no necesitan MySQL) y hacen rollback al terminar. En IntelliJ: clic derecho sobre `src/test/java` → **Run 'All Tests'**.
