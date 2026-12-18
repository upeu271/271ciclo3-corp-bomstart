# Lenguaje de Programación I - Producto de Unidad 3

**Plantilla-ejemplo del producto.** La estructura es exigible; el contenido se adapta al dominio del equipo.

## Producto

**Sistema Web MVC Empresarial**

Del sílabo: *Sistema Web MVC Empresarial con consultas, reportes, control de acceso, módulos integrados, pruebas y sustentación técnica.*

El producto se evalúa en S15 (y, para pendientes, en S16) de dos formas:

1. **Evaluación teórico-práctica individual** de los temas de la Unidad III (S13 y S14).
2. **Presentación y sustentación** del sistema del equipo. Las reglas están en la [guía de S15](../../lp1/sesiones/S15_Evaluacion_Unidad_3.md).

La referencia del docente es BomStart en [`lp1/u2-bomstart-spring`](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring), que continúa en la Unidad III.

## 1. Componentes del producto

**Tabla 1. Componentes mínimos**

| Componente | Rol | Sesión |
|---|---|---|
| Aplicación Web MVC de la Unidad 2 (DAO JDBC y ORM, CRUD validado, objetos relacionados, cabecera–detalle, consultas y reportes) | Módulos funcionales del dominio. | S6-S10 |
| Usuarios con contraseña en hash BCrypt, leídos mediante el DAO | Autenticación. | S13 |
| Dos o más roles, reglas por ruta en la cadena de filtros, página 403 | Autorización básica y protección de rutas. | S13 |
| Login propio, cierre por `POST`, expiración de sesión, token CSRF | Gestión de sesiones. | S13 |
| Menú y acciones según el rol; operaciones a nombre del usuario de la sesión | Navegación según permisos. | S13 |
| Consultas, registros y reportes protegidos según el usuario o rol activo | Control por dato e integración de módulos. | S14 |
| Pruebas de contrato (JDBC y JPA) y pruebas funcionales con `MockMvc` y Spring Security Test | Pruebas automáticas. | S7, S14 |
| `INCIDENCIAS.md` con incidencias reproducidas, corregidas y cubiertas por una prueba | Registro de incidencias. | S14 |
| Etiqueta `v1.0`, README, diagrama entidad-relación y guion de demostración | Entrega y sustentación. | S14-S15 |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    U["Usuario (ADMIN / VENDEDOR)"] --> F["Filtros de Spring Security<br/>login · roles · CSRF · sesión"]
    F --> C["Controladores MVC<br/>control por dato · PRG · @Valid"]
    C --> S["Servicios<br/>reglas · @Transactional"]
    S --> D["DAO"]
    D --> J["JDBC"]
    D --> O["JPA"]
    J --> B[("MySQL / H2")]
    O --> B
    C --> V["Vistas Thymeleaf + Bootstrap<br/>menú según rol · reportes"]
    T["Pruebas: contrato + MockMvc"] -.-> F
    T -.-> S
    I["INCIDENCIAS.md"] -.-> T
