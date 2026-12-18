package com.upeu.bomstart.dto;

import java.math.BigDecimal;

/**
 * S10: resultado de una consulta de agregación (no es una entidad, no tiene tabla).
 * Un record de Java: inmutable, con constructor y getters automáticos.
 */
public record ResumenVentas(long ventas, long unidades, BigDecimal total) {

    /** Ticket promedio: total / número de ventas. */
    public BigDecimal getTicketPromedio() {
        return ventas == 0 ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(ventas), 2, java.math.RoundingMode.HALF_UP);
    }
}
