package com.upeu.bomstart;

import com.upeu.bomstart.models.Categoria;
import com.upeu.bomstart.models.Producto;
import com.upeu.bomstart.services.CategoriaService;
import com.upeu.bomstart.services.ReporteService;
import com.upeu.bomstart.services.VentaService;
import com.upeu.bomstart.models.DetalleVenta;
import com.upeu.bomstart.models.Venta;
import com.upeu.bomstart.dto.ResumenVentas;
import org.springframework.transaction.annotation.Propagation;
import com.upeu.bomstart.services.ProductoService;
import com.upeu.bomstart.services.RecursoNoEncontradoException;
import com.upeu.bomstart.services.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas que deben pasar con CUALQUIER implementación del DAO: es el contrato.
 * ProductoDaoJdbcTests y ProductoDaoJpaTests heredan estas pruebas y solo cambian
 * la propiedad bomstart.persistencia. Si las dos pasan, el servicio no nota la diferencia.
 *
 * @Transactional en una prueba: al terminar cada método se hace rollback,
 * así cada prueba empieza con los 8 productos de import.sql.
 */
@Transactional
abstract class ProductoServiceContrato {

    @Autowired
    ProductoService servicio;

    @Autowired
    CategoriaService categorias;

    @Autowired
    VentaService ventas;

    @Autowired
    ReporteService reportes;

    private static final java.time.LocalDate MARZO_1 = java.time.LocalDate.of(2027, 3, 1);
    private static final java.time.LocalDate MARZO_31 = java.time.LocalDate.of(2027, 3, 31);
    private static final java.time.LocalDate SIEMPRE_DESDE = java.time.LocalDate.of(2000, 1, 1);
    private static final java.time.LocalDate SIEMPRE_HASTA = java.time.LocalDate.of(2100, 1, 1);

    /** Una venta como la arma el formulario: solo ids de producto y cantidades. */
    private Venta venta(long[][] lineas) {
        Venta v = new Venta();
        v.setCliente("Cliente de prueba");
        for (long[] l : lineas) {
            DetalleVenta d = new DetalleVenta();
            Producto p = new Producto();
            p.setId(l[0]);
            d.setProducto(p);
            d.setCantidad((int) l[1]);
            v.getDetalles().add(d);
        }
        return v;
    }

