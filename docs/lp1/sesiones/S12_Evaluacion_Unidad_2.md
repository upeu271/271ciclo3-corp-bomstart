# S12 - Evaluación de la Unidad II

[🧩 Practicar con el laboratorio interactivo de S12](../interactivo/s12/index.html){ .md-button .md-button--primary target=_blank }

## 1. Propósito de la evaluación

Esta sesión no enseña contenido nuevo: cierra la Unidad II de **Lenguaje de Programación I**. Tiene dos partes:

1. **Examen práctico individual (3 h):** cada estudiante recibe una tabla de base de datos, distinta para cada uno, y construye su CRUD completo con Spring Boot y, si el docente trabajó otro framework en S11, también con ese framework.
2. **Presentación y sustentación del producto del equipo:** la Aplicación Web MVC del proyecto integrador, con DAO (JDBC y ORM), CRUD validado, objetos relacionados y una operación del dominio con cabecera–detalle, consultas y reportes.

El sílabo (sesión 12) pide exactamente estas dos partes. El examen demuestra de forma individual y en el aula lo que cada estudiante sabe hacer; la sustentación demuestra el producto que el equipo construyó entre S6 y S11.

## 2. Producto evaluado

Del sílabo, el producto de la Unidad II es:

> Aplicación Web MVC con persistencia mediante DAO (JDBC y ORM), CRUD validado, objetos relacionados, una operación del dominio con cabecera–detalle, consultas y reportes.

El producto completo y su rúbrica viven en [`lp1-producto.md`](../../proyecto-integrador/u2/lp1-producto.md). La referencia del docente es BomStart en [`lp1/u2-bomstart-spring`](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring).

### Lo que acumulaste sesión por sesión

**Tabla 1. De la sesión a lo que se evalúa**

| Sesión | Qué practicaste | Dónde se evalúa |
|---|---|---|
| S6 | Frameworks CSS, frontend y backend; proyecto Spring Boot + Bootstrap; primer listado. | Examen: proyecto y listado. Sustentación: arquitectura. |
| S7 | Modelo, DAO con JDBC y JPA, servicio, controlador, formularios, CRUD, PRG. | Examen: núcleo del CRUD. Sustentación: DAO intercambiable. |
| S8 | Bean Validation, reglas de negocio, `@ControllerAdvice`, páginas 404 y 409, mensajes. | Examen: validación y errores. |
| S9 | `@ManyToOne`, claves foráneas, JOIN, combos, reglas de asociación. | Sustentación: objetos relacionados. |
| S10 | Venta cabecera–detalle, `@Transactional`, stock atómico, consultas y reportes. | Sustentación: operación del dominio y reportes. |
| S11 | Arquitectura MVC en otros frameworks y stacks; CRUD en otro framework (ruta A) o mejora de Spring Boot (ruta B). | Examen: CRUD en el otro framework (si hubo ruta A). Sustentación: comparación. |

## 3. Examen práctico: el CRUD de una tabla asignada

### 3.1 Reglas

**Tabla 2. Condiciones del examen práctico**

| Aspecto | Condición |
|---|---|
| Modalidad | Individual, presencial, en el laboratorio. |
| Duración | 3 h, sin prórroga. Si el docente trabajó otro framework en S11: 2 h para Spring Boot y 1 h para el otro framework. |
| Insumo | El caso asignado del banco de tablas (sección 3.3): nombre de la tabla, campos, tipos y reglas. Cada estudiante recibe un caso distinto. |
| Punto de partida | Proyecto nuevo desde Spring Initializr (o el generador del otro framework). No se parte de BomStart ni del proyecto del equipo. |
| Base de datos | MySQL de Laragon (perfil `dev`) o H2 (perfil `demo`). La tabla se crea con JPA (`ddl-auto`) o con un `schema.sql`, y se cargan al menos 5 registros de ejemplo con `import.sql` o `data.sql`. |
| Consulta | Documentación oficial de Spring, Thymeleaf, Bootstrap (y del otro framework) y tus propios proyectos de S6 a S11. No se permiten herramientas de IA ni generadores de CRUD. |
| Entrega | Carpeta `ApellidoNombre_Caso##` con el proyecto (sin `target/` ni `vendor/`), comprimida en `.zip` y subida al aula virtual antes del cierre, y commit en tu repositorio. |

