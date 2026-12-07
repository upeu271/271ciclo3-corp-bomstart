# S1 - Requerimientos: tipos, calidad y técnicas de elicitación

*Por: Equipo docente - 2026 · nelyda prueba*

## 1. Introducción

Tiempo: 20 min.

### 1.1 Presentación de la sesión

Todo sistema de información nace de una necesidad: registrar una venta, atender una cita, controlar un inventario o emitir un comprobante. El problema aparece cuando esa necesidad se comunica de forma incompleta, ambigua o suponiendo lo que el usuario quiso decir. Un equipo puede programar durante semanas algo que funciona técnicamente, pero que no resuelve el problema real ni resiste el uso cotidiano.

En esta sesión aprenderás a reconocer qué es un requerimiento, a diferenciar un requerimiento funcional (RF) de uno no funcional (RNF) y a redactarlos con calidad: claros, completos y verificables. También conocerás las principales técnicas de elicitación —entrevistas, observación, cuestionarios, talleres y revisión de instrumentos de gestión— para obtener información confiable antes de escribir una sola línea de código.

### 1.2 Índice

1. Qué es un requerimiento: funcional y no funcional.
2. Calidad del requerimiento.
3. Técnicas de elicitación.

### 1.3 Propósito de aprendizaje

Al concluir la clase, estarás en condiciones de:

- **Identificar, clasificar y redactar** requerimientos funcionales y no funcionales claros, completos y verificables, eligiendo la técnica de elicitación adecuada según la fuente de información.

### 1.4 Producto de sesión

Una tabla de al menos **8 requerimientos** (mínimo 5 funcionales y 3 no funcionales) redactados con la estructura «El sistema debe…», cada uno con su **técnica de elicitación** y el resultado de una **lista de verificación de calidad**. Se documenta en Markdown (`S01_requerimientos.md`) y se adjunta al informe PDF de la sesión.

### 1.5 Metodología

**Tabla 1. Metodología de la sesión**

| Actividades a Realizar en el Periodo | Orientaciones generales (Orientaciones Metodológicas) | Material de estudio recomendado |
|---|---|---|
| Revisión previa individual | Lee la unidad 1 del sílabo y esta guía. Trae un ejemplo de un sistema que uses a diario y anota dos necesidades que no esté cubriendo. | Sílabo, sección V (Unidad 1); Sommerville (2011), capítulo 4. |
| Clase presencial | Exposición dialogada sobre RF, RNF y calidad; taller guiado de redacción y clasificación de requerimientos sobre un caso. | Pasos 3.1 a 3.3 de esta guía. |
| Evaluación formativa | Revisión cruzada entre equipos con la lista de verificación de calidad y la rúbrica. | Indicaciones de entrega (4.3), rúbrica de evaluación (4.6). |

### 1.6 Motivación de la sesión

#### 1.6.1 Caso: la aplicación de reparto que solo escuchó al gerente

Una cadena de cafeterías encargó una aplicación para que los clientes hicieran sus pedidos desde la mesa. El gerente describió el flujo ideal y pidió «algo rápido y moderno». El equipo desarrolló durante dos meses sin hablar con los mozos ni con los clientes. Al lanzar la primera versión descubrió que:

- los mozos necesitaban modificar un pedido ya enviado, pero el sistema no lo permitía;
- la cocina no veía los pedidos en el orden en que llegaban;
- en hora punta la aplicación tardaba más de 15 segundos en confirmar un pedido;
- el 40 % de los clientes mayores prefería pedir en voz alta porque la pantalla tenía letras pequeñas.

El proyecto se retrasó tres meses y costó el doble de lo presupuestado.

**Preguntas de análisis**

**Activación de conocimientos previos**

1. ¿Qué supuestos del gerente se tomaron como verdades sin verificarlos?

**Comprensión**

1. ¿Qué técnicas de elicitación habrían revelado las necesidades de mozos, cocina y clientes?
2. Clasifica los cuatro problemas encontrados: ¿cuáles son requerimientos funcionales y cuáles no funcionales?

### 1.7 Ubicación en el curso

- Unidad: U1 - Descubrimiento: elicitación y análisis del problema.
- Producto del curso: Especificación de Requerimientos de Software (SRS) conforme al estándar IEEE 29148.
- Producto de unidad: Modelo del problema + prototipo de baja fidelidad.
- Avance del producto en esta sesión: primer conjunto de requerimientos funcionales y no funcionales, base del modelo del problema.

