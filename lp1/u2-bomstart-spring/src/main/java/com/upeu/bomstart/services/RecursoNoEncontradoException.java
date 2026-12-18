package com.upeu.bomstart.services;

/**
 * Se lanza cuando se pide un registro que no existe (por ejemplo, /productos/99/editar).
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
