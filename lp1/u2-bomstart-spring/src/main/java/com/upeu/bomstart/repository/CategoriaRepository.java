package com.upeu.bomstart.repository;

import com.upeu.bomstart.models.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

/** S9: repositorio de Spring Data para Categoria. */
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