**Figura 1. Roadmap del producto de la unidad**

```mermaid
flowchart TB
    A["Inicio de la U1"] --> B["S1: RF/RNF y elicitación"] --> C["S2–S4: stakeholders, priorización y prototipo"]
    classDef done fill:#e8f5e9,stroke:#2e7d32,color:#111;
    classDef today fill:#ffe08a,stroke:#9a6b00,stroke-width:2px,color:#111;
    classDef next fill:#e3f2fd,stroke:#1565c0,color:#111;
    class A done;
    class B today;
    class C next;
```

## 2. Explica

Tiempo: 25 min.

### 2.1 Arquitectura de la sesión

**Figura 2. Del problema a los requerimientos**

```mermaid
flowchart TB
    F["Fuentes: stakeholders e instrumentos de gestión"] --> T["Técnicas de elicitación"]
    T --> R["Requerimientos: RF y RNF"]
    R --> Q["Control de calidad: claro y verificable"]
    Q --> S["Insumo para el SRS (IEEE 29148)"]
```

Lectura del diagrama: la calidad del requerimiento depende de la calidad de la fuente y de la técnica usada para obtenerla. Primero se identifica quién sabe y qué documentos existen; luego se aplica una técnica de elicitación; después se redacta el requerimiento y se somete a una lista de verificación. Solo lo que pasa ese control sirve como insumo del SRS.

### 2.2 Qué es un requerimiento: funcional y no funcional

Un **requerimiento** es una declaración de una capacidad o condición que el sistema debe cumplir para satisfacer una necesidad del negocio. No es una idea vaga ni una decisión de diseño: debe poder verificarse.

Un **requerimiento funcional (RF)** describe *qué debe hacer* el sistema: una acción, un cálculo, una consulta o una regla de operación.

- Ejemplo: «El sistema debe permitir registrar un pedido con uno o más productos y calcular el total a pagar».
- Ejemplo: «El sistema debe enviar una notificación al mozo cuando la cocina marque un pedido como listo».

Un **requerimiento no funcional (RNF)** describe *cómo debe comportarse* el sistema o qué restricción debe respetar: rendimiento, seguridad, usabilidad, disponibilidad, compatibilidad o mantenibilidad.

- Ejemplo: «El sistema debe confirmar un pedido en menos de 3 segundos con 200 usuarios concurrentes».
- Ejemplo: «El sistema debe cifrar los datos personales de los clientes en reposo con AES-256».

La diferencia práctica es esta: si el requerimiento se puede demostrar ejecutando una función, es funcional; si se demuestra midiendo una cualidad o verificando una restricción, es no funcional. Un RNF siempre debe incluir una **métrica o condición verificable**; de lo contrario se convierte en un deseo.

| Enunciado | Problema | Versión corregida |
|---|---|---|
| «El sistema debe ser rápido». | No es medible. | «El sistema debe responder al 95 % de las consultas en 2 segundos o menos». |
| «El sistema debe tener una base de datos MySQL y ser fácil de usar». | Mezcla una tecnología, una cualidad y no es verificable. | RF: «El sistema debe almacenar el historial de pedidos por cliente». RNF: «El sistema debe permitir completar un pedido en 4 pasos o menos». |

### 2.3 Calidad del requerimiento y técnicas de elicitación

Un requerimiento de calidad cumple estas condiciones:

- **Necesario:** si se elimina, el sistema deja de satisfacer una necesidad real.
- **No ambiguo:** una sola interpretación posible; sin «rápido», «fácil», «amigable» sin métrica.
- **Completo:** incluye la condición, el sujeto y el resultado esperado.
- **Consistente:** no contradice otros requerimientos.
- **Verificable:** existe una forma objetiva de comprobar que se cumple.
- **Trazable:** se puede relacionar con su fuente y con el diseño o la prueba que lo cubre.
- **Único:** expresa una sola necesidad; evita unir dos ideas con «y».

Las **técnicas de elicitación** son los métodos para obtener información de las fuentes. No existe una mejor que otra: se elige según el acceso, la incertidumbre y el tipo de información que se necesita.

**Tabla 2. Comparación de técnicas de elicitación**

