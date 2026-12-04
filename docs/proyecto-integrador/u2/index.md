# Unidad 2 - Producto integrado

## Corte U2

{{QUE_DEMUESTRA_EL_CORTE_2}}

## Dominio de ejemplo

{{DOMINIO_DEL_DOCENTE}}. Es el ejemplo del docente, no el dominio obligatorio: cada grupo declara el suyo en el [brief](../brief.md).

## Producto integrado U2

**{{PRODUCTO_INTEGRADO_U2}}**

## Productos por curso

| Curso | Producto U2 | Archivo |
|---|---|---|
| REQ | {{PRODUCTO_U2_REQ}} | [REQ U2](req-producto.md) |
| BD1 | {{PRODUCTO_U2_BD1}} | [BD1 U2](bd1-producto.md) |
| LP1 | {{PRODUCTO_U2_LP1}} | [LP1 U2](lp1-producto.md) |

## Integración esperada

```mermaid
flowchart TB
    REQ["REQ U2"] --> P["Producto integrado U2"]
    BD1["BD1 U2"] --> P["Producto integrado U2"]
    LP1["LP1 U2"] --> P["Producto integrado U2"]
```

## Evidencia mínima para presentar

- Repositorio con topics académicos.
- {{EVIDENCIA}}
