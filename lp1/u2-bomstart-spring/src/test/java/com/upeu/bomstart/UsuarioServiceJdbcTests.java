package com.upeu.bomstart;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** S14: corre UsuarioServiceContrato con el DAO Jdbc. */
@SpringBootTest(properties = "bomstart.persistencia=jdbc")
@ActiveProfiles("demo")
class UsuarioServiceJdbcTests extends UsuarioServiceContrato {
}