| Técnica | Cuándo usarla | Ejemplo de uso |
|---|---|---|
| Entrevista | Se necesita profundidad y el entrevistado puede explicar su trabajo con detalle. | Entrevistar al administrador para entender cómo cierra la caja del día. |
| Observación | El trabajo real difiere de lo que las personas dicen que hacen. | Observar al mozo durante la hora punta para detectar pasos no documentados. |
| Cuestionario | Se necesita información de muchas personas o datos cuantificables. | Aplicar una encuesta a 200 clientes sobre el uso de la aplicación. |
| Taller (workshop) | Hay varios actores con intereses distintos y se busca consenso. | Reunir a cocina, mozos y gerencia para acordar el flujo de un pedido. |
| Revisión de instrumentos de gestión | Existen formatos, normas, manuales o reportes que definen el proceso. | Revisar el manual de procedimientos y los formatos de pedido vigentes. |

Regla práctica: si no sabes qué preguntar, empieza por la **revisión de instrumentos** y la **observación**; si necesitas profundizar, usa la **entrevista**; si necesitas consenso, convoca un **taller**; si necesitas escala, aplica un **cuestionario**.

## 3. Aplica: actividad práctica guiada

Tiempo: 2h.

**Actividad:** redactar y clasificar al menos 8 requerimientos (RF y RNF) sobre un caso, verificar su calidad y asignar la técnica de elicitación adecuada (Producto de la sesión en 1.4).

**Propósito de la actividad:** convertir necesidades expresadas de forma informal en requerimientos claros y verificables, y justificar con qué técnica se obtuvieron o validaron.

**Orientaciones metodológicas:** trabaja en equipo sobre un caso asignado por el docente o sobre el dominio del proyecto integrador. Usa una tabla con las columnas `ID`, `Tipo (RF/RNF)`, `Enunciado`, `Técnica de elicitación` y `Criterio de verificación`. Registra también las correcciones que hagas.

**Actividades para realizar:**

- **3.1** Verificar el punto de partida.
- **3.2** Redactar requerimientos funcionales y no funcionales.
- **3.3** Verificar la calidad y asignar la técnica de elicitación.

### 3.1 Verificar el punto de partida

Conforma el equipo, elige el caso o dominio de trabajo y prepara la tabla de requerimientos. Antes de escribir, responde: ¿quién usa el sistema?, ¿qué problema resuelve?, ¿qué fuentes de información tienes disponibles?

**Producto del paso:** equipo, dominio y plantilla de tabla listos, con una breve descripción del problema.

### 3.2 Redactar requerimientos funcionales y no funcionales

Escribe al menos 8 requerimientos (mínimo 5 RF y 3 RNF) con la estructura «El sistema debe…». Usa una fila por requerimiento, evita unir dos necesidades con «y» y no nombres tecnologías ni soluciones: describe la necesidad.

**Producto del paso:** tabla con al menos 8 requerimientos clasificados como RF o RNF.

**Error frecuente:** escribir «El sistema debe tener una base de datos MySQL y ser rápido». Mezcla una decisión de diseño, una tecnología y una cualidad no medible; no es un requerimiento verificable. Sepáralo en una necesidad funcional, una restricción técnica y una métrica de rendimiento.

### 3.3 Verificar la calidad y asignar la técnica de elicitación

Aplica la lista de calidad de la sección 2.3 a cada requerimiento: ¿es necesario, no ambiguo, completo, consistente, verificable, trazable y único? Reescribe lo que falle. Luego indica con qué técnica obtendrías o validarías cada requerimiento y por qué.

**Producto del paso:** tabla final con la lista de verificación aplicada y la justificación de la técnica elegida.

**Evidencia de aprendizaje:** tabla de 8 requerimientos con técnica y control de calidad, incorporada al informe de la sesión (refleja el 1.4).

## 4. Crea: actividad autónoma

Tiempo: 3h fuera del aula.

### 4.1 Actividad

Elige un dominio propio, distinto del caso trabajado en clase, y repite el proceso completo de elicitación y redacción de requerimientos.

1. Describe el dominio, los usuarios y el problema en 5 a 8 líneas.
2. Identifica al menos tres fuentes de información (personas o documentos) y la técnica de elicitación que usarías con cada una.
3. Redacta al menos 10 requerimientos (mínimo 6 RF y 4 RNF) con la estructura «El sistema debe…», indicando la técnica de elicitación y el criterio de verificación de cada uno.
4. Aplica la lista de calidad, corrige los enunciados ambiguos y presenta la versión final.

### 4.2 Propósito

