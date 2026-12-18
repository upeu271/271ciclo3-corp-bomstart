package com.upeu.bomstart;

import com.upeu.bomstart.models.Venta;
import com.upeu.bomstart.services.VentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * S14: pruebas funcionales de acceso. MockMvc simula el navegador (sin levantar Tomcat)
 * y pasa por la MISMA cadena de filtros de Spring Security que la aplicación real.
 * @WithMockUser simula un usuario con sesión; formLogin() prueba el login real con la tabla usuarios.
 * @Transactional: lo que registra una prueba se deshace al terminar.
 */
@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class SeguridadWebTests {

    private static final String MARZO = "?desde=2027-03-01&hasta=2027-03-31";

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private VentaService ventas;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    // ---------- Autenticación ----------

    @Test
    void sinSesionRedirigeAlLogin() throws Exception {
        mvc.perform(get("/ventas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void rutasPublicasNoPidenSesion() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/estado")).andExpect(status().isOk());
        mvc.perform(get("/css/app.css")).andExpect(status().isOk());
    }

    @Test
    void loginCorrectoConLaTablaUsuarios() throws Exception {
        mvc.perform(formLogin("/login").user("admin").password("admin123"))
                .andExpect(authenticated().withUsername("admin").withRoles("ADMIN"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void loginConContrasenaIncorrecta() throws Exception {
        mvc.perform(formLogin("/login").user("admin").password("equivocada"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void usuarioDesactivadoNoPuedeEntrar() throws Exception {
        mvc.perform(formLogin("/login").user("lucia").password("lucia1234"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void logoutCierraLaSesion() throws Exception {
        mvc.perform(post("/logout").with(csrf()))
                .andExpect(redirectedUrl("/login?salir"));
    }

    // ---------- Autorización por rol ----------

    @Test
    @WithMockUser(username = "vendedor", roles = "VENDEDOR")
    void vendedorVeElCatalogoPeroNoLoModifica() throws Exception {
        mvc.perform(get("/productos")).andExpect(status().isOk());
        mvc.perform(get("/productos/nuevo")).andExpect(status().isForbidden());
        mvc.perform(post("/productos/1/eliminar").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "vendedor", roles = "VENDEDOR")
    void vendedorNoVeReportesNiUsuarios() throws Exception {
        mvc.perform(get("/reportes/ventas")).andExpect(status().isForbidden());
        mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminEntraATodo() throws Exception {
        mvc.perform(get("/productos/nuevo")).andExpect(status().isOk());
        mvc.perform(get("/reportes/ventas" + MARZO)).andExpect(status().isOk());
        mvc.perform(get("/usuarios")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void postSinTokenCsrfSeRechaza() throws Exception {
        mvc.perform(post("/productos/1/eliminar")).andExpect(status().isForbidden());
    }

    // ---------- Consultas según el usuario activo ----------

    @Test
    @WithMockUser(username = "vendedor", roles = "VENDEDOR")
    void vendedorSoloVeSusVentas() throws Exception {
        // import.sql: en marzo, 3 ventas de "vendedor" y 2 de "admin"
        mvc.perform(get("/ventas" + MARZO))
                .andExpect(status().isOk())
                .andExpect(model().attribute("ventas", hasSize(3)))
                .andExpect(model().attribute("soloMias", true));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminVeTodasLasVentas() throws Exception {
        mvc.perform(get("/ventas" + MARZO))
                .andExpect(model().attribute("ventas", hasSize(5)));
    }

    @Test
    @WithMockUser(username = "vendedor", roles = "VENDEDOR")
    void vendedorNoAbreLaVentaDeOtro() throws Exception {
        mvc.perform(get("/ventas/1")).andExpect(status().isOk());          // es suya
        mvc.perform(get("/ventas/3")).andExpect(status().isForbidden());   // es de admin (INC-02)
    }

    @Test
    @WithMockUser(username = "vendedor", roles = "VENDEDOR")
    void laVentaSeRegistraANombreDelUsuarioDeLaSesion() throws Exception {
        mvc.perform(post("/ventas/registrar").with(csrf())
                        .param("cliente", "Cliente de prueba")
                        .param("vendedor", "admin")                 // intento de suplantación: se ignora
                        .param("detalles[0].producto.id", "6")
                        .param("detalles[0].cantidad", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/ventas/*"));

        List<Venta> hoy = ventas.listar(LocalDate.now(), LocalDate.now(), "vendedor");
        assertThat(hoy).extracting(Venta::getCliente).contains("Cliente de prueba");
    }

    @Test
    @WithMockUser(username = "vendedor", roles = "VENDEDOR")
    void accesoDenegadoMuestraLaPagina403() throws Exception {
        mvc.perform(get("/acceso-denegado")).andExpect(status().isOk());
    }
}
