package com.upeu.bomstart.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * S13: usuario del sistema. La contraseña NUNCA se guarda en texto plano:
 * la columna password guarda el hash BCrypt ($2a$10$...), que no se puede revertir.
 */
@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El usuario es obligatorio.")
    @Pattern(regexp = "^[a-z][a-z0-9._]{3,29}$",
            message = "De 4 a 30 caracteres: minúsculas, números, punto o guion bajo; empieza con una letra.")
    @Column(nullable = false, unique = true, length = 30)
    private String username;

    /** Hash BCrypt (60 caracteres). El formulario nunca lo muestra. */
    @Column(nullable = false, length = 60)
    private String password;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres.")
    @Column(nullable = false, length = 60)
    private String nombre;

    @NotNull(message = "Elige un rol.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Rol rol;

    @Column(nullable = false)
    private Boolean activo = true;
}