Esta actividad busca que transfieras el proceso a un contexto propio, sin depender del caso del docente. Al elegir tu dominio y justificar tus fuentes, demuestras que sabes elicitar y no solo copiar ejemplos.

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

**Error o hallazgo:** un error real diagnosticado (por ejemplo, un requerimiento ambiguo que tuviste que reescribir y por qué).

**Reflexión técnica breve** (5 a 8 líneas):

```text
¿En qué se diferencia lo que un usuario pide de lo que realmente necesita, y cómo te ayuda la técnica de elicitación a cerrar esa brecha?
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
- Incluye al menos 8 requerimientos del caso de clase y 10 del dominio propio, clasificados como RF o RNF.
- Cada requerimiento usa la estructura «El sistema debe…», expresa una sola necesidad y es verificable.
- Cada requerimiento indica la técnica de elicitación y el criterio de verificación.
- Se aplicó la lista de calidad y se muestran las correcciones.
- Cada captura muestra reloj y usuario o perfil; las fechas son coherentes con los commits de GitHub.
- Incluye un error o hallazgo, la reflexión y el Anexo de feedback.

### 4.5 Preguntas de defensa

1. ¿Por qué «el sistema debe ser rápido» no es un requerimiento verificable y cómo lo reescribirías?
2. ¿Qué técnica elegirías para descubrir las necesidades de un usuario que no sabe expresar lo que quiere? Justifica.
3. ¿Cómo evitas que un requerimiento no funcional se convierta en una decisión de diseño?

### 4.6 Rúbrica de evaluación

**Tabla 3. Rúbrica de evaluación**

| Criterio | Peso (%) | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Nivel obtenido |
|---|---:|---|---|---|---|---:|
| 1. Redacción de RF y RNF* | 25 | Redacta 8 o más requerimientos del caso y 10 o más del dominio; usa «El sistema debe…», una sola necesidad por requerimiento y no incluye soluciones ni tecnologías. | Cumple la cantidad, con algún requerimiento que mezcla necesidades o menciona una solución. | Cantidad incompleta o estructura inconsistente en varios requerimientos. | No distingue RF de RNF o los enunciados no son requerimientos. | |
| 2. Calidad y verificabilidad* | 25 | Todos los requerimientos son claros, completos y verificables; cada uno incluye métrica o criterio de verificación. | La mayoría es verificable; quedan pocas ambigüedades. | Varios requerimientos son ambiguos o carecen de métrica. | Predominan enunciados vagos o no verificables. | |
| 3. Técnica de elicitación justificada* | 25 | Cada requerimiento tiene una técnica coherente con su fuente y una justificación clara. | Asigna técnicas adecuadas con justificación breve. | Asigna técnicas genéricas o poco justificadas. | No asigna técnica o la elección es incorrecta. | |
| 4. Comprensión del tema* | 25 | Explica con precisión RF, RNF, calidad y técnicas, con ejemplos propios y correctos. | Explicación correcta con imprecisiones menores. | Explicación superficial o con confusiones puntuales. | Confunde los conceptos centrales. | |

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

**Resumen breve:** un requerimiento no es una idea vaga ni una decisión de diseño: es una necesidad del negocio expresada de forma clara y verificable. Distinguir RF de RNF y elegir bien la técnica de elicitación evita retrabajo y alinea el sistema con el problema real.

**Dinámica participativa:** en parejas, cada estudiante lee un requerimiento del otro y responde: ¿es RF o RNF?, ¿es verificable?, ¿qué técnica lo habría descubierto?

**Metacognición:** ¿qué requerimiento te costó más redactar y por qué?

**Proyección:** en la S2 identificarás stakeholders, definirás el alcance (incluye/excluye) y redactarás restricciones, aplicando la matriz interés–influencia.

## Bibliografía

- IEEE. (2018). *ISO/IEC/IEEE 29148:2018 Systems and software engineering — Life cycle processes — Requirements engineering*. Institute of Electrical and Electronics Engineers. https://doi.org/10.1109/IEEESTD.2018.8559686
- Sommerville, I. (2011). *Ingeniería de software* (9.ª ed.). Pearson Educación.
- Whitten, J. L., & Bentley, L. D. (2008). *Análisis de sistemas: Diseño y métodos* (7.ª ed.). McGraw-Hill Interamericana.
- Wiegers, K., & Beatty, J. (2013). *Software requirements* (3.ª ed.). Microsoft Press.
