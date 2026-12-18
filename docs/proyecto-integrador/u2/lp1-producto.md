# Lenguaje de Programación I - Producto de Unidad 2

**Plantilla-ejemplo del producto.** La estructura es exigible; el contenido se adapta al dominio del equipo.

## Producto

**Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes**

Del sílabo: *Aplicación Web MVC ejecutable y conectada, con CRUD validado, presentación consistente, objetos relacionados, operación cabecera–detalle, consultas y reportes persistidos mediante DAO (JDBC y ORM); y CRUD de la tabla asignada con Spring Boot y, si el docente trabajó otro framework en S11, también con ese framework.*

El producto se evalúa en S12 de dos formas:

1. **Examen práctico individual** de 3 h: el CRUD de una tabla asignada, distinta para cada estudiante, con Spring Boot y, si el docente trabajó otro framework en S11, también con ese framework. Las reglas y el banco de tablas están en la [guía de S12](../../lp1/sesiones/S12_Evaluacion_Unidad_2.md).
2. **Presentación y sustentación** de la aplicación del equipo.

La referencia del docente es BomStart en [`lp1/u2-bomstart-spring`](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring).

## 1. Componentes del producto

**Tabla 1. Componentes mínimos de la aplicación del equipo**

| Componente | Rol | Sesión |
|---|---|---|
| Proyecto Spring Boot + Thymeleaf + Bootstrap con perfiles `demo` (H2) y `dev` (MySQL) | Base ejecutable y conectada. | S6 |
| Capas `models`, `dao`, `services`, `controller`, vistas con layout | Arquitectura MVC por capas. | S6-S7 |
| DAO con dos implementaciones (JDBC y JPA) seleccionables por propiedad | Persistencia intercambiable. | S7 |
| CRUD de la entidad principal con PRG y confirmación al eliminar | Operaciones básicas. | S7 |
| Bean Validation, reglas de negocio en el servicio, `@ControllerAdvice` con 404 y 409 | Validación y manejo de errores. | S8 |
| Entidad relacionada con `@ManyToOne`, JOIN en JDBC, combo y regla de asociación | Objetos relacionados. | S9 |
| Operación cabecera–detalle con `@Transactional`, cálculos en el servidor y consistencia de stock o saldo | Operación del dominio. | S10 |
| Consulta con filtro y un reporte con agregaciones (`GROUP BY`, `SUM`) | Consultas y reportes. | S10 |
| Comparación de la arquitectura con otro framework o stack | Visión de otros frameworks MVC. | S11 |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    subgraph EQ["Aplicación del equipo (sustentación)"]
        V["Vistas Thymeleaf + Bootstrap"] --> C["Controladores<br/>PRG · @Valid · @ControllerAdvice"]
        C --> S["Servicios<br/>reglas · @Transactional"]
        S --> D["DAO"]
        D --> J["JDBC (JdbcTemplate)"]
        D --> O["ORM (JPA)"]
        J --> B[("MySQL / H2")]
        O --> B
    end
    subgraph EX["Examen individual (3 h)"]
        T["Tabla asignada"] --> CS["CRUD con Spring Boot"]
        T -.->|"si hubo ruta A en S11"| CF["CRUD en el otro framework"]
    end
    EQ --> N["Nota del producto U2"]
    EX --> N
