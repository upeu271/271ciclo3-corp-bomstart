# S15 - Evaluación de la Unidad III

[🧩 Practicar con el laboratorio interactivo de S15](../interactivo/s15/index.html){ .md-button .md-button--primary target=_blank }

## 1. Propósito de la evaluación

Esta sesión no enseña contenido nuevo: cierra la Unidad III de **Lenguaje de Programación I**. El sílabo (sesión 15) define dos actividades:

1. Resolver la evaluación teórico-práctica de los temas de la Unidad III (sesiones S13 y S14).
2. Presentar y sustentar el **Sistema Web MVC Empresarial**.

La evaluación teórico-práctica es individual y demuestra que cada estudiante entiende la seguridad y las pruebas del sistema; la sustentación demuestra el sistema completo del equipo, construido desde S1.

## 2. Producto evaluado

Del sílabo, el producto de la Unidad III es:

> Sistema Web MVC Empresarial con consultas, reportes, control de acceso, módulos integrados, pruebas y sustentación técnica.

El producto completo y su rúbrica viven en [`lp1-producto.md`](../../proyecto-integrador/u3/lp1-producto.md). La referencia del docente es BomStart en [`lp1/u2-bomstart-spring`](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring), que continúa en la Unidad III.

### Lo que acumulaste sesión por sesión

**Tabla 1. De la sesión al producto evaluado**

| Sesión | Qué produjiste en tu proyecto | Dónde queda en el producto |
|---|---|---|
| S1-S4 | Interfaz web nativa, formularios y validación en el cliente. | Base visual y experiencia de usuario. |
| S6-S7 | Proyecto Spring Boot + Bootstrap, capas, DAO con JDBC y JPA, CRUD. | Arquitectura y persistencia. |
| S8-S9 | Validación, manejo de errores, objetos relacionados. | Calidad de datos y módulos de catálogo. |
| S10 | Operación cabecera–detalle transaccional, consultas y reportes. | Módulo central del dominio y reportes. |
| S11 | Comparación con otros frameworks MVC y stacks. | Decisiones de arquitectura (sustentación). |
| S13 | Usuarios con hash, roles, login, rutas protegidas, sesiones. | Control de acceso. |
| S14 | Consultas según el usuario, pruebas automáticas, incidencias, versión candidata. | Integración y pruebas. |

## 3. Evaluación teórico-práctica (S13-S14)

Individual, de 40 minutos, al inicio de la sesión. El docente puede tomarla escrita, en Quizizz o mixta (preguntas más un ejercicio sobre código impreso o en pantalla).

**Tabla 2. Temario**

| Sesión | Tema | Qué puede evaluar el docente |
|---|---|---|
| S13 | Autenticación y sesiones | Diferencia entre autenticación, autorización y sesión; cookie `JSESSIONID`; expiración; quién procesa `POST /login`. |
| S13 | Contraseñas | Hash frente a cifrado; sal y costo de BCrypt; por qué el mensaje de error no dice qué campo falló. |
| S13 | Autorización | Leer un `SecurityFilterChain` y decir qué recibe cada usuario en una ruta (200, 302 o 403); orden de las reglas; ocultar frente a proteger. |
| S13 | CSRF e interceptores | Para qué sirve el token; cuándo Thymeleaf lo agrega solo; diferencia entre filtro e interceptor. |
| S14 | Control por dato | Por qué una regla por ruta no protege un registro; filtrar con `Authentication`/`Principal`; asignación masiva (`setDisallowedFields`). |
| S14 | Pruebas | Unitaria, de contrato y funcional web; `MockMvc` con `springSecurity()`, `@WithMockUser`, `formLogin()`, `csrf()`. |
| S14 | Incidencias | Registrar, reproducir, clasificar por severidad, corregir y cubrir con una prueba. |

<!-- Cada pregunta se ancla en un ejercicio real del "3. Aplica". -->
Preguntas de referencia:

