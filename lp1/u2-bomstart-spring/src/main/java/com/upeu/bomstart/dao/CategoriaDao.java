package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Categoria;

import java.util.List;
import java.util.Optional;

/** S9: contrato de acceso a datos de Categoria, con implementación JDBC y JPA como ProductoDao. */
public interface CategoriaDao {

    List<Categoria> listar();

    Optional<Categoria> buscarPorId(Long id);

    /** ¿Otra categoría ya usa este nombre? (sin distinguir mayúsculas). Al editar se excluye el propio id. */
    boolean existeNombre(String nombre, Long excluirId);

    Categoria guardar(Categoria categoria);

    void eliminar(Long id);
}