```

## 2. Rúbrica de evaluación

### 2.1 Ponderación del producto U3

**Tabla 2. Composición de la nota del producto U3 (30 % de la nota final del curso, según el sílabo)**

| Parte | Peso dentro del producto |
|---|---:|
| Evaluación teórico-práctica individual (S13-S14), nota vigesimal | 30 % |
| Sistema Web MVC Empresarial y su sustentación (Tabla 3) | 70 % |

### 2.2 Rúbrica del sistema y su sustentación

<!-- Los criterios se copian carácter por carácter del sílabo; toda desviación se justifica en prosa. -->
**Tabla 3. Rúbrica de evaluación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Aplica autenticación, autorización básica, gestión de sesiones y protección de rutas. | 25 | CE Programación-N2 | Hash BCrypt con DAO, dos o más roles, todas las rutas con regla, 403 propia, cierre por `POST`, expiración y CSRF. | Un elemento faltante. | Login sin roles o con rutas expuestas. | Sin control de acceso o contraseñas en texto plano. | |
| 2. Integra los módulos funcionales, incluidas las consultas y reportes construidos en U2. | 25 | CE Programación-N2 | Todos los módulos integrados, consultas y registros protegidos por dato y reportes según rol. | Un registro sin protección por dato. | Módulos integrados solo con protección por ruta. | Módulos sueltos o que no funcionan juntos. | |
| 3. Ejecuta pruebas funcionales, registra incidencias y corrige errores. | 20 | CE Programación-N2 | Diez o más pruebas automáticas en verde con la seguridad real; cinco o más incidencias corregidas y cubiertas por una prueba. | Pruebas o incidencias por debajo del mínimo. | Solo pruebas manuales o incidencias sin corregir. | Sin pruebas ni registro. | |
| 4. Sustenta técnicamente la arquitectura, los módulos y las decisiones del proyecto. | 15 | CE Programación-N2 | Explica capas, DAO, transacciones, seguridad y la comparación con otro framework; cada integrante responde con precisión sobre su código. | Respuestas correctas con imprecisiones. | Solo algunos integrantes responden. | No sustentan. | |
| 5. Presenta el sistema web MVC empresarial completo. | 15 | CG | Pitch claro, demo con el guion mínimo sin fallas, repositorio con `v1.0`, README y documentación publicada. | Un detalle en la demo o la documentación. | Demo incompleta. | No presenta el sistema. | |

Los criterios 1 a 5 se copian del sílabo (criterios de la Unidad 3).

Nota del sistema y su sustentación = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

Nota del producto U3 = 0.30 × evaluación teórico-práctica + 0.70 × sistema y sustentación = ____ / 20.

Los pesos de las tablas 2 y 3 son los definidos por el docente para el producto U3; el sílabo fija el peso del producto (30 %) y el de la evaluación de sesiones (10 %).

**Tabla 4. Subaspectos de la sustentación**

| Subaspecto | Qué observa |
|---|---|
| 1. Aporte individual | Cada integrante demuestra lo que construyó. |
| 2. Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| 3. Presentación personal y actitud | Puntualidad, vestimenta adecuada, actitud profesional, honestidad y coherencia con los valores institucionales. |
| 4. Repositorio y estándares | Topics académicos, organización y commits ([guía](../index.md)). |
| 5. MkDocs o equivalente | Documentación publicada, navegable y alineada. |
| 6. Pitch o demo ejecutiva | Introducción breve del producto y su avance. |

**Tabla 5. Lista de verificación rápida (para el docente, durante la demo)**

| Verificación | Cómo |
|---|---|
| Contraseñas | Abrir la tabla de usuarios: la columna tiene hashes `$2a$10$...`. |
| Rutas | Como rol operativo, escribir la URL de un reporte o de un formulario de administración: 403. |
| Por dato | Como rol operativo, cambiar el número de un registro ajeno en la URL: 403. |
| CSRF | Inspeccionar un formulario `POST`: lleva el campo `_csrf`. |
| Sesión | Salir y usar el botón Atrás del navegador: vuelve al login. |
| DAO | Cambiar `jdbc` ↔ `jpa` y reiniciar: todo sigue funcionando. |
| Pruebas | `./mvnw test` en verde; una prueba asociada a una incidencia. |

## 3. Trazabilidad

**Tabla 6. Criterios del sílabo y cómo se evalúan**

| Criterio del sílabo (Unidad 3) | Cómo se evalúa |
|---|---|
| 1. Aplica autenticación, autorización básica, gestión de sesiones y protección de rutas. | Rúbrica, criterio 1; evaluación teórico-práctica (S13). |
| 2. Integra los módulos funcionales, incluidas las consultas y reportes construidos en U2. | Rúbrica, criterio 2; demo (pasos 1 a 4). |
| 3. Ejecuta pruebas funcionales, registra incidencias y corrige errores. | Rúbrica, criterio 3; evaluación teórico-práctica (S14). |
| 4. Sustenta técnicamente la arquitectura, los módulos y las decisiones del proyecto. | Rúbrica, criterio 4; preguntas individuales. |
| 5. Presenta el sistema web MVC empresarial completo. | Rúbrica, criterio 5; pitch y demo. |

El Sistema Web MVC Empresarial es el producto del curso: reúne la interfaz de la Unidad 1, la aplicación MVC con DAO de la Unidad 2 y el control de acceso y las pruebas de la Unidad 3. Es también la base sobre la que LP2 y Sistemas Distribuidos construyen APIs y servicios.
