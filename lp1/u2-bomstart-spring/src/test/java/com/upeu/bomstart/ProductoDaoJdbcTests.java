package com.upeu.bomstart;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Corre todas las pruebas de ProductoServiceContrato con el DAO Jdbc.
 * Perfil demo: H2 en memoria, no necesita MySQL.
 */
@SpringBootTest(properties = "bomstart.persistencia=jdbc")
@ActiveProfiles("demo")
class ProductoDaoJdbcTests extends ProductoServiceContrato {
}
