# Unidad 1 - Producto integrado

## Corte U1

{{QUE_DEMUESTRA_EL_CORTE_1}}

## Dominio de ejemplo

{{DOMINIO_DEL_DOCENTE}}. Es el ejemplo del docente, no el dominio obligatorio: cada grupo declara el suyo en el [brief](../brief.md).

## Producto integrado U1

**{{PRODUCTO_INTEGRADO_U1}}**

## Productos por curso

| Curso | Producto U1 | Archivo |
|---|---|---|
| REQ | {{PRODUCTO_U1_REQ}} | [REQ U1](req-producto.md) |
| BD1 | {{PRODUCTO_U1_BD1}} | [BD1 U1](bd1-producto.md) |
| LP1 | {{PRODUCTO_U1_LP1}} | [LP1 U1](lp1-producto.md) |

## Integración esperada

```mermaid
flowchart TB
    REQ["REQ U1"] --> P["Producto integrado U1"]
    BD1["BD1 U1"] --> P["Producto integrado U1"]
    LP1["LP1 U1"] --> P["Producto integrado U1"]
```

## Evidencia mínima para presentar

- Repositorio con topics académicos.
- {{EVIDENCIA}}
