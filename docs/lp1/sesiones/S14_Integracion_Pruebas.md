# S14 - Integración, pruebas y refinamiento del sistema

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S14](../interactivo/s14/index.html){ .md-button .md-button--primary target=_blank } [📦 Código de ejemplo BomStart Spring](https://github.com/upeu271/271ciclo3-corp-bomstart/tree/main/lp1/u2-bomstart-spring){ .md-button target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

BomStart ya tiene catálogo, ventas, reportes y control de acceso. Pero cada módulo se construyó en una sesión distinta y nadie probó todavía el sistema **completo** con usuarios reales: ¿puede un vendedor ver las ventas de otro?, ¿puede registrar una venta a nombre de otro?, ¿funciona el botón Eliminar después de activar la seguridad? Hoy integras los módulos, proteges las consultas y los reportes según el usuario activo, pruebas los flujos completos (a mano y con **pruebas automáticas**), registras cada **incidencia** que encuentres, la corriges y preparas la **versión candidata** que presentarás en S15.

### 1.2 Índice

1. Integrar: los módulos funcionando juntos.
2. Proteger las consultas según el usuario activo.
3. Probar flujos completos: manuales y automáticos.
4. Registrar incidencias y corregirlas.
5. La versión candidata y el guion de demostración.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Integrar** los módulos del sistema web MVC, **protegiendo** las consultas y los reportes según el usuario o rol activo, **verificar** los flujos completos con pruebas funcionales manuales y automáticas, y **registrar y corregir** las incidencias encontradas.

### 1.4 Producto de sesión

Versión candidata de BomStart: el vendedor consulta solo sus ventas y no abre comprobantes ajenos; la venta se registra a nombre del usuario de la sesión; `SeguridadWebTests` (MockMvc con la cadena de filtros real, `@WithMockUser`, `formLogin()` y `csrf()`) y el contrato de usuarios para JDBC y JPA; `INCIDENCIAS.md` con cinco incidencias reproducidas, corregidas y cubiertas por una prueba; guion de demostración.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Tener S13 funcionando con dos roles. Listar los flujos principales del sistema del equipo. | Laboratorio interactivo S14, sección 1. |
| Clase presencial | El docente prueba BomStart como un usuario malicioso, registra lo que encuentra, lo corrige y escribe la prueba que lo cubre. Cada equipo repite el ciclo con su sistema. | Pasos 3.1 a 3.6 de esta guía; laboratorio interactivo S14, secciones 2 a 4. |
| Evaluación formativa | Registro de incidencias, pruebas automáticas en verde y guion de demostración de la versión candidata. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: el número en la URL

En una cadena de farmacias (caso hipotético), cada vendedor veía en el sistema "sus" comisiones en `/comisiones/1534`. Un vendedor curioso cambió el número a 1533 y vio las comisiones de su compañero; luego probó otros números y vio las de toda la empresa. El menú solo le mostraba las suyas, el login funcionaba y las contraseñas tenían hash. Nadie había probado qué pasaba si alguien escribía la URL a mano. Es el riesgo número uno de la lista OWASP: **control de acceso roto**.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. ¿Qué regla de S13 protege `/reportes/**`? ¿Protege también una venta concreta?

**Comprensión**

1. ¿Por qué una regla por ruta no basta para proteger "las ventas de cada vendedor"?
2. ¿Qué gana un equipo al escribir una prueba automática por cada incidencia corregida?

### 1.7 Ubicación en el curso

- Unidad: U3 - Proyecto Integrador Web MVC.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Sistema Web MVC Empresarial con consultas, reportes, control de acceso, módulos integrados, pruebas y sustentación técnica.
- Avance del producto en esta sesión: integración, protección de consultas por usuario, pruebas e incidencias; versión candidata.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["U2: Aplicación Web MVC con DAO,<br/>cabecera–detalle y reportes"] --> B["S13: Autenticación, autorización y sesiones"] --> C["S14: Integración, pruebas y refinamiento"] --> D["S15: Evaluación U3"] --> E["S16: Continuación de la evaluación"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A,B done;
    class C today;
```

## 2. Explica

Tiempo: 30 min.

### 2.1 Dos niveles de control de acceso

**Tabla 2. Por ruta y por dato**

| Nivel | Pregunta | Dónde se resuelve en BomStart | Ejemplo |
|---|---|---|---|
| Por ruta (S13) | ¿Este rol puede usar esta función? | `SeguridadConfig` | Un vendedor no entra a `/reportes/**`. |
| Por dato (S14) | ¿Este usuario puede ver **este** registro? | Controlador o servicio, con el usuario de la sesión | Un vendedor no abre `/ventas/3` si la venta es de otro. |

La regla por ruta no conoce los datos: `/ventas/**` está permitida para los vendedores, y `/ventas/1` y `/ventas/3` son la misma ruta. Por eso, cada consulta que devuelve datos de un usuario debe filtrarse **con el usuario de la sesión** (`Authentication`, `Principal`), nunca con un parámetro que venga del navegador.

### 2.2 Tipos de prueba del sistema

**Tabla 3. Las pruebas de BomStart**

| Tipo | Qué verifica | Herramienta | Ejemplo |
|---|---|---|---|
| Unitaria | Una regla aislada. | JUnit + Bean Validation | `ProductoValidacionTests`: un código mal formado no pasa. |
| De contrato | Que JDBC y JPA cumplan lo mismo. | JUnit + `@SpringBootTest` (H2) | `ProductoServiceContrato`, `UsuarioServiceContrato`. |
| Funcional web (automática) | Un flujo HTTP completo con la seguridad real. | MockMvc + Spring Security Test | `SeguridadWebTests`: el vendedor recibe 403 en `/ventas/3`. |
| Funcional manual | Lo que ve y hace el usuario. | Navegador + casos de prueba | Registrar una venta y abrir el comprobante. |

**Figura 2. MockMvc pasa por la misma cadena de filtros**

```mermaid
flowchart LR
    T["Prueba JUnit<br/>@WithMockUser(vendedor)"] -->|"perform(get('/ventas/3'))"| F["Filtros de<br/>Spring Security"]
    F --> C["VentaController.ver"]
    C -->|"AccessDeniedException"| F
    F -->|"403"| T
```

### 2.3 El ciclo de una incidencia

**Figura 3. De la incidencia a la prueba que la cubre**

```mermaid
flowchart LR
    A["Encontrar<br/>(prueba manual)"] --> B["Registrar<br/>INC-XX"] --> C["Reproducir con<br/>una prueba en rojo"] --> D["Corregir"] --> E["Prueba en verde"] --> F["Cerrar la<br/>incidencia"]
```

Escribir la prueba **antes** de corregir demuestra que reproduce el problema (falla) y, después, que la corrección funciona (pasa). Si alguien rompe lo mismo más adelante, la prueba lo detecta.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** integrar y probar los módulos de BomStart, corregir los fallos y verificar el acceso autorizado a las funciones protegidas (Producto de la sesión en 1.4).

**Propósito de la actividad:** que el sistema completo funcione con usuarios reales y que cada corrección quede protegida por una prueba.

**Orientaciones metodológicas:** trabaja con dos navegadores (o una ventana de incógnito): admin en uno y vendedor en el otro.

**Actividades para realizar:**

- **3.1** Recorrer los flujos completos y registrar incidencias.
- **3.2** Filtrar las consultas por el usuario activo.
- **3.3** Proteger cada registro, no solo la ruta.
- **3.4** Automatizar las pruebas de acceso con MockMvc.
- **3.5** Probar las reglas de usuarios con JDBC y JPA.
- **3.6** Preparar la versión candidata.

### 3.1 Recorrer los flujos completos y registrar incidencias

Recorre cada flujo como cada rol y, además, como un usuario que intenta lo que no debe: escribir URLs a mano, cambiar números, enviar campos que el formulario no tiene. Registra cada hallazgo en `INCIDENCIAS.md`:

```markdown title="INCIDENCIAS.md (fragmento)"
| ID | Fecha | Módulo | Descripción | Pasos para reproducir | Esperado | Obtenido | Severidad | Corrección | Prueba que la cubre | Estado |
|---|---|---|---|---|---|---|---|---|---|---|
| INC-02 | 2027-06-07 | Ventas | Un vendedor veía la venta de otro cambiando el número en la URL. | Como vendedor, abrir /ventas/3. | 403. | Se mostraba la venta de admin. | Alta | ... | vendedorNoAbreLaVentaDeOtro | Cerrada |
```

En BomStart se encontraron cinco: el modal de eliminar sin token CSRF, la venta ajena por URL, el listado con ventas de todos, el vendedor falsificable desde el formulario y los botones de administración visibles para el vendedor.

**Producto del paso:** registro de incidencias con pasos para reproducir y severidad.

### 3.2 Filtrar las consultas por el usuario activo

```java title="controller/VentaController.java (fragmento)"
@GetMapping
public String listar(@RequestParam(required = false) LocalDate desde, @RequestParam(required = false) LocalDate hasta,
                     Authentication auth, Model model) {
    // ADMIN ve todas; VENDEDOR, solo las suyas. El usuario sale de la sesión, no de un parámetro.
    String vendedor = esAdmin(auth) ? null : auth.getName();
    List<Venta> lista = ventas.listar(desde, hasta, vendedor);   // listarPorVendedor en el DAO
    model.addAttribute("soloMias", vendedor != null);
    ...
}
```

El DAO ya tenía `listarPorVendedor` en sus dos implementaciones (S10): `WHERE ... AND vendedor = ?` en JDBC y un método derivado en JPA. Los reportes siguen siendo solo para ADMIN por la regla de S13.

**Producto del paso:** listado de ventas según el usuario activo (INC-03 cerrada).

### 3.3 Proteger cada registro, no solo la ruta

```java title="controller/VentaController.java (fragmento)"
@GetMapping("/{id}")
public String ver(@PathVariable Long id, Authentication auth, Model model) {
    Venta venta = ventas.buscar(id);
    if (!esAdmin(auth) && !auth.getName().equals(venta.getVendedor())) {
        throw new AccessDeniedException("La venta N.° " + id + " es de otro vendedor.");
    }
    model.addAttribute("venta", venta);
    return "ventas/detalle";
}
```

`AccessDeniedException` la atiende Spring Security con la misma página 403 de S13. Revisa también el registro: el vendedor se asigna con `principal.getName()` antes de llamar al servicio, así que un campo `vendedor` enviado a mano se ignora (INC-04).

**Producto del paso:** comprobantes protegidos por dueño (INC-02 cerrada).

### 3.4 Automatizar las pruebas de acceso con MockMvc

```xml title="pom.xml"
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security-test</artifactId>
    <scope>test</scope>
</dependency>
```

```java title="test/.../SeguridadWebTests.java (fragmentos)"
@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class SeguridadWebTests {
    @Autowired WebApplicationContext contexto;
    MockMvc mvc;

    @BeforeEach
    void preparar() {   // MockMvc con la cadena de filtros real
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void loginCorrectoConLaTablaUsuarios() throws Exception {
        mvc.perform(formLogin("/login").user("admin").password("admin123"))
           .andExpect(authenticated().withUsername("admin").withRoles("ADMIN"));
    }

    @Test
    @WithMockUser(username = "vendedor", roles = "VENDEDOR")
    void vendedorNoAbreLaVentaDeOtro() throws Exception {
        mvc.perform(get("/ventas/1")).andExpect(status().isOk());          // es suya
        mvc.perform(get("/ventas/3")).andExpect(status().isForbidden());   // es de admin
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void postSinTokenCsrfSeRechaza() throws Exception {
        mvc.perform(post("/productos/1/eliminar")).andExpect(status().isForbidden());
    }
}
```

La clase completa tiene 15 pruebas: rutas públicas, redirección al login, login correcto, contraseña incorrecta, usuario desactivado, cierre de sesión, permisos de cada rol, CSRF, listado según el usuario, venta ajena, registro a nombre de la sesión y página 403. Ejecútalas con:

```bash
./mvnw test
```

**Producto del paso:** pruebas de acceso automáticas en verde.

### 3.5 Probar las reglas de usuarios con JDBC y JPA

Como en S7, un contrato abstracto y dos clases que lo ejecutan con cada implementación del DAO:

```java title="test/.../UsuarioServiceContrato.java (fragmento)"
@Test
void registrarGuardaElHashYNoLaContrasena() {
    Usuario u = servicio.registrar(nuevo("Pedro.Q"), "clave-segura-1");
    assertThat(u.getUsername()).isEqualTo("pedro.q");
    assertThat(u.getPassword()).startsWith("$2a$").hasSize(60).doesNotContain("clave-segura-1");
    assertThat(encoder.matches("clave-segura-1", u.getPassword())).isTrue();
}
```

```java title="test/.../UsuarioServiceJdbcTests.java"
@SpringBootTest(properties = "bomstart.persistencia=jdbc")
@ActiveProfiles("demo")
class UsuarioServiceJdbcTests extends UsuarioServiceContrato { }
```

**Producto del paso:** reglas de usuarios verificadas en las dos implementaciones.

### 3.6 Preparar la versión candidata

1. Todas las pruebas en verde (`./mvnw test`) y todas las incidencias de severidad alta cerradas.
2. Arranque limpio con el perfil `dev` (MySQL) y con `demo` (H2), y con `bomstart.persistencia` en `jdbc` y en `jpa`.
3. README actualizado: cómo ejecutar, usuarios de prueba, módulos y roles.
4. **Guion de demostración** de 10 minutos para S15: login como vendedor (venta, sus ventas, intento de ver un reporte → 403), login como admin (catálogo con validaciones, reporte del mes, usuarios), cambio de JDBC a JPA en vivo y ejecución de las pruebas.
5. Etiqueta de la versión en Git: `git tag v1.0-rc` y `git push --tags`.

**Producto del paso:** versión candidata etiquetada con su guion de demostración.

**Evidencia de aprendizaje:** consultas y comprobantes protegidos según el usuario activo, pruebas automáticas de acceso y de usuarios en verde, registro de incidencias con sus correcciones y la versión candidata etiquetada (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

1. Recorre todos los flujos de tu sistema con cada rol y como usuario malicioso; registra al menos cinco incidencias en `INCIDENCIAS.md`.
2. Protege por dato las consultas y los registros que pertenecen a un usuario (pedidos, matrículas, préstamos...).
3. Escribe al menos diez pruebas automáticas con MockMvc y Spring Security Test, incluida una por cada incidencia de severidad alta.
4. Corrige las incidencias y deja todas las pruebas en verde.
5. Prepara el guion de demostración, organiza las evidencias y etiqueta la versión candidata.
6. Recorre el laboratorio interactivo S14 y resuelve su mini-quiz.

### 4.2 Propósito

Que llegues a la evaluación con un sistema integrado, probado y explicable, y con la evidencia de cómo lo corregiste.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S14_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, IntelliJ o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** registro de incidencias, captura de las pruebas en verde, capturas antes y después de dos correcciones, guion de demostración y enlace a la etiqueta `v1.0-rc`, organizados en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** la incidencia más grave que encontraste y cómo la descubriste.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué incidencia no habrías encontrado sin probar como usuario malicioso?
¿Qué te asegura una prueba automática que no te asegura una prueba manual?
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
- El registro tiene al menos cinco incidencias con pasos, esperado, obtenido, severidad, corrección y estado.
- Las consultas de datos de un usuario se filtran con el usuario de la sesión.
- Hay al menos diez pruebas automáticas en verde, una por cada incidencia alta.
- Existe el guion de demostración y la etiqueta `v1.0-rc` en GitHub.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Por qué la regla `/ventas/**` de S13 no impedía ver la venta de otro vendedor?
2. ¿De dónde sale el usuario con el que filtras las consultas? ¿Por qué no de un parámetro?
3. ¿Qué hace `apply(springSecurity())` en MockMvc?
4. ¿Qué diferencia hay entre `@WithMockUser` y `formLogin()` en una prueba?
5. Elige una incidencia: muestra la prueba que la reproduce y la corrección.

### 4.6 Rúbrica de evaluación

**Tabla 4. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Integración y protección de consultas según el usuario activo | 30 | Módulos integrados; consultas y registros protegidos por dato con el usuario de la sesión; reportes según rol. | Un registro sin protección por dato. | Solo protección por ruta. | Módulos sin integrar. | |
| 2. Pruebas funcionales automáticas | 30 | Diez o más pruebas en verde con la seguridad real, una por cada incidencia alta. | Seis a nueve pruebas. | Menos de seis o alguna en rojo. | Sin pruebas automáticas. | |
| 3. Registro y corrección de incidencias | 25 | Cinco o más incidencias completas, corregidas y cubiertas por una prueba. | Tres o cuatro, o sin prueba asociada. | Lista sin pasos para reproducir. | Sin registro. | |
| 4. Versión candidata y guion* | 15 | Etiqueta `v1.0-rc`, README actualizado y guion de 10 minutos. | Falta uno de los tres. | Faltan dos. | Nada. | |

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

**Resumen breve:** las reglas por ruta deciden qué funciones usa cada rol; las consultas filtradas con el usuario de la sesión deciden qué datos ve cada usuario. Cada incidencia corregida queda cubierta por una prueba automática.

**Dinámica participativa:** el docente muestra una URL o un formulario de BomStart; el aula propone cómo lo atacaría un usuario malicioso y qué prueba lo detectaría.

**Metacognición:** ¿qué incidencia de tu sistema te sorprendió más?

**Proyección:** en S15 presentas y sustentas el Sistema Web MVC Empresarial y resuelves la evaluación teórico-práctica de la unidad.

## Bibliografía

- OWASP Foundation. (2025). *OWASP Top 10:2025*. https://owasp.org/Top10/
- Spilcă, L. (2024). *Spring Security in action* (2.ª ed.). Manning.
- Walls, C. (2022). *Spring in action* (6.ª ed.). Manning.
- JUnit Team. (s. f.). *JUnit 5 user guide*. https://junit.org/junit5/docs/current/user-guide/
- Spring. (s. f.). *Spring Security: Testing*. https://docs.spring.io/spring-security/reference/servlet/test/index.html
- Spring. (s. f.). *Testing: MockMvc*. https://docs.spring.io/spring-framework/reference/testing/mockmvc.html