    private Producto nuevo(String codigo) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre("Fideos tallarín 500 g");
        p.setPrecio(new BigDecimal("3.80"));
        p.setStock(25);
        p.setActivo(true);
        p.setCategoria(new Categoria(1L)); // S9: del formulario llega solo el id
        return p;
    }

    // ---------------------------------------------------------------- consultas (S6)

    @Test
    void listaLosProductosDeImportSqlOrdenadosPorNombre() {
        assertThat(servicio.listar()).hasSize(8);
        assertThat(servicio.listar().get(0).getNombre()).isEqualTo("Aceite vegetal 1 L");
    }

    @Test
    void cuentaActivosYStockBajo() {
        assertThat(servicio.contar()).isEqualTo(8);
        assertThat(servicio.contarActivos()).isEqualTo(7);
        assertThat(servicio.contarStockBajo()).isEqualTo(3);
    }

    // ---------------------------------------------------------------- CRUD (S7)

    @Test
    void registraUnProductoNuevoConIdYFecha() {
        Producto guardado = servicio.guardar(nuevo(" abr-009 "));

        assertThat(guardado.getId()).isNotNull();
        assertThat(guardado.getCodigo()).isEqualTo("ABR-009");          // normalizado
        assertThat(guardado.getCreado()).isEqualTo(LocalDate.now());    // lo pone el sistema
        assertThat(servicio.contar()).isEqualTo(9);
        assertThat(servicio.buscar(guardado.getId()).getNombre()).isEqualTo("Fideos tallarín 500 g");
    }

    @Test
    void rechazaUnCodigoRepetido() {
        assertThatThrownBy(() -> servicio.guardar(nuevo("ABR-001")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ABR-001");
        assertThat(servicio.contar()).isEqualTo(8);
    }

    @Test
    void actualizaSinCambiarLaFechaDeRegistro() {
        Producto p = servicio.listar().get(0);
        LocalDate creado = p.getCreado();

        Producto cambios = nuevo(p.getCodigo());   // mismo código: es el suyo, no es repetido
        cambios.setId(p.getId());
        cambios.setNombre("Aceite vegetal 900 ml");
        cambios.setCreado(LocalDate.of(2000, 1, 1)); // aunque lo intenten, no se cambia
        servicio.guardar(cambios);

        Producto leido = servicio.buscar(p.getId());
        assertThat(leido.getNombre()).isEqualTo("Aceite vegetal 900 ml");
        assertThat(leido.getStock()).isEqualTo(25);
        assertThat(leido.getCreado()).isEqualTo(creado);
        assertThat(servicio.contar()).isEqualTo(8);
    }

    @Test
    void alEditarNoPuedeUsarElCodigoDeOtro() {
        Producto p = servicio.listar().get(0);
        Producto cambios = nuevo("ABR-002"); // código de otro producto
        cambios.setId(p.getId());

        assertThatThrownBy(() -> servicio.guardar(cambios)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void eliminaUnProducto() {
        Long id = servicio.listar().get(0).getId();
        servicio.eliminar(id);

        assertThat(servicio.contar()).isEqualTo(7);
        assertThatThrownBy(() -> servicio.buscar(id)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    // ---------------------------------------------------------------- objetos relacionados (S9)

    @Test
    void cadaProductoTraeSuCategoria() {
        Producto aceite = servicio.listar().get(0);
        assertThat(aceite.getCategoria().getNombre()).isEqualTo("Abarrotes");
        assertThat(servicio.listarPorCategoria(3L)).extracting(Producto::getCodigo).containsExactly("LAC-001", "LAC-002");
    }

    @Test
    void elServicioCargaLaCategoriaCompletaAlGuardar() {
        Producto guardado = servicio.guardar(nuevo("ABR-010"));
        assertThat(guardado.getCategoria().getNombre()).isEqualTo("Abarrotes");
    }

    @Test
    void rechazaUnProductoSinCategoriaOConCategoriaInexistente() {
        Producto sin = nuevo("ABR-011");
        sin.setCategoria(new Categoria());
        assertThatThrownBy(() -> servicio.guardar(sin)).isInstanceOf(ReglaNegocioException.class).hasMessageContaining("Elige");

        Producto otra = nuevo("ABR-012");
        otra.setCategoria(new Categoria(99L));
        assertThatThrownBy(() -> servicio.guardar(otra)).isInstanceOf(ReglaNegocioException.class).hasMessageContaining("ya no existe");
    }

    @Test
    void noEliminaUnaCategoriaConProductosPeroSiUnaVacia() {
        assertThatThrownBy(() -> categorias.eliminar(1L))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("tiene 3 productos");
        categorias.eliminar(5L); // Snacks no tiene productos
        assertThat(categorias.listar()).hasSize(4);
    }

    @Test
    void elNombreDeCategoriaEsUnicoSinImportarMayusculas() {
        Categoria c = new Categoria();
        c.setNombre("bebidas");
        assertThatThrownBy(() -> categorias.guardar(c)).isInstanceOf(ReglaNegocioException.class);
    }

    // ---------------------------------------------------------------- cabecera–detalle y reportes (S10)

    @Test
    void registraUnaVentaCalculaTotalesYDescuentaStock() {
        // LAC-001 (id 6, S/ 4.30, stock 36) aparece dos veces: se suman; BEB-001 (id 4, S/ 1.80, stock 60)
        Venta v = ventas.registrar(venta(new long[][]{{6, 2}, {4, 3}, {6, 1}}));

        assertThat(v.getId()).isNotNull();
        assertThat(v.getTotal()).isEqualByComparingTo("18.30"); // 3 × 4.30 + 3 × 1.80
        assertThat(servicio.buscar(6L).getStock()).isEqualTo(33);
        assertThat(servicio.buscar(4L).getStock()).isEqualTo(57);

        Venta leida = ventas.buscar(v.getId());
        assertThat(leida.getDetalles()).hasSize(2);
        assertThat(leida.getDetalles().get(0).getPrecioUnitario()).isEqualByComparingTo("4.30");
    }

    @Test
    void rechazaUnaVentaVaciaOConProductoInactivo() {
        assertThatThrownBy(() -> ventas.registrar(venta(new long[][]{})))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("al menos un producto");
        assertThatThrownBy(() -> ventas.registrar(venta(new long[][]{{5, 1}}))) // BEB-002 inactivo
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("inactivo");
    }

    /**
     * Atomicidad: la primera línea sí tiene stock, la segunda no. Se debe deshacer TODO.
     * Esta prueba corre fuera de la transacción de la prueba (NOT_SUPPORTED) para que el
     * rollback lo haga el servicio, como en la aplicación real.
     */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void siUnaLineaNoTieneStockNoSeGuardaNadaDeLaVenta() {
        int ventasAntes = ventas.listar(SIEMPRE_DESDE, SIEMPRE_HASTA, null).size();
        // ABR-003 (id 3) tiene 4; LAC-002 (id 7) tiene 3 y pedimos 10
        assertThatThrownBy(() -> ventas.registrar(venta(new long[][]{{3, 1}, {7, 10}})))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("Stock insuficiente");

        assertThat(servicio.buscar(3L).getStock()).isEqualTo(4);   // el descuento de la línea 1 se deshizo
        assertThat(ventas.listar(SIEMPRE_DESDE, SIEMPRE_HASTA, null)).hasSize(ventasAntes);
    }

    @Test
    void elReporteDeMarzoSumaLasVentasDeEjemplo() {
        ResumenVentas r = reportes.resumen(MARZO_1, MARZO_31);
        assertThat(r.ventas()).isEqualTo(5);
        assertThat(r.unidades()).isEqualTo(33);
        assertThat(r.total()).isEqualByComparingTo("288.10");
        assertThat(r.getTicketPromedio()).isEqualByComparingTo("57.62");

        assertThat(reportes.productosMasVendidos(MARZO_1, MARZO_31, 3))
                .extracting(f -> f.codigo() + ":" + f.unidades())
                .containsExactly("LAC-001:10", "BEB-001:9", "ABR-001:7");

        assertThat(reportes.ventasPorDia(MARZO_1, MARZO_31)).hasSize(4);
        assertThat(reportes.ventasPorDia(MARZO_1, MARZO_31).get(0).total()).isEqualByComparingTo("89.40");
    }

    @Test
    void filtraVentasPorVendedorYValidaElRango() {
        assertThat(ventas.listar(MARZO_1, MARZO_31, "admin")).hasSize(2);
        assertThatThrownBy(() -> ventas.listar(MARZO_31, MARZO_1, null)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void avisaCuandoNoExiste() {
        assertThatThrownBy(() -> servicio.buscar(999L)).isInstanceOf(RecursoNoEncontradoException.class);
        assertThatThrownBy(() -> servicio.eliminar(999L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
