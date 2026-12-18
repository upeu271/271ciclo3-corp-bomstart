package com.upeu.bomstart;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** S14: corre UsuarioServiceContrato con el DAO Jpa. */
@SpringBootTest(properties = "bomstart.persistencia=jpa")
@ActiveProfiles("demo")
class UsuarioServiceJpaTests extends UsuarioServiceContrato {
}
