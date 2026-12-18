package com.upeu.bomstart.services;

/**
 * Se lanza cuando una operación viola una regla de negocio (por ejemplo, un código repetido).
 *
 * S8: puede indicar el campo del formulario al que pertenece el error ("codigo"), para que
 * el controlador lo muestre junto a ese campo con th:errors. Si no hay campo, es un error
 * general del formulario.
 */
public class ReglaNegocioException extends RuntimeException {

    private final String campo;

    public ReglaNegocioException(String mensaje) {
        this(null, mensaje);
    }

    public ReglaNegocioException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    /** Campo del formulario relacionado, o null si el error es general. */
    public String getCampo() {
        return campo;
    }
}
