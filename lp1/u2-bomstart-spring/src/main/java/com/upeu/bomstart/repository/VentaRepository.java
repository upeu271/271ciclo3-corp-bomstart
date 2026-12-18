package com.upeu.bomstart.repository;

import com.upeu.bomstart.models.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** S10: repositorio de ventas. */
public interface VentaRepository extends JpaRepository<Venta, Long> {

    /**
     * "join fetch" trae la venta, sus detalles y los productos en UNA consulta.
     * Sin él, al mostrar los detalles fuera de la transacción fallaría con LazyInitializationException.
     */
    @Query("""
            select distinct v from Venta v
              left join fetch v.detalles d
              left join fetch d.producto
             where v.id = :id""")
    Optional<Venta> buscarConDetalles(@Param("id") Long id);

    List<Venta> findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaDescIdDesc(LocalDateTime desde, LocalDateTime hasta);

    List<Venta> findByFechaGreaterThanEqualAndFechaLessThanAndVendedorOrderByFechaDescIdDesc(
            LocalDateTime desde, LocalDateTime hasta, String vendedor);
}
