package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Producto;
import com.upeu.bomstart.repository.ProductoRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * DAO con ORM: JPA/Hibernate a través del repositorio de Spring Data.
 * No escribimos SQL: Hibernate lo genera a partir de la entidad y de los nombres de los métodos.
 *
 * Es la implementación por defecto (bomstart.persistencia=jpa o sin la propiedad).
 */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jpa", matchIfMissing = true)
public class ProductoDaoJpa implements ProductoDao {

    private final ProductoRepository repositorio;

    public ProductoDaoJpa(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    // ---------------------------------------------------------------- consultas (S6)

    @Override
    public List<Producto> listar() {
        return repositorio.findAll(Sort.by("nombre"));
    }

    @Override
    public long contar() {
        return repositorio.count();
    }

    @Override
    public long contarActivos() {
        return repositorio.countByActivoTrue();
    }

    @Override
    public long contarStockBajo(int limite) {
        return repositorio.countByStockLessThan(limite);
    }

    // ---------------------------------------------------------------- CRUD (S7)

    @Override
    public Optional<Producto> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public boolean existeCodigo(String codigo, Long excluirId) {
        return (excluirId == null)
                ? repositorio.existsByCodigo(codigo)
                : repositorio.existsByCodigoAndIdNot(codigo, excluirId);
    }

    @Override
    public Producto guardar(Producto producto) {
        // save hace INSERT si el id es null y UPDATE (merge) si ya tiene id
        return repositorio.save(producto);
    }

    @Override
    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    // ---------------------------------------------------------------- objetos relacionados (S9)

    @Override
    public List<Producto> listarPorCategoria(Long categoriaId) {
        return repositorio.findByCategoriaIdOrderByNombre(categoriaId);
    }

    @Override
    public long contarPorCategoria(Long categoriaId) {
        return repositorio.countByCategoriaId(categoriaId);
    }

    // ---------------------------------------------------------------- operaciones del dominio (S10)

    @Override
    public boolean descontarStock(Long productoId, int cantidad) {
        return repositorio.descontarStock(productoId, cantidad) == 1;
    }
}
