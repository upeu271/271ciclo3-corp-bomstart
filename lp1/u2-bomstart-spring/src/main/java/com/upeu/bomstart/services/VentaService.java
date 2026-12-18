package com.upeu.bomstart.services;

import com.upeu.bomstart.models.Venta;

import java.time.LocalDate;
import java.util.List;

/** S10: la operación del dominio: registrar una venta con sus detalles. */
public interface VentaService {

    /**
     * Registra la venta: valida los detalles, toma los precios de la base de datos,
     * calcula subtotales y total, descuenta stock y guarda todo en una sola transacción.
     */
    Venta registrar(Venta venta);

    Venta buscar(Long id);

    /** Ventas entre dos fechas (incluidas). Si vendedor no es null, solo las suyas (S14). */
    List<Venta> listar(LocalDate desde, LocalDate hasta, String vendedor);
}