### 3.2 Requisitos técnicos mínimos

El CRUD con Spring Boot debe cumplir todo lo siguiente:

1. **Estructura por capas** en paquetes: `models`, `dao`, `services`, `controller` (y `repository` si usas JPA).
2. **Modelo** con los campos del caso, sus tipos correctos (`BigDecimal` para importes, `LocalDate` para fechas, `Boolean` o un `enum` donde corresponda) y sus anotaciones JPA.
3. **DAO**: una interfaz con `listar`, `buscarPorId`, `guardar`, `eliminar` y la consulta de unicidad, con **al menos una implementación** (JDBC o JPA). Las dos implementaciones, seleccionables con `bomstart.persistencia` (o la propiedad que elijas), alcanzan el nivel A del criterio 2.
4. **Servicio** con las reglas del caso (unicidad y la regla de negocio indicada).
5. **Controlador** con listar, nuevo, editar, guardar y eliminar; eliminar con `POST`, nunca con un enlace `GET`; patrón PRG con mensaje flash.
6. **Vistas Thymeleaf + Bootstrap** con un layout común (fragmentos): listado en tabla responsive, formulario con los tipos de `input` adecuados y confirmación antes de eliminar.
7. **Validación** con Bean Validation (`@Valid` + `BindingResult`) que muestra los errores junto a cada campo, más la regla de unicidad desde el servicio.
8. **Manejo de errores**: un id inexistente muestra una página 404 propia (`@ControllerAdvice`), no la página de error por defecto.
9. **Búsqueda o filtro** en el listado: un campo de texto o un combo que filtre por el campo indicado en el caso, con consulta parametrizada.
10. Arranca con `./mvnw spring-boot:run` (o desde IntelliJ) sin errores y con los datos de ejemplo cargados.

Si el docente trabajó otro framework en S11 (ruta A), en la hora final repites el CRUD de la misma tabla en ese framework con: modelo y migración (o tabla existente), rutas, controlador, listado, formulario, validación de los campos obligatorios y de la unicidad, y eliminación con `POST`/`DELETE`.

### 3.3 Banco de tablas

El docente asigna un caso por estudiante (puede sortearlo con el laboratorio de S12). Todas las tablas tienen `id` autoincremental, que no se lista en la tabla.

**Tabla 3. Banco de tablas del examen**