1. Con la configuración de BomStart (S13, paso 3.4), ¿qué recibe un vendedor en `GET /productos`, `GET /productos/nuevo` y `POST /productos/3/eliminar` sin token? Justifica cada una.
2. Explica qué contiene `$2a$10$jXqdSdWk0WM8WMhVlBLj8.Bx3...` y cómo se compara con la contraseña escrita al iniciar sesión.
3. Escribe la verificación que impide a un vendedor abrir la venta de otro (S14, paso 3.3) y di qué página ve.
4. Completa una prueba con `MockMvc` que demuestre que un vendedor recibe 403 en `/reportes/ventas`.
5. Clasifica por severidad tres incidencias dadas y di cuál se corrige primero.

Para practicar, usa el simulacro del laboratorio interactivo de S15.

## 4. Sustentación del Sistema Web MVC Empresarial

### 4.1 Distribución del tiempo

**Tabla 3. Distribución de tiempo por equipo**

| Momento | Tiempo | Propósito |
|---|---:|---|
| Pitch | 1 min | Problema, usuarios y valor del sistema. |
| Presentación técnica | 7 min | Arquitectura por capas, DAO (JDBC y ORM), modelo de datos, seguridad y decisiones; comparación con otro framework (S11). |
| Demo técnica | 7 min | El guion de S14: un flujo por rol, un caso de error, un acceso denegado, el reporte y las pruebas en verde. |
| Preguntas individuales | 5 min por integrante | Verificar dominio y aporte propio sobre el código. |

### 4.2 Guion mínimo de la demo

1. Iniciar sesión con el rol operativo (vendedor o equivalente): registrar la operación cabecera–detalle, ver solo sus registros e intentar abrir un reporte (403).
2. Intentar abrir un registro ajeno cambiando el número en la URL (403).
3. Iniciar sesión como administrador: un CRUD con error de validación y de regla de negocio, el reporte con filtro de fechas y la administración de usuarios.
4. Cambiar la implementación del DAO (`jdbc` ↔ `jpa`), reiniciar y mostrar que todo sigue funcionando.
5. Ejecutar `./mvnw test` y mostrar las pruebas en verde.
6. Mostrar el registro de incidencias y una corrección con su prueba.

### 4.3 Entregables obligatorios

**Tabla 4. Entregables obligatorios**

| Entregable | Evidencia mínima | Criterio de aceptación |
|---|---|---|
| Sistema ejecutable | Rama principal con la etiqueta `v1.0` (después de `v1.0-rc`). | Arranca con `demo` y `dev`, con `jdbc` y `jpa`, y las pruebas pasan. |
| Producto de unidad | `lp1-producto.md` adaptado al dominio del equipo. | Coherente con el sílabo y con lo ejecutable. |
| Repositorio y documentación | README, diagrama entidad-relación, `INCIDENCIAS.md`, topics académicos y documentación publicada. | Reproducible por otra persona. |
| Sustentación individual | Video pitch (1-3 min) y defensa. | Autoría demostrada con commits propios. |

Criterios mínimos de aceptación:

- El sistema arranca en el aula sin depender de la laptop de un solo integrante (repositorio clonado y ejecutado en vivo).
- Hay al menos dos roles y ninguna ruta ni registro accesible sin permiso.
- Las pruebas automáticas están en verde.
- Cada integrante responde individualmente al menos una pregunta de la Tabla 2 sobre el código del equipo.

### 4.4 Preguntas individuales de referencia

1. Muestra en el código dónde se decide qué ve cada rol en el menú y dónde se protege de verdad.
2. ¿Qué pasa en la base de datos si falla la tercera línea de tu operación cabecera–detalle?
3. Explica una consulta de tu reporte y cómo se filtra según el usuario.
4. ¿Qué cambió en tu proyecto por una incidencia que registraste?
5. ¿Qué parte del sistema hiciste tú? Muéstrala en los commits.

La guía general de sustentación del proyecto integrador está en [`guia-sustentacion.md`](../../proyecto-integrador/u3/guia-sustentacion.md) y la lista de verificación final en [`checklist-final.md`](../../proyecto-integrador/u3/checklist-final.md).

## 5. Rúbrica de evaluación

La ponderación de la evaluación teórico-práctica y de la sustentación, y la rúbrica (criterios cita literal del sílabo), viven en [`lp1-producto.md`](../../proyecto-integrador/u3/lp1-producto.md); no se duplican aquí.
