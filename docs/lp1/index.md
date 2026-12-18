# Lenguaje de Programación I 2027-1

Construye, por incrementos, un **sistema web MVC empresarial**: primero la interfaz interactiva en el navegador, solo con HTML, CSS y JavaScript nativos; luego la aplicación MVC en el servidor con **Spring Boot**, **Bootstrap** y el patrón **DAO con JDBC y ORM (JPA)**, conectada a la base de datos de BD1, y una mirada a **otros frameworks MVC** a elección del docente; al final, el control de acceso, las pruebas y la sustentación. El caso del docente es **BomStart**, el sistema de ventas de una bodega; cada equipo trabaja su propio dominio del proyecto integrador.

**Repositorio:** [upeu271/271ciclo3-corp-bomstart](https://github.com/upeu271/271ciclo3-corp-bomstart)

[🧩 Laboratorios interactivos](interactivo/index.html){ .md-button .md-button--primary target=_blank }

## Producto del curso

Producto del curso = Producto U3:

```text
Sistema Web MVC Empresarial: aplicación web monolítica con persistencia mediante DAO y conexión
nativa, CRUD, objetos relacionados, operación cabecera–detalle, consultas, reportes y control de
acceso; con ORM opcional.
```

Resultado esperado del curso: al finalizar el curso, el estudiante desarrolla un sistema web MVC empresarial, integrando interfaces web, formularios, persistencia mediante DAO y conexión nativa, CRUD, objetos relacionados, operaciones cabecera–detalle, consultas, reportes, control de acceso, validaciones, manejo de errores, pruebas funcionales y sustentación técnica; pudiendo utilizar un ORM de manera opcional.

## Contenido

### U1: Fundamentos del Desarrollo Web

Producto U1: Página web interactiva: landing page responsive y formularios, con HTML, CSS y JavaScript nativos. Se evalúa con un examen práctico individual (mockup → landing en 2 h 30 min) y un Quizizz.

Resultado esperado U1: construye interfaces web interactivas mediante arquitectura web, HTML semántico, CSS responsive mobile first, formularios, JavaScript, DOM, eventos y validación del lado del cliente.

| Sesión | Tema (sílabo) | Módulo que se toca | Trabajo principal |
|---|---|---|---|
| [S1](sesiones/S01_Arquitectura_Web_HTTP.md) | Arquitectura web, HTTP y estructura de aplicaciones cliente-servidor | Proyecto web, entidad principal | Flujo request-response con DevTools; estructura del proyecto; la entidad de POO como recurso JSON. |
| [S2](sesiones/S02_Landing_HTML_CSS_Responsive.md) | Interfaces web con HTML y CSS nativo | Landing page, entidad de clasificación | Del mockup a la landing: HTML semántico, mobile first, media queries, pseudoclases, animaciones y filtros; relación producto–categoría. |
| [S3](sesiones/S03_JavaScript_DOM_Eventos.md) | Interactividad web con JavaScript, DOM, eventos y validación de formularios | Productos, menú | Tabla generada desde los datos, filtros con eventos, delegación, menú hamburguesa y validación en vivo. |
| [S4](sesiones/S04_Formularios_Procesamiento_Datos.md) | Formularios, procesamiento de datos e interacción web | Productos, categorías, inicio | Registro y edición con `FormData`, reglas de negocio, estados de carga y error, resúmenes. |
| [S5](sesiones/S05_Evaluacion_Unidad_1.md) | Evaluación de la Unidad I | Producto U1 | Quizizz de HTML, CSS y JS, y examen práctico: mockup → landing page en 2 h 30 min. |

### U2: Desarrollo de Aplicaciones Web MVC

Producto U2: Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes. Se evalúa con un examen práctico individual de 3 horas: el CRUD de una tabla distinta para cada estudiante, en Spring Boot y, si se trabajó en S11, en otro framework MVC.

Resultado esperado U2: desarrolla una aplicación web MVC empresarial aplicando estructura por capas, JDBC, DAO, CRUD, validaciones, manejo de errores, presentación web, objetos relacionados, operaciones del dominio con cabecera–detalle, consultas y reportes.

| Sesión | Tema (sílabo) | Módulo que se toca | Trabajo principal |
|---|---|---|---|
| [S6](sesiones/S06_Frameworks_Bootstrap_Spring_Boot.md) | Arquitectura de aplicaciones Web MVC y acceso inicial a datos | Landing Bootstrap, proyecto Spring Boot | Frameworks CSS, frontend y backend; landing con Bootstrap; proyecto por capas, perfiles, DAO con JDBC y JPA, `/estado` y primer listado. |
| [S7](sesiones/S07_CRUD_DAO_Spring_Boot.md) | Modelo, DAO y CRUD Web MVC | Productos | CRUD completo con el DAO en JDBC y JPA, formulario Thymeleaf, PRG, mensajes flash y pruebas de contrato. |
| [S8](sesiones/S08_Validacion_Errores.md) | Validación, manejo de errores y presentación del CRUD MVC | Productos | Bean Validation con errores por campo, reglas de negocio en el servicio, `@ControllerAdvice` con páginas 404 y 409, layout reutilizable. |
| [S9](sesiones/S09_Objetos_Relacionados.md) | Gestión de objetos relacionados en aplicaciones MVC | Categorías | `@ManyToOne`, JOIN en JDBC, combo en el formulario, filtro por categoría y reglas de asociación. |
| [S10](sesiones/S10_Cabecera_Detalle_Reportes.md) | Operaciones del dominio con cabecera–detalle, consultas y reportes | Ventas, reportes | Venta con detalle, cálculos, existencias y registro atómico con `@Transactional`; reporte de ventas con filtros, totales y `GROUP BY` (SQL y JPQL). |
| [S11](sesiones/S11_Otros_Frameworks_MVC.md) | Otros frameworks MVC y stacks para aplicaciones web | Otro framework | Arquitectura MVC en otros frameworks y stacks (Laravel TALL, Django, ASP.NET Core MVC, Rails, Express); el docente elige cuál desarrolla o profundiza en Spring Boot. |
| [S12](sesiones/S12_Evaluacion_Unidad_2.md) | Evaluación de la Unidad II | Producto U2 | Examen práctico de 3 horas: CRUD de una tabla asignada (banco de 20), en Spring Boot y, si se trabajó en S11, en otro framework MVC; sustentación de la aplicación del equipo. |

### U3: Proyecto Integrador Web MVC

Producto U3: Sistema Web MVC Empresarial.

Resultado esperado U3: integra autenticación, autorización, sesiones, módulos funcionales, pruebas, correcciones y sustentación técnica para consolidar un sistema web MVC empresarial alineado al proyecto integrador del ciclo.

| Sesión | Tema (sílabo) | Módulo que se toca | Trabajo principal |
|---|---|---|---|
| [S13](sesiones/S13_Autenticacion_Sesiones.md) | Autenticación, autorización y gestión de sesiones | Seguridad, usuarios | Spring Security, usuarios con hash BCrypt mediante el DAO, roles ADMIN y VENDEDOR, login propio, 403, CSRF, sesión que expira, navegación según permisos. |
| [S14](sesiones/S14_Integracion_Pruebas.md) | Integración, pruebas y refinamiento del sistema | Todo el sistema | Consultas y registros protegidos según el usuario, pruebas con MockMvc y Spring Security Test, registro de incidencias, versión candidata. |
| [S15](sesiones/S15_Evaluacion_Unidad_3.md) | Evaluación de la Unidad III | Producto U3 | Evaluación teórico-práctica (S13-S14) y sustentación del Sistema Web MVC Empresarial. |
| [S16](sesiones/S16_Continuacion_Evaluacion.md) | Continuación de la evaluación de la Unidad III | Producto U3 | Evaluación final individual, sustentaciones pendientes, entrega final y cierre del curso. |

## Arquitectura

```mermaid
flowchart TB
    U["Usuario"] --> N["Navegador<br/>HTML + CSS + JavaScript nativos (U1)"]
    N -->|"HTTP"| C["Controladores Spring MVC (U2)"]
    C --> S["Servicios: reglas de negocio"]
    S --> D{{"DAO"}}
    D --> J["JDBC: JdbcTemplate"]
    D --> O["ORM: JPA / Hibernate"]
    J --> B[("MySQL<br/>(modelo de BD1)")]
    O --> B
    C --> V["Vistas Thymeleaf + Bootstrap<br/>con plantillas reutilizables"]
    V --> N
    SEC["Sesiones, roles y rutas protegidas (U3)"] -.-> C
```

## Enlaces

- [Sílabo 2026-2](silabo_lp1_2026_2.md)
- [Guía del Proyecto Integrador](../proyecto-integrador/index.md)
- [Producto de la Unidad 1 de LP1](../proyecto-integrador/u1/lp1-producto.md)
- [Laboratorios interactivos](interactivo/index.html){ target=_blank }
