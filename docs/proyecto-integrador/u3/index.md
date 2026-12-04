# Unidad 3 - Producto integrado

## Corte U3

{{QUE_DEMUESTRA_EL_CORTE_3}}

## Dominio de ejemplo

{{DOMINIO_DEL_DOCENTE}}. Es el ejemplo del docente, no el dominio obligatorio: cada grupo declara el suyo en el [brief](../brief.md).

## Producto integrado U3

**{{PRODUCTO_INTEGRADO_U3}}**

## Productos por curso

| Curso | Producto U3 | Archivo |
|---|---|---|
| REQ | {{PRODUCTO_U3_REQ}} | [REQ U3](req-producto.md) |
| BD1 | {{PRODUCTO_U3_BD1}} | [BD1 U3](bd1-producto.md) |
| LP1 | {{PRODUCTO_U3_LP1}} | [LP1 U3](lp1-producto.md) |

## Integración esperada

```mermaid
flowchart TB
    REQ["REQ U3"] --> P["Producto integrado U3"]
    BD1["BD1 U3"] --> P["Producto integrado U3"]
    LP1["LP1 U3"] --> P["Producto integrado U3"]
```

## Evidencia mínima para presentar

- Repositorio con topics académicos.
- {{EVIDENCIA}}
