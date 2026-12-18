package com.upeu.bomstart.services;

import com.upeu.bomstart.dao.CategoriaDao;
import com.upeu.bomstart.dao.ProductoDao;
import com.upeu.bomstart.models.Categoria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * S9: reglas de las categorías.
 * - El nombre es único (sin distinguir mayúsculas).
 * - Regla de asociación: no se elimina una categoría que tiene productos;
 *   primero hay que mover o eliminar esos productos.
 */
@Service
@Transactional(readOnly = true)
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaDao dao;
    private final ProductoDao productoDao;

    public CategoriaServiceImpl(CategoriaDao dao, ProductoDao productoDao) {
        this.dao = dao;
        this.productoDao = productoDao;
    }

    @Override
    public List<Categoria> listar() {
        return dao.listar();
    }

    @Override
    public Categoria buscar(Long id) {
        return dao.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + id + "."));
    }

    @Override
    public long contarProductos(Long id) {
        return productoDao.contarPorCategoria(id);
    }

    @Override
    @Transactional
    public Categoria guardar(Categoria c) {
        c.setNombre(c.getNombre() == null ? null : c.getNombre().trim());
        if (c.getId() != null) {
            buscar(c.getId());
        }
        if (dao.existeNombre(c.getNombre(), c.getId())) {
            throw new ReglaNegocioException("nombre", "Ya existe la categoría " + c.getNombre() + ".");
        }
        return dao.guardar(c);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Categoria c = buscar(id);
        long enUso = productoDao.contarPorCategoria(id);
        if (enUso > 0) {
            throw new ReglaNegocioException("No se puede eliminar " + c.getNombre() + ": tiene " + enUso
                    + (enUso == 1 ? " producto" : " productos") + ". Muévelos a otra categoría primero.");
        }
        dao.eliminar(id);
    }
}
