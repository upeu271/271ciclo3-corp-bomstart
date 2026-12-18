package com.upeu.bomstart.services;

import com.upeu.bomstart.dao.CategoriaDao;
import com.upeu.bomstart.dao.ProductoDao;
import com.upeu.bomstart.models.Categoria;
import com.upeu.bomstart.models.Producto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementación del servicio. Spring la crea (es un "bean") y le inyecta el DAO por el
 * constructor: inversión de control. El servicio no sabe si el DAO usa JDBC o JPA.
 *
 * @Transactional(readOnly = true) aplica a las consultas; las operaciones que escriben
 * se marcan con @Transactional para que se confirmen (commit) o se deshagan (rollback) juntas.
 */
@Service
@Transactional(readOnly = true)
public class ProductoServiceImpl implements ProductoService {

    /** Regla de negocio: menos de 5 unidades es stock bajo. */
    private static final int STOCK_MINIMO = 5;

    private final ProductoDao dao;
    private final CategoriaDao categoriaDao;

    public ProductoServiceImpl(ProductoDao dao, CategoriaDao categoriaDao) {
        this.dao = dao;
        this.categoriaDao = categoriaDao;
    }

    // ---------------------------------------------------------------- consultas (S6)

    @Override
    public List<Producto> listar() {
        return dao.listar();
    }

    @Override
    public long contar() {
        return dao.contar();
    }

    @Override
    public long contarActivos() {
        return dao.contarActivos();
    }

    @Override
    public long contarStockBajo() {
        return dao.contarStockBajo(STOCK_MINIMO);
    }

    // ---------------------------------------------------------------- CRUD (S7)

    @Override
    public Producto buscar(Long id) {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id + "."));
    }

    @Override
    @Transactional
    public Producto guardar(Producto p) {
        // 1. Normalizar: el código siempre en mayúsculas y sin espacios alrededor
        p.setCodigo(p.getCodigo() == null ? null : p.getCodigo().trim().toUpperCase());
        p.setNombre(p.getNombre() == null ? null : p.getNombre().trim());
        if (p.getActivo() == null) {
            p.setActivo(false); // checkbox sin marcar
        }

        // 2. Reglas de negocio. El formato (obligatorio, patrón, rangos) ya lo revisó
        //    Bean Validation en el controlador; aquí va lo que necesita la base de datos.
        if (p.getId() != null) {
            Producto actual = buscar(p.getId());    // ¿existe lo que se quiere editar?
            p.setCreado(actual.getCreado());        // la fecha de registro no se edita
        }
        p.setCategoria(categoriaValida(p.getCategoria()));   // S9: la asociación debe existir
        if (dao.existeCodigo(p.getCodigo(), p.getId())) {
            throw new ReglaNegocioException("codigo", "El código " + p.getCodigo() + " ya está registrado en otro producto.");
        }

        // 3. Datos que pone el sistema, no el usuario
        if (p.getId() == null) {
            p.setCreado(LocalDate.now());
        }
        return dao.guardar(p);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        buscar(id); // lanza RecursoNoEncontradoException si no existe
        dao.eliminar(id);
    }

    // ---------------------------------------------------------------- objetos relacionados (S9)

    @Override
    public List<Producto> listarPorCategoria(Long categoriaId) {
        categoriaDao.buscarPorId(categoriaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + categoriaId + "."));
        return dao.listarPorCategoria(categoriaId);
    }

    /**
     * Regla de asociación: todo producto pertenece a una categoría que existe.
     * Del formulario llega solo el id (categoria.id); aquí se reemplaza por la categoría completa.
     */
    private Categoria categoriaValida(Categoria elegida) {
        if (elegida == null || elegida.getId() == null) {
            throw new ReglaNegocioException("categoria", "Elige una categoría.");
        }
        return categoriaDao.buscarPorId(elegida.getId())
                .orElseThrow(() -> new ReglaNegocioException("categoria", "La categoría elegida ya no existe."));
    }
}
