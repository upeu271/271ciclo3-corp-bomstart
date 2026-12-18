package com.upeu.bomstart.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * S10: la CABECERA de la operación del dominio. Una venta tiene muchos detalles (uno a muchos).
 *
 * cascade = ALL: al guardar la venta con JPA también se guardan sus detalles.
 * orphanRemoval: si se quita un detalle de la lista, se borra de la tabla.
 */
@Entity
@Table(name = "ventas")
@Getter
@Setter
@NoArgsConstructor
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @NotBlank(message = "Escribe el nombre del cliente o \"Cliente varios\".")
    @Size(max = 80, message = "El cliente admite hasta 80 caracteres.")
    @Column(nullable = false, length = 80)
    private String cliente;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    /** S13: usuario que registró la venta. */
    @Column(length = 40)
    private String vendedor;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<DetalleVenta> detalles = new ArrayList<>();

    /** Agrega un detalle y mantiene los dos lados de la relación. */
    public void agregar(DetalleVenta detalle) {
        detalle.setVenta(this);
        detalles.add(detalle);
    }

    /** Cantidad total de unidades vendidas. */
    public int getUnidades() {
        return detalles.stream().mapToInt(d -> d.getCantidad() == null ? 0 : d.getCantidad()).sum();
    }
}
