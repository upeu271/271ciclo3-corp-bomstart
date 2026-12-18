package com.upeu.bomstart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de BomStart.
 * @SpringBootApplication activa la configuración automática y busca los componentes
 * (@Controller, @Service, @Repository) dentro de este paquete y sus subpaquetes.
 */
@SpringBootApplication
public class BomstartApplication {

    public static void main(String[] args) {
        SpringApplication.run(BomstartApplication.class, args);
    }
}