| Caso | Tabla | Campos (tipo y regla) | Regla de negocio | Filtro del listado |
|---:|---|---|---|---|
| 01 | `clientes` | dni (8 dígitos, único), nombres (3-60), correo (email), telefono (9 dígitos, empieza en 9), fecha_registro (fecha, no futura), activo (sí/no) | No se elimina un cliente activo: primero se desactiva. | Texto en nombres o DNI |
| 02 | `proveedores` | ruc (11 dígitos, empieza en 10 o 20, único), razon_social (3-80), contacto (3-60), telefono (9 dígitos), rubro (lista: Abarrotes, Bebidas, Lácteos, Limpieza), activo | Un proveedor inactivo no se puede editar salvo para reactivarlo. | Combo de rubro |
| 03 | `empleados` | codigo (EMP-000, único), nombres (3-60), cargo (lista: Cajero, Almacenero, Supervisor), sueldo (930.00 a 20 000.00), fecha_ingreso (fecha, no futura), activo | El sueldo de un Supervisor no puede ser menor que 2 000.00. | Combo de cargo |
| 04 | `marcas` | nombre (2-40, único sin importar mayúsculas), pais_origen (3-40), sitio_web (URL, opcional), activa | No se puede guardar una marca con el mismo nombre en otra capitalización. | Texto en nombre |
| 05 | `almacenes` | codigo (ALM-00, único), nombre (3-50), direccion (5-120), capacidad_m3 (1 a 10 000, entero), refrigerado (sí/no) | Un almacén refrigerado debe tener capacidad de al menos 20 m³. | Sí/no refrigerado |
| 06 | `unidades_medida` | abreviatura (1-5, mayúsculas, única), nombre (3-30), tipo (lista: Peso, Volumen, Unidad), factor_base (decimal > 0) | Solo puede haber una unidad con factor 1 por tipo. | Combo de tipo |
| 07 | `metodos_pago` | codigo (3 letras, único), nombre (3-40), comision_pct (0.00 a 15.00), requiere_referencia (sí/no), activo | El método "EFE" (efectivo) no puede tener comisión. | Sí/no activo |
| 08 | `sucursales` | codigo (SUC-00, único), nombre (3-50), ciudad (3-40), telefono (9 dígitos), fecha_apertura (fecha), activa | Dos sucursales no pueden tener el mismo nombre en la misma ciudad. | Texto en ciudad |
| 09 | `cajas` | numero (1 a 99, único), sucursal (3-50), monto_apertura (0.00 a 5 000.00), estado (lista: Abierta, Cerrada), fecha_apertura (fecha y hora) | No se elimina una caja abierta. | Combo de estado |
| 10 | `promociones` | codigo (PROMO-000, único), descripcion (5-100), descuento_pct (1 a 80), fecha_inicio, fecha_fin (fechas), activa | La fecha de fin no puede ser anterior a la de inicio. | Sí/no activa |
| 11 | `transportistas` | ruc (11 dígitos, único), razon_social (3-80), placa (formato ABC-123, única), capacidad_kg (100 a 30 000), activo | Un transportista con capacidad menor que 1 000 kg no puede tener placa que empiece con T. | Texto en razón social |
| 12 | `bancos` | codigo (3 dígitos, único), nombre (3-60), siglas (2-10, mayúsculas), cuenta_soles (14 a 20 dígitos), activo | Las siglas no se repiten. | Texto en nombre o siglas |
| 13 | `cupones` | codigo (8 caracteres alfanuméricos, único), monto (1.00 a 500.00), minimo_compra (decimal), vence (fecha), usado (sí/no) | El monto del cupón no puede superar el mínimo de compra. | Sí/no usado |
| 14 | `turnos` | nombre (3-30, único), hora_inicio, hora_fin (horas), dias (lista: L-V, L-S, Fines de semana), activo | La hora de fin debe ser posterior a la de inicio. | Combo de días |
| 15 | `impuestos` | codigo (3-10, mayúsculas, único), nombre (3-50), tasa_pct (0.00 a 100.00), vigente_desde (fecha), activo | Solo un impuesto con código IGV puede estar activo. | Sí/no activo |
| 16 | `zonas_reparto` | codigo (ZON-00, único), nombre (3-40), distrito (3-40), costo_envio (0.00 a 50.00), tiempo_min (10 a 240) | Un reparto con costo 0 no puede tardar más de 60 minutos. | Texto en distrito |
| 17 | `devoluciones_motivo` | codigo (DEV-00, único), descripcion (5-100), requiere_aprobacion (sí/no), dias_maximo (1 a 30), activo | Un motivo que no requiere aprobación no puede superar 7 días. | Sí/no requiere aprobación |
| 18 | `vehiculos` | placa (ABC-123, única), marca (2-30), modelo (2-30), anio (1990 al año actual), kilometraje (0 a 999 999), operativo | El año no puede ser posterior al año actual. | Texto en marca o placa |
| 19 | `cursos_capacitacion` | codigo (CAP-000, único), nombre (5-80), horas (1 a 120), fecha (fecha), modalidad (lista: Presencial, Virtual), cupos (1 a 50) | Un curso virtual puede tener hasta 50 cupos; uno presencial, hasta 25. | Combo de modalidad |
| 20 | `reclamos` | numero (REC-0000, único), cliente (3-60), detalle (10-300), fecha (fecha, no futura), estado (lista: Abierto, En proceso, Cerrado) | Un reclamo cerrado no se puede editar. | Combo de estado |

