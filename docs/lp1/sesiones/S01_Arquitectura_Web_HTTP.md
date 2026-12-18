# S1 - Arquitectura web, HTTP y estructura de aplicaciones cliente-servidor

*Por: Angel Rosendo Condori Coaquira - 2027*

[🧩 Abrir los laboratorios interactivos de S1](../interactivo/s01/index.html){ .md-button .md-button--primary target=_blank }

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Una bodega anota sus productos en un cuaderno. El cuaderno solo está en un lugar y solo lo lee quien lo tiene en la mano. Si el dueño quiere revisar el stock desde su casa, o si dos vendedores necesitan registrar ventas al mismo tiempo, el cuaderno ya no alcanza. Una aplicación web resuelve ese problema: los datos viven en un servidor y cualquier navegador autorizado los consulta. Para construirla, primero hay que entender cómo conversan el navegador y el servidor, y en qué orden pasan las cosas cuando alguien escribe una dirección y presiona Enter.

### 1.2 Índice

1. Arquitectura web y modelo cliente-servidor.
2. El protocolo HTTP: flujo request-response, métodos y códigos de estado.
3. URL y rutas básicas.
4. Estructura inicial de una aplicación web y continuidad de la entidad de POO.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Reconocer y explicar** el flujo HTTP entre cliente y servidor, **estructurar** el proyecto web inicial y **representar** una entidad del dominio como primer recurso web.

### 1.4 Producto de sesión

Proyecto `u1-<tu-proyecto>-web` en el repositorio del equipo, con la estructura `index.html`, `css/`, `js/`, `img/` y `data/`; la entidad principal de POO (por ejemplo `Producto`) convertida en `data/productos.json`; la página servida con *Live Server*; y un análisis del flujo request-response hecho con DevTools → Network.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Instalar Visual Studio Code, la extensión *Live Server* y Git. Repasar la clase de la entidad principal que construiste en POO. | Presentación *Funcionamiento de la Web* (aula virtual); laboratorio interactivo S1, secciones 1 y 2. |
| Clase presencial | Exposición dialogada con el recorrido animado de una petición; demostración en vivo con DevTools; el docente crea la estructura del proyecto BomStart y cada equipo la replica con su dominio. | Pasos 3.1 a 3.5 de esta guía. Infografías *Evolución de la arquitectura web* y *Planos y gobernanza* (aula virtual). |
| Evaluación formativa | Revisión del proyecto servido por HTTP y del análisis request-response. La evidencia se completa fuera del aula. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la bodega de doña Rosa

Doña Rosa tiene una bodega en Juliaca (caso hipotético). Su sobrino le hizo un programa de escritorio en Java para controlar el stock: funciona bien, pero solo en la computadora del mostrador. Un sábado, mientras compraba mercadería en el mercado mayorista, no pudo saber cuántos paquetes de arroz le quedaban y compró de más. Su hija, que atiende en el segundo turno, registró ventas en una hoja aparte porque la computadora estaba ocupada. Al final del mes, las cuentas no cuadraban.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. En el programa de POO que construiste, ¿dónde estaban guardados los datos y quién podía verlos?

**Comprensión**

1. ¿Qué tendría que cambiar para que doña Rosa vea su stock desde el celular, en el mercado?
2. Si dos personas registran ventas a la vez desde lugares distintos, ¿dónde deberían estar los datos para que no se pierdan ni se dupliquen?

### 1.7 Ubicación en el curso

