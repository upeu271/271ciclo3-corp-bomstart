package com.upeu.bomstart.dao;

import com.upeu.bomstart.models.Categoria;
import com.upeu.bomstart.repository.CategoriaRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** S9: DAO de categorías con ORM (Spring Data JPA). */
@Repository
@ConditionalOnProperty(name = "bomstart.persistencia", havingValue = "jpa", matchIfMissing = true)
public class CategoriaDaoJpa implements CategoriaDao {

    private final CategoriaRepository repositorio;

    public CategoriaDaoJpa(CategoriaRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Categoria> listar() {
        return repositorio.findAll(Sort.by("nombre"));
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    @Override
    public boolean existeNombre(String nombre, Long excluirId) {
        return (excluirId == null)
                ? repositorio.existsByNombreIgnoreCase(nombre)
                : repositorio.existsByNombreIgnoreCaseAndIdNot(nombre, excluirId);
    }

    @Override
    public Categoria guardar(Categoria categoria) {
        return repositorio.save(categoria);
    }

    @Override
    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }
}