### 3.4 Estrategia sugerida de tiempo

**Tabla 4. Distribución sugerida de las 3 h (solo Spring Boot)**

| Tiempo | Paso | Producto |
|---:|---|---|
| 10 min | Leer el caso; anotar tipos, reglas y nombres de clases. | Caso anotado. |
| 15 min | Proyecto en Initializr, `application.properties`, perfiles y datos de ejemplo. | El proyecto arranca y crea la tabla. |
| 25 min | Modelo con anotaciones JPA y Bean Validation. | Entidad completa. |
| 25 min | DAO (interfaz + una implementación) y servicio con las reglas. | Capa de datos y negocio. |
| 25 min | Controlador y listado con layout. | Listado con datos de ejemplo. |
| 30 min | Formulario nuevo/editar con errores por campo, guardar con PRG, eliminar con modal. | CRUD completo. |
| 15 min | Página 404 con `@ControllerAdvice` y filtro del listado. | Errores y búsqueda. |
| 20 min | Segunda implementación del DAO (si te alcanza) y pruebas manuales de cada regla. | Nivel A del criterio 2. |
| 15 min | Revisión final, `.zip` sin `target/` y commit. | Entrega. |

Si hay un segundo framework, comprime los pasos de Spring en 2 h (deja la segunda implementación del DAO como opcional) y usa la hora final para el otro framework.

Practica esta secuencia con el sorteo de casos, el temporizador y la lista de verificación del laboratorio interactivo de S12.

## 4. Presentación y sustentación del producto del equipo

### 4.1 Qué se presenta

Cada equipo dispone de **10 minutos** de demostración y **5 minutos** de preguntas, sobre su propio proyecto (no BomStart):

1. **Pitch** (1 min): qué problema resuelve el sistema y para quién.
2. **Arquitectura** (2 min): capas, el DAO con sus dos implementaciones (cambiando la propiedad en vivo) y el diagrama entidad-relación.
3. **CRUD validado** (2 min): un registro con errores de validación y de regla de negocio, y la página 404.
4. **Objetos relacionados** (1 min): el combo, el listado con JOIN y la regla de asociación (no eliminar un padre con hijos).
5. **Operación cabecera–detalle** (2 min): registrar una operación de varias líneas y mostrar que, si una línea falla, no queda nada a medias.
6. **Consultas y reportes** (2 min): un reporte con filtro de fechas y agregaciones.

### 4.2 Preguntas de sustentación

El docente elige a un integrante para cada pregunta. Algunos ejemplos:

1. ¿Qué cambia si `bomstart.persistencia` (o tu propiedad) vale `jdbc` en lugar de `jpa`? ¿Qué no cambia?
2. ¿Dónde se valida el formato de un campo y dónde la regla de unicidad? ¿Por qué en lugares distintos?
3. Muestra el SQL que genera tu JOIN en JDBC y explica el alias de cada columna.
4. ¿Por qué el precio del detalle se toma de la base de datos y no del formulario?
5. ¿Qué pasaría si quitas `@Transactional` del método que registra la operación cabecera–detalle?
6. Explica una consulta de tu reporte: qué agrupa, qué suma y cómo se filtra por fechas.
7. ¿En qué framework de S11 harías este mismo sistema y qué cambiaría?

### 4.3 Entrega del equipo

Antes de la sesión, el repositorio del equipo debe tener: el código en la rama principal, el diagrama entidad-relación, un README con cómo ejecutar el proyecto con los perfiles `demo` y `dev`, las capturas de cada módulo y los commits de todos los integrantes.

## 5. Rúbrica de evaluación

La ponderación del examen práctico y de la sustentación, y sus rúbricas, viven en [`lp1-producto.md`](../../proyecto-integrador/u2/lp1-producto.md); no se duplican aquí.
