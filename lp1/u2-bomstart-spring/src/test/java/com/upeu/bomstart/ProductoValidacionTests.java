package com.upeu.bomstart;

import com.upeu.bomstart.models.Producto;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * S8: pruebas de las reglas de formato (Bean Validation) sin arrancar Spring.
 * Es lo mismo que hace @Valid en el controlador, pero llamado a mano.
 */
class ProductoValidacionTests {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void preparar() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void cerrar() {
        fabrica.close();
    }

    private Producto valido() {
        Producto p = new Producto();
        p.setCodigo("ABR-009");
        p.setNombre("Fideos tallarín 500 g");
        p.setPrecio(new BigDecimal("3.80"));
        p.setStock(25);
        return p;
    }

    /** Devuelve los nombres de los campos con error. */
    private Set<String> camposConError(Producto p) {
        Set<ConstraintViolation<Producto>> errores = validador.validate(p);
        return errores.stream().map(e -> e.getPropertyPath().toString()).collect(Collectors.toSet());
    }

    @Test
    void unProductoCompletoNoTieneErrores() {
        assertThat(camposConError(valido())).isEmpty();
    }

    @Test
    void detectaCamposVacios() {
        Producto p = new Producto(); // todo vacío
        assertThat(camposConError(p)).contains("codigo", "nombre", "precio", "stock");
    }

    @Test
    void detectaCodigoConFormatoIncorrecto() {
        Producto p = valido();
        p.setCodigo("AB-1");
        assertThat(camposConError(p)).containsExactly("codigo");
    }

    @Test
    void detectaPrecioYStockFueraDeRango() {
        Producto p = valido();
        p.setPrecio(new BigDecimal("0.00"));
        p.setStock(-3);
        assertThat(camposConError(p)).containsExactlyInAnyOrder("precio", "stock");
    }

    @Test
    void elMensajeEstaEnEspanol() {
        Producto p = valido();
        p.setNombre("");
        String mensajes = validador.validate(p).stream().map(ConstraintViolation::getMessage).collect(Collectors.joining(" | "));
        assertThat(mensajes).contains("El nombre es obligatorio.");
    }
}
