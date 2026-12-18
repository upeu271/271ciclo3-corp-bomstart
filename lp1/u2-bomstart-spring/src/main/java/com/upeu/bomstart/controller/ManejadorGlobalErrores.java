package com.upeu.bomstart.controller;

import com.upeu.bomstart.services.RecursoNoEncontradoException;
import com.upeu.bomstart.services.ReglaNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Manejo global de excepciones (S8). @ControllerAdvice se aplica a TODOS los controladores:
 * en lugar de repetir try/catch en cada método, las excepciones que no se capturaron
 * llegan aquí y se convierten en una página de error propia, con el código HTTP correcto.
 *
 * Los errores no previstos (un fallo de la base de datos, un bug) los atiende Spring Boot
 * con templates/error/500.html; nunca se muestra la traza al usuario.
 */
@ControllerAdvice
public class ManejadorGlobalErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorGlobalErrores.class);

    /** Un id que no existe: /productos/99/editar → 404 Not Found */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(RecursoNoEncontradoException e, Model model) {
        model.addAttribute("mensaje", e.getMessage());
        return "error/404";
    }

    /** Una regla de negocio que se rompió fuera de un formulario → 409 Conflict */
    @ExceptionHandler(ReglaNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String reglaNegocio(ReglaNegocioException e, Model model) {
        log.warn("Regla de negocio: {}", e.getMessage());
        model.addAttribute("mensaje", e.getMessage());
        return "error/409";
    }
}
