package com.upeu.bomstart.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * S9: objeto de clasificación. Cada Producto pertenece a una Categoria (muchos a uno).
 * Es la misma entidad de la Unidad 1 (categorias.html) y del modelo de BD1.
 */
@Entity
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 40, message = "El nombre debe tener entre 3 y 40 caracteres.")
    @Column(nullable = false, unique = true, length = 40)
    private String nombre;

    @Size(max = 150, message = "La descripción admite hasta 150 caracteres.")
    @Column(length = 150)
    private String descripcion;

    public Categoria(Long id) {
        this.id = id;
    }
}
