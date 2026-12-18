# S16 - Continuación de la Evaluación de la Unidad III

[🧩 Abrir el laboratorio interactivo de cierre (S16)](../interactivo/s16/index.html){ .md-button .md-button--primary target=_blank }

## 1. Propósito de la sesión

No agrega contenido ni rúbrica nueva: es la continuación de [S15](S15_Evaluacion_Unidad_3.md). El sílabo (sesión 16) pide realizar, según corresponda, la evaluación final individual o las presentaciones y sustentaciones pendientes mediante demostración, preguntas técnicas y revisión de evidencias. La sesión sirve para:

1. Completar sustentaciones o evaluaciones pendientes, con el mismo rigor que S15.
2. Rendir la evaluación final individual, cuando el docente la programe.
3. Para quienes ya sustentaron: entregar la versión final con las observaciones del jurado incorporadas.

El producto y la rúbrica son los mismos: [`lp1-producto.md`](../../proyecto-integrador/u3/lp1-producto.md).

## 2. Para equipos o integrantes pendientes de sustentar

Repiten la secuencia de la sustentación de S15 (pitch, presentación técnica, demo con el guion mínimo y preguntas individuales). No hay una versión reducida de la exigencia.

## 3. Evaluación final individual

Cuando el docente la programa, integra los temas del curso sobre el sistema del propio estudiante:

**Tabla 1. Temas de la evaluación final individual**

| Unidad | Qué se pide demostrar |
|---|---|
| U1 | Explicar el ciclo petición–respuesta y una interfaz responsive con HTML, CSS y JavaScript nativos. |
| U2 | Agregar o modificar, en vivo, una regla de validación o de negocio pasando por modelo, servicio, controlador y vista, en las dos implementaciones del DAO si toca la persistencia. |
| U2 | Explicar la operación cabecera–detalle y una consulta del reporte. |
| U3 | Leer las reglas de acceso, explicar la protección por dato y escribir o modificar una prueba con `MockMvc`. |

Formato sugerido: 20 minutos por estudiante, con su repositorio abierto. El docente elige el cambio a realizar.

## 4. Para equipos que ya sustentaron en S15

**Tabla 2. Cierre del producto final**

| Entregable | Qué revisar antes de la entrega final |
|---|---|
| Producto final | Observaciones del jurado incorporadas, con evidencia actualizada y nuevas incidencias registradas en `INCIDENCIAS.md`. |
| Pruebas | Todas en verde; una prueba nueva por cada corrección pedida por el jurado. |
| Documentación | README, diagrama entidad-relación y documentación publicada, navegable y alineada con el producto. |
| Repositorio | Etiqueta `v1.0` sobre la versión final; topics vigentes y sin archivos que no deben versionarse (`target/`, contraseñas); verificado sobre el remoto. |

## 5. Reflexión final individual

De 12 a 20 líneas: aprendizajes (con evidencia), limitaciones (con la prueba que las muestra) y mejoras futuras (con la métrica que debería cambiar). Usa la sección 3 del laboratorio interactivo de S16 para ordenarla.

## 6. Rúbrica de evaluación

La misma de S15, en [`lp1-producto.md`](../../proyecto-integrador/u3/lp1-producto.md).

## 7. Cierre académico

En dieciséis semanas recorriste el camino completo de una aplicación web: empezaste con una página escrita a mano en HTML, CSS y JavaScript (S1-S5), la convertiste en una aplicación MVC con Spring Boot y persistencia intercambiable entre JDBC y un ORM (S6-S10), miraste la misma arquitectura en otros frameworks (S11) y terminaste con un sistema que sabe quién lo usa, protege cada dato y se prueba solo (S13-S14).

Lo que se lleva cada estudiante no es un framework, que cambia cada pocos años, sino las responsabilidades que se repiten en todos: separar capas, validar en el servidor, no confiar en lo que llega del navegador, guardar de forma atómica, proteger por rol y por dato, y probar lo que se corrige. En LP2 y en Sistemas Distribuidos, ese mismo sistema se abre a nuevas interfaces (APIs, aplicaciones de una sola página y servicios distribuidos).
