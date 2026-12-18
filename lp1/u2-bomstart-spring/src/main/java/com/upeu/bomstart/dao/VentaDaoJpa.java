package com.upeu.bomstart.dao;

import com.upeu.bomstart.dto.VentaPorProducto;
import com.upeu.bomstart.models.Venta;
import com.upeu.bomstart.repository.VentaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * S10: venta con ORM. save(venta) guarda la cabecera y, por cascade = ALL, sus detalles.
 * Los reportes usan JPQL: consultas sobre las ENTIDADES (Venta, DetalleVenta), no sobre tablas.
 */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jpa", matchIfMissing = true)
public class VentaDaoJpa implements VentaDao {

    private final VentaRepository repositorio;
    private final EntityManager em;

    public VentaDaoJpa(VentaRepository repositorio, EntityManager em) {
        this.repositorio = repositorio;
        this.em = em;
    }

    @Override
    public Venta guardar(Venta venta) {
        return repositorio.save(venta);
    }

    @Override
    public Optional<Venta> buscarPorId(Long id) {
        return repositorio.buscarConDetalles(id);
    }

    @Override
    public List<Venta> listar(LocalDateTime desde, LocalDateTime hasta) {
        return repositorio.findByFechaGreaterThanEqualAndFechaLessThanOrderByFechaDescIdDesc(desde, hasta);
    }

    @Override
    public List<Venta> listarPorVendedor(LocalDateTime desde, LocalDateTime hasta, String vendedor) {
        return repositorio.findByFechaGreaterThanEqualAndFechaLessThanAndVendedorOrderByFechaDescIdDesc(desde, hasta, vendedor);
    }

    @Override
    public long sumarUnidades(LocalDateTime desde, LocalDateTime hasta) {
        Long total = em.createQuery("""
                        select coalesce(sum(d.cantidad), 0) from DetalleVenta d
                         where d.venta.fecha >= :desde and d.venta.fecha < :hasta""", Long.class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getSingleResult();
        return total != null ? total : 0;
    }

    @Override
    public List<VentaPorProducto> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta, int limite) {
        // "select new" crea un VentaPorProducto por cada fila del resultado
        return em.createQuery("""
                        select new com.upeu.bomstart.dto.VentaPorProducto(
                                 d.producto.codigo, d.producto.nombre, sum(d.cantidad), sum(d.subtotal))
                          from DetalleVenta d
                         where d.venta.fecha >= :desde and d.venta.fecha < :hasta
                         group by d.producto.codigo, d.producto.nombre
                         order by sum(d.cantidad) desc, sum(d.subtotal) desc""", VentaPorProducto.class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .setMaxResults(limite)
                .getResultList();
    }
}
