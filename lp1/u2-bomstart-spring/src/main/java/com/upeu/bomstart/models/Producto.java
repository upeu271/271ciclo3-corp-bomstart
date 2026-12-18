package com.upeu.bomstart.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo (la M de MVC). Es la misma entidad Producto de POO y del JSON de la Unidad 1,
 * ahora mapeada a la tabla "productos" con JPA.
 *
 * Lombok genera getters, setters y el constructor vacío al compilar.
 * En entidades JPA se evita @Data: su equals/hashCode puede causar problemas con Hibernate.
 *
 * S8: las anotaciones de Bean Validation (@NotBlank, @Pattern...) son las reglas de
 * formato que el servidor revisa SIEMPRE, aunque el navegador no las haya revisado.
 * Se activan con @Valid en el controlador.
 */
@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT en MySQL
    private Long id;

    @NotBlank(message = "El código es obligatorio.")
    @Pattern(regexp = "^[A-Za-z]{3}-\\d{3}$", message = "Usa tres letras, un guion y tres números. Ejemplo: ABR-001.")
    @Column(nullable = false, unique = true, length = 7)
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres.")
    @Column(nullable = false, length = 60)
    private String nombre;

    @Size(max = 150, message = "La descripción admite hasta 150 caracteres.")
    @Column(length = 150)
    private String descripcion;

    @NotNull(message = "El precio es obligatorio.")
    @DecimalMin(value = "0.10", message = "El precio mínimo es S/ 0.10.")
    @DecimalMax(value = "99999.99", message = "El precio máximo es S/ 99 999.99.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio.")
    @PositiveOrZero(message = "El stock no puede ser negativo.")
    @Max(value = 100000, message = "El stock máximo es 100 000 unidades.")
    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private Boolean activo = true;

    private LocalDate creado;

    /**
     * S9: asociación muchos a uno. En la tabla productos es la columna categoria_id (llave foránea).
     * En el formulario llega solo el id (name="categoria.id"); el servicio carga la categoría completa.
     * @ManyToOne carga la categoría junto con el producto (EAGER por defecto), por eso la vista
     * puede mostrar p.categoria.nombre.
     */
    @NotNull(message = "Elige una categoría.")
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    /** Regla de negocio pequeña: el stock está bajo si hay menos de 5 unidades. */
    public boolean isStockBajo() {
        return stock != null && stock < 5;
    }
}