- Unidad: U1 - Fundamentos del Desarrollo Web.
- Producto del curso: Sistema Web MVC Empresarial.
- Producto de unidad: Página web interactiva: landing page responsive y formularios, con HTML, CSS y JavaScript nativos.
- Avance del producto en esta sesión: estructura del proyecto web y primer recurso (la entidad principal en JSON).

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["S1: Estructura y primer recurso web"] --> B["S2: Landing responsive con CSS nativo"] --> C["S3: Vistas dinámicas y validación"] --> D["S4: Formularios procesados"] --> E["S5: Evaluación U1"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    class A today;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Componentes de una aplicación web y lo que construyes hoy**

```mermaid
flowchart LR
    N["Navegador<br/>(cliente)"] -->|"1. GET /productos"| S["Servidor web"]
    S -->|"2. ruta → controlador"| A["Aplicación<br/>(U2: Spring Boot)"]
    A -->|"3. SQL"| B[("Base de datos<br/>(BD1)")]
    S -->|"4. 200 OK + HTML/JSON"| N
    H["Hoy: Live Server + data/productos.json"] -.-> S
```

Lectura del diagrama: el navegador pide un recurso con una petición HTTP; el servidor decide quién la atiende según la ruta; la aplicación consulta la base de datos y el servidor devuelve la respuesta. Hoy el "servidor" es *Live Server* y el "recurso" es un archivo JSON; en la Unidad 2 lo reemplazarás por Spring Boot y una base de datos real, sin cambiar la forma de la conversación.

### 2.2 Arquitectura web y modelo cliente-servidor

La **arquitectura web** es la forma en que se reparten las responsabilidades de una aplicación entre las computadoras que la ejecutan. El modelo base es **cliente-servidor**: el **cliente** (el navegador) pide y muestra; el **servidor** guarda los datos, aplica las reglas y responde. El cliente nunca toca la base de datos directamente.

**Tabla 2. Cliente y servidor**

| | Cliente (navegador) | Servidor |
|---|---|---|
| Qué hace | Pide recursos, dibuja la página, ejecuta JavaScript. | Recibe peticiones, aplica reglas de negocio, consulta datos, responde. |
| Lenguajes en LP1 | HTML, CSS y JavaScript nativos. | Java (Spring Boot) y, al final, una mirada a otros frameworks MVC. |
| Dónde corre | En el equipo de cada usuario. | En un equipo central (o en la nube). |
| Puede confiar en... | Lo que le responde el servidor. | Nada de lo que llega del cliente sin validarlo. |

Sobre ese modelo se construyen distintos **patrones arquitectónicos**. La Tabla 3 resume los tres que verás en la carrera.

**Tabla 3. Patrones arquitectónicos web**

| Patrón | Idea central | Conviene cuando | En la carrera |
|---|---|---|---|
| Monolito MVC | Un solo proyecto; el servidor arma el HTML. | Sistema nuevo, equipo pequeño, un solo tipo de cliente. | LP1 (este curso). |
| API REST + SPA | El servidor entrega JSON; el cliente (React, Angular) arma la vista. | Varias interfaces (web y móvil) o terceros que consumen los datos. | LP2. |
| Microservicios | Muchos servicios pequeños, cada uno con sus datos. | Módulos con cargas muy distintas y equipos dedicados. | Aplicaciones Distribuidas. |

*Nota.* Adaptado de las infografías *Evolución de la arquitectura web* y *Planos y gobernanza* del material del curso.

En el proyecto, BomStart empieza como un monolito MVC: un equipo de estudiantes, una bodega, una interfaz web. La regla es *empezar simple*: separar en servicios solo cuando el problema lo exija.

### 2.3 El protocolo HTTP: flujo request-response, métodos y códigos de estado

**HTTP** (Hypertext Transfer Protocol) es el idioma en que conversan cliente y servidor. Cada conversación es un par **petición** (*request*) y **respuesta** (*response*). HTTP es **sin estado**: cada petición es independiente y el servidor no recuerda las anteriores; para reconocer a un usuario entre peticiones se usan cookies y sesiones (Unidad 3). Con **HTTPS** el mismo mensaje viaja cifrado mediante TLS (Transport Layer Security).

Una petición tiene un **método**, una **ruta**, **cabeceras** y, a veces, un **cuerpo**:

```http
POST /productos HTTP/1.1
Host: bomstart.pe
Content-Type: application/json

{"codigo": "BEB-003", "nombre": "Jugo de naranja 1 L", "precio": 5.50}
```

La respuesta tiene un **código de estado**, cabeceras y un cuerpo:

```http
HTTP/1.1 201 Created
Location: /productos/9
Content-Type: application/json

{"id": 9, "codigo": "BEB-003", "nombre": "Jugo de naranja 1 L", "precio": 5.50}
```

**Tabla 4. Métodos HTTP que usarás en el curso**

| Método | Intención | Ejemplo en BomStart |
|---|---|---|
| `GET` | Leer, sin cambiar nada. | `GET /productos`, `GET /productos/5` |
| `POST` | Crear (o enviar un formulario). | `POST /productos` |
| `PUT` | Reemplazar o actualizar. | `PUT /productos/5` |
| `DELETE` | Eliminar. | `DELETE /productos/5` |

**Tabla 5. Familias de códigos de estado**

| Familia | Significado | Ejemplos |
|---|---|---|
| `2xx` | Éxito. | `200 OK`, `201 Created`, `204 No Content` |
| `3xx` | Redirección: ve a otra dirección. | `302 Found` (tras guardar un formulario, ir al listado) |
| `4xx` | Error del cliente. | `400 Bad Request`, `401`, `403`, `404 Not Found`, `409 Conflict` |
| `5xx` | Error del servidor. | `500 Internal Server Error` |

En el proyecto, cada pantalla de BomStart corresponde a una o más peticiones: abrir Productos es un `GET`; registrar uno, un `POST`; y un código que no existe responde `404`.

### 2.4 URL y rutas básicas

Una **URL** (Uniform Resource Locator) identifica un recurso. Sus partes cumplen funciones distintas:

```text
https://bomstart.pe:8443/productos?categoria=2&orden=precio#tabla
└─┬─┘   └────┬────┘ └┬─┘└───┬───┘ └──────────┬──────────┘ └─┬─┘
protocolo  dominio  puerto  ruta         consulta        fragmento
```

El **dominio** se traduce a una dirección IP mediante el **DNS** (Domain Name System). La **ruta** le dice al servidor qué recurso se pide; una **ruta básica** asocia una ruta con quien la atiende. Hoy, con *Live Server*, la ruta coincide con un archivo (`/productos.html`, `/data/productos.json`). En la Unidad 2 la ruta la atenderá un controlador: `@GetMapping("/productos")`. La **consulta** lleva parámetros (filtros) y el **fragmento** nunca viaja al servidor.

### 2.5 Estructura inicial de una aplicación web y continuidad de la entidad de POO

Una aplicación web ordena sus archivos por responsabilidad. La estructura de la Unidad 1 es la de la Figura 3.

**Figura 3. Estructura del proyecto web de la Unidad 1**

```text
u1-bomstart-web/
├── index.html          página de inicio
├── css/app.css         estilos propios (S2)
├── js/                 comportamiento (S3-S4)
├── img/                imágenes e ilustraciones (S2)
└── data/               recursos en JSON: la entidad de POO, hoy
    └── productos.json
```

La entidad principal no se inventa de nuevo: es la que modelaste en POO. Lo que cambia es la forma en que viaja. En memoria era un objeto Java; por HTTP viaja como texto **JSON** (JavaScript Object Notation).

**Tabla 6. La misma entidad en tres formas**

| Java (POO) | JSON (viaja por HTTP) | HTML (lo ve el usuario) |
|---|---|---|
| `private String codigo = "ABR-001";` | `"codigo": "ABR-001"` | `<td>ABR-001</td>` |
| `private BigDecimal precio = new BigDecimal("24.90");` | `"precio": 24.90` | `<td>S/ 24.90</td>` |
| `private int stock = 18;` | `"stock": 18` | `<td>18</td>` |

En el proyecto, `data/productos.json` es el primer **recurso web** de BomStart: se puede pedir con `GET /data/productos.json` y el navegador recibe exactamente los mismos atributos que tenía la clase `Producto`.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** reconocer el flujo HTTP de una web real, crear la estructura inicial del proyecto web y publicar la entidad principal como recurso JSON (Producto de la sesión en 1.4).

**Propósito de la actividad:** que veas con tus propios ojos las peticiones y respuestas, y que tu proyecto empiece con una estructura que crecerá sin desordenarse.

**Orientaciones metodológicas:** el docente hace cada paso con BomStart (sistema de ventas); cada equipo lo replica con el dominio de su proyecto integrador. Trabajen en el repositorio del equipo, con un commit por paso.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Observar el flujo request-response con DevTools.
- **3.3** Crear la estructura del proyecto web.
- **3.4** Convertir la entidad de POO en un recurso JSON.
- **3.5** Servir el proyecto y pedir el recurso.

### 3.1 Verificar el punto de partida

Comprueba que tienes las herramientas y el repositorio del equipo:

```powershell
code --version
git --version
git clone https://github.com/<usuario>/271ciclo3-jul-<proyecto>.git
cd 271ciclo3-jul-<proyecto>
```

En Visual Studio Code, instala la extensión **Live Server** (Ritwick Dey). Ten a mano la clase de tu entidad principal de POO.

**Producto del paso:** herramientas instaladas y repositorio del equipo clonado.

### 3.2 Observar el flujo request-response con DevTools

1. Abre una web real (por ejemplo, la de una tienda en línea) y presiona `F12` → pestaña **Network** (Red).
2. Marca **Disable cache** y recarga con `Ctrl + Shift + R`.
3. Elige la primera fila (el documento HTML) y revisa **Headers**: método, URL, código de estado, `Content-Type`.
4. Filtra por **Fetch/XHR**: esas son peticiones que pide JavaScript, normalmente JSON.
5. Busca al menos una respuesta `304` o `404` y explica qué significa.

Anota en una tabla: URL, método, código de estado, tipo de contenido y tamaño de cinco peticiones.

**Error frecuente:** la pestaña Network aparece vacía. Se abrió DevTools después de cargar la página; recarga con DevTools abierto.

**Producto del paso:** tabla con cinco peticiones analizadas.

### 3.3 Crear la estructura del proyecto web

Dentro de la carpeta `lp1/` del repositorio del equipo, crea el proyecto de la Unidad 1:

```powershell
mkdir lp1/u1-bomstart-web
cd lp1/u1-bomstart-web
mkdir css, js, data, img
New-Item index.html, css/app.css
```

Escribe un `index.html` mínimo. En Visual Studio Code, escribe `!` y presiona `Tab` (Emmet) para generar la base, y ajústala:

```html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Inicio · BomStart</title>
  <link rel="stylesheet" href="css/app.css">
</head>
<body>
  <main>
    <h1>Bodega BomStart</h1>
    <p>Sistema de ventas: productos, categorías y stock.</p>
  </main>
</body>
</html>
```

**Producto del paso:** estructura de carpetas e `index.html` en el repositorio.

### 3.4 Convertir la entidad de POO en un recurso JSON

Toma los atributos de tu clase y crea `data/productos.json` con al menos cinco objetos. Usa los mismos nombres de atributo que en Java (camelCase):

```json
[
  { "id": 1, "codigo": "ABR-001", "nombre": "Arroz superior 5 kg", "precio": 24.90, "stock": 18, "activo": true },
  { "id": 2, "codigo": "ABR-002", "nombre": "Azúcar rubia 1 kg", "precio": 4.20, "stock": 40, "activo": true },
  { "id": 3, "codigo": "BEB-001", "nombre": "Agua mineral 625 ml", "precio": 1.80, "stock": 60, "activo": true }
]
```

Valida el archivo: si el JSON tiene un error (una coma de más, comillas simples), Visual Studio Code lo subraya en rojo.

**Error frecuente:** el navegador muestra `SyntaxError: Unexpected token` al pedir el JSON. JSON exige comillas dobles y no admite comas al final de la lista.

**Producto del paso:** `data/productos.json` con la entidad principal del dominio del equipo.

### 3.5 Servir el proyecto y pedir el recurso

1. Clic derecho sobre `index.html` → **Open with Live Server**. Se abre `http://127.0.0.1:5500/...`.
2. Con DevTools → Network abierto, visita `http://127.0.0.1:5500/data/productos.json`. Revisa el código de estado y el `Content-Type: application/json`.
3. Visita `http://127.0.0.1:5500/data/clientes.json` (no existe). Observa el `404`.
4. En la pestaña **Console**, pide el recurso con JavaScript:

    ```js
    const respuesta = await fetch('data/productos.json');
    console.log(respuesta.status, respuesta.headers.get('content-type'));
    const productos = await respuesta.json();
    console.table(productos);
    ```

5. Abre `index.html` con doble clic (`file://`) y repite el `fetch`. Anota el error y explica por qué ocurre.

**Error frecuente:** `Failed to fetch` o un error de CORS con `file://`. El navegador bloquea `fetch` sobre archivos locales; sirve siempre el proyecto por HTTP (Live Server).

**Producto del paso:** capturas de la petición `200`, la `404` y la tabla en consola.

**Evidencia de aprendizaje:** proyecto servido por HTTP con su primer recurso JSON y el análisis del flujo request-response (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Lleva lo hecho en clase al proyecto integrador del equipo y documenta la continuidad con POO.

1. Completa `data/<entidad>.json` de tu dominio con al menos ocho registros realistas (sin datos personales reales).
2. Dibuja (Mermaid o a mano) el flujo request-response de `GET /<entidad>` en tu proyecto: hoy con Live Server y en la Unidad 2 con un controlador.
3. Escribe una tabla de equivalencias Java ↔ JSON de tu entidad, como la Tabla 6.
4. Recorre el laboratorio interactivo S1 completo y resuelve su mini-quiz.

### 4.2 Propósito

Que el recurso inicial de tu proyecto sea el mismo objeto que ya conoces de POO, y que puedas explicar qué pasa en la red cada vez que la página pide datos.

Esta actividad autónoma se desarrolla sobre el proyecto de fin de curso del equipo. El producto de la unidad se construye por acumulación de los avances de cada sesión; por eso, la evidencia de esta sesión debe incorporarse a la documentación del proyecto.

### 4.3 Indicaciones

Entrega un PDF con el siguiente nombre:

```text
S01_Equipo##_ApellidoNombre.pdf
```

Cada captura de pantalla del informe debe mostrar, sin recortar, el reloj del sistema (fecha y hora) y tu usuario o foto de perfil (Windows, VS Code o navegador) visibles en pantalla.

#### 4.3.1 Estructura del informe

**Datos del estudiante:** nombre, equipo, sesión, rol o aporte realizado, link de GitHub.

**Evidencia técnica:** capturas con una breve explicación, organizadas en los mismos bloques de la rúbrica (4.6).

**Error o hallazgo:** un error real diagnosticado.

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿Qué cambia para los datos de tu entidad cuando pasan de vivir en un programa de escritorio
a viajar por HTTP entre un navegador y un servidor? ¿Qué ventajas y qué riesgos aparecen?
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
- El proyecto del equipo tiene la estructura `index.html`, `css/`, `js/`, `data/` y se sirve por HTTP.
- El recurso JSON es válido, tiene al menos ocho registros y usa los mismos atributos que la clase de POO.
- El análisis incluye al menos cinco peticiones con método, código de estado y tipo de contenido, y una respuesta 404 explicada.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Qué pasa, en orden, desde que escribes `https://bomstart.pe/productos` hasta que ves la página?
2. ¿Por qué tu `fetch` funciona con Live Server pero falla con doble clic?
3. ¿Qué diferencia hay entre un `404` y un `500`? Da un ejemplo de cada uno en tu sistema.
4. ¿Qué significa que HTTP sea sin estado y qué problema crea para un sistema con inicio de sesión?

### 4.6 Rúbrica de evaluación

**Tabla 7. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Análisis del flujo request-response* | 25 | Analiza cinco o más peticiones con método, estado, tipo y tamaño, y explica un 404. | Analiza cinco peticiones con algún dato incompleto. | Analiza menos de cinco o sin explicar los códigos. | No presenta análisis o es copiado. | |
| 2. Estructura del proyecto web* | 25 | Estructura completa, servida por HTTP, con commits por paso. | Estructura completa con detalles de orden menores. | Estructura incompleta o sin servir por HTTP. | No hay proyecto en el repositorio. | |
| 3. Entidad como recurso web* | 25 | JSON válido, 8+ registros, mismos atributos de POO y tabla de equivalencias. | JSON válido con menos registros o equivalencias incompletas. | JSON con errores o atributos que no corresponden a la entidad. | No presenta el recurso. | |
| 4. Comprensión de la arquitectura web* | 25 | Explica cliente-servidor, HTTP sin estado, rutas y por qué falla `file://`, con ejemplos propios. | Explicación correcta con imprecisiones menores. | Explicación superficial o con confusiones puntuales. | Confunde los conceptos centrales. | |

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

**Resumen breve:** el navegador pide y el servidor responde; cada petición tiene método, ruta y cabeceras, y cada respuesta un código de estado. Tu entidad de POO ya es un recurso web en JSON, servido por HTTP.

**Dinámica participativa:** un estudiante "es" el navegador y otro el servidor. El navegador pide `GET /productos/3`, `POST /productos` sin precio y `DELETE /productos/99`; el servidor responde con el código correcto y el resto del aula valida.

**Metacognición:** ¿qué parte del viaje de una petición podrías explicar a alguien que no estudia sistemas, y cuál todavía no?

**Proyección:** en S2 construyes la landing page de tu sistema con HTML semántico y CSS nativo: mobile first, media queries, pseudoclases, filtros y animaciones.

## Bibliografía

- Fielding, R., Nottingham, M., & Reschke, J. (2022). *HTTP semantics* (RFC 9110). Internet Engineering Task Force. https://www.rfc-editor.org/rfc/rfc9110
- Richards, M., & Ford, N. (2025). *Fundamentals of software architecture: A modern engineering approach* (2.ª ed.). O'Reilly Media.
- MDN Web Docs. (s. f.). *Generalidades del protocolo HTTP*. Mozilla. https://developer.mozilla.org/es/docs/Web/HTTP/Overview
- Fernández Casado, P. E. (2023). *Construcción y diseño de páginas web con HTML, CSS y JavaScript*. Ra-Ma; Ediciones de la U.