```

## 2. Rúbrica de evaluación

### 2.1 Ponderación del producto U2

**Tabla 2. Composición de la nota del producto U2 (20 % de la nota final del curso, según el sílabo)**

| Parte | Peso dentro del producto |
|---|---:|
| Examen práctico individual: CRUD de la tabla asignada | 60 % |
| Presentación y sustentación de la aplicación del equipo | 40 % |

Si el docente trabajó otro framework en S11 (ruta A), la nota del examen práctico se compone así: CRUD con Spring Boot 70 % y CRUD en el otro framework 30 %. Si no, el examen práctico es solo el CRUD con Spring Boot.

### 2.2 Rúbrica del examen práctico con Spring Boot

<!-- Los criterios se copian carácter por carácter del sílabo; toda desviación se justifica en prosa. -->
**Tabla 3. Rúbrica del CRUD con Spring Boot**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Proyecto, capas y modelo* | 15 | CE Programación-N2 | Proyecto arranca con datos de ejemplo; paquetes por capa; modelo con todos los campos, tipos correctos y anotaciones JPA. | Un detalle en tipos o paquetes. | Arranca, pero mezcla capas o tiene campos con tipos incorrectos. | No arranca. | |
| 2. DAO y servicio* | 25 | CE Programación-N2 | Interfaz DAO con dos implementaciones (JDBC y JPA) seleccionables por propiedad; servicio con unicidad y la regla del caso. | Una implementación del DAO completa y el servicio con las dos reglas. | Una implementación; falta una regla. | Acceso a datos desde el controlador o sin reglas. | |
| 3. Controlador, vistas y CRUD* | 25 | CE Programación-N2 | Listar, nuevo, editar, guardar y eliminar funcionan; PRG con mensaje; eliminar con `POST` y confirmación; layout común y tabla responsive. | Un detalle (falta un mensaje o la confirmación). | Falta una operación o eliminar con `GET`. | CRUD incompleto en dos o más operaciones. | |
| 4. Validación y manejo de errores* | 20 | CE Programación-N2 | Bean Validation con errores junto a cada campo; regla de unicidad y del caso desde el servicio; 404 propia con `@ControllerAdvice`. | Falta la 404 o un error no se muestra junto al campo. | Solo validación del navegador o solo algunas reglas. | Sin validación en el servidor. | |
| 5. Consulta parametrizada y entrega* | 15 | CE Programación-N2 | Filtro del caso con consulta parametrizada; entrega a tiempo, sin `target/`, con nombre correcto y commit. | Filtro funcionando con un detalle de entrega. | Filtro en memoria o concatenando SQL. | Sin filtro o entrega fuera de tiempo. | |

\* Agregado manual: los criterios del examen desglosan los criterios 2, 3, 6 y 8 del sílabo para la tabla asignada.

Nota del CRUD con Spring Boot = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

### 2.3 Rúbrica del CRUD en el otro framework (solo si hubo ruta A en S11)

**Tabla 4. Rúbrica del CRUD en el otro framework**

| Criterio | Peso | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---:|
| 1. Modelo, migración y rutas* | 30 | Modelo y migración (o tabla existente) correctos; rutas del CRUD completas. | Un detalle. | Rutas incompletas. | No arranca. | |
| 2. CRUD y vistas* | 40 | Las cinco operaciones funcionan con layout y PRG; eliminar con `POST`/`DELETE`. | Falta un detalle. | Falta una operación. | Dos o más operaciones faltan. | |
| 3. Validación* | 30 | Campos obligatorios, formatos y unicidad validados en el servidor con errores por campo. | Falta una regla. | Solo campos obligatorios. | Sin validación en el servidor. | |

\* Agregado manual.

Nota del examen práctico = 0.70 × CRUD Spring Boot + 0.30 × CRUD en el otro framework = ____ / 20 (o solo la nota del CRUD con Spring Boot si no hubo ruta A).

### 2.4 Rúbrica de la sustentación del equipo

**Tabla 5. Rúbrica de la presentación y sustentación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Implementa un CRUD mediante modelos, DAO (JDBC y ORM), servicios, controladores, formularios y vistas. | 20 | CE Programación-N2 | Demuestra el cambio de implementación del DAO en vivo y el CRUD completo. | DAO con dos implementaciones, sin demostrar el cambio. | Una implementación del DAO. | CRUD incompleto. | |
| 2. Aplica transversalmente validaciones, manejo de errores, mensajes y presentación responsive. | 15 | CE Programación-N2 | Validación por campo, reglas de negocio, 404/409 y vistas responsive en todos los módulos. | En la mayoría de módulos. | Solo en el CRUD principal. | Sin validación en el servidor. | |
| 3. Gestiona objetos relacionados y sus reglas de asociación. | 15 | CE Programación-N2 | Relación con combo, JOIN en JDBC y regla de asociación demostrada. | Falta un elemento. | Relación sin reglas. | Sin relación. | |
| 4. Implementa una operación del dominio con cabecera–detalle, cálculos, consistencia y persistencia atómica. | 20 | CE Programación-N2 | Operación de varias líneas, totales en el servidor y rollback demostrado. | Funciona sin demostrar el rollback. | Cabecera–detalle sin transacción o con cálculos en el cliente. | Sin operación cabecera–detalle. | |
| 5. Construye consultas parametrizadas, filtros, ordenamiento, agregaciones y reportes en vistas MVC. | 15 | CE Programación-N2 | Reporte con rango de fechas, agregaciones y ranking en las dos implementaciones del DAO. | Reporte con un detalle faltante. | Solo filtros sin agregaciones. | Sin consultas. | |
| 6. Sustentación | 15 | CG | Todos los integrantes responden con precisión; pitch claro; repositorio y documentación completos. | Respuestas correctas con imprecisiones. | Solo algunos integrantes responden. | No sustentan. | |

Los criterios 1 a 5 se copian del sílabo (criterios 2 a 6 de la Unidad 2). El criterio 1 del sílabo (frameworks y primer listado) se evalúa dentro del examen práctico (criterio 1 de la Tabla 3) y el criterio 7 (comparación con otros frameworks) en la pregunta de sustentación correspondiente.

Nota de la sustentación = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

Nota del producto U2 = 0.60 × examen práctico + 0.40 × sustentación = ____ / 20.

Los pesos de las tablas 2 a 5 son los definidos por el docente para el producto U2; el sílabo fija el peso del producto (20 %) y el de la evaluación de sesiones (5 %).

**Tabla 6. Subaspectos de la sustentación**

| Subaspecto | Qué observa |
|---|---|
| 1. Aporte individual | Cada integrante demuestra lo que construyó. |
| 2. Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| 3. Presentación personal y actitud | Puntualidad, vestimenta adecuada, actitud profesional, honestidad y coherencia con los valores institucionales. |
| 4. Repositorio y estándares | Topics académicos, organización y commits ([guía](../index.md)). |
| 5. MkDocs o equivalente | Documentación publicada, navegable y alineada. |
| 6. Pitch o demo ejecutiva | Introducción breve del producto y su avance. |

**Tabla 7. Lista de verificación rápida del examen (para el docente, al revisar cada entrega)**

| Verificación | Cómo |
|---|---|
| Arranca | `./mvnw spring-boot:run` (o IntelliJ) y abrir el listado: aparecen los datos de ejemplo. |
| Capas | Ningún controlador usa `JdbcTemplate` ni un repositorio directamente. |
| DAO | Cambiar la propiedad de persistencia y reiniciar: el CRUD sigue funcionando. |
| Validación | Guardar el formulario vacío y con un formato inválido: errores junto a cada campo. |
| Reglas | Probar la unicidad (guardar un duplicado) y la regla del caso. |
| 404 | Abrir `/<tabla>/9999/editar`: página 404 propia. |
| Eliminar | Inspeccionar el botón: es un formulario `POST` y pide confirmación. |
| Filtro | Usar el filtro del caso; en el código, la consulta usa parámetros (`?` o `:param`). |
| Sin IA ni generadores | El código es coherente con el estilo del estudiante en S6 a S11. |

## 3. Trazabilidad

**Tabla 8. Criterios del sílabo y cómo se evalúan**

| Criterio del sílabo (Unidad 2) | Cómo se evalúa |
|---|---|
| 1. Diferencia frameworks CSS, frontend y backend, y crea un proyecto Web MVC con Spring Boot y Bootstrap conectado a la base de datos, demostrando el flujo completo con un primer listado. | Examen práctico, criterio 1. |
| 2. Implementa un CRUD mediante modelos, DAO (JDBC y ORM), servicios, controladores, formularios y vistas. | Examen práctico, criterios 2 y 3; sustentación, criterio 1. |
| 3. Aplica transversalmente validaciones, manejo de errores, mensajes y presentación responsive. | Examen práctico, criterio 4; sustentación, criterio 2. |
| 4. Gestiona objetos relacionados y sus reglas de asociación. | Sustentación, criterio 3. |
| 5. Implementa una operación del dominio con cabecera–detalle, cálculos, consistencia y persistencia atómica. | Sustentación, criterio 4. |
| 6. Construye consultas parametrizadas, filtros, ordenamiento, agregaciones y reportes en vistas MVC. | Examen práctico, criterio 5; sustentación, criterio 5. |
| 7. Compara la arquitectura MVC de Spring Boot con la de otros frameworks y stacks web. | Sustentación, criterio 6 (pregunta sobre S11); CRUD en el otro framework si hubo ruta A. |
| 8. Implementa individualmente, en 3 horas, el CRUD de una tabla asignada con Spring Boot y, si el docente trabajó otro framework en S11, también con ese framework. | Examen práctico completo (tablas 3 y 4). |

El producto de esta unidad es la base del Sistema Web MVC Empresarial de la Unidad 3: se le agregan autenticación, autorización por roles, integración de módulos y pruebas.
