
package com.swagvynil.swag_vynil_backend.service;

import com.swagvynil.swag_vynil_backend.dto.BoletaRequest;
import com.swagvynil.swag_vynil_backend.dto.BoletaResponse;
import com.swagvynil.swag_vynil_backend.dto.ReporteResponse;
import com.swagvynil.swag_vynil_backend.model.*;
import com.swagvynil.swag_vynil_backend.repository.BoletaRepository;
import com.swagvynil.swag_vynil_backend.repository.ProductoRepository;
import com.swagvynil.swag_vynil_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BoletaServiceTest {

    private BoletaRepository boletaRepo;
    private ProductoRepository productoRepo;
    private UsuarioRepository usuarioRepo;
    private BoletaService service;

    @BeforeEach
    void preparar() {
        boletaRepo = mock(BoletaRepository.class);
        productoRepo = mock(ProductoRepository.class);
        usuarioRepo = mock(UsuarioRepository.class);
        service = new BoletaService(boletaRepo, productoRepo, usuarioRepo);
    }

    @Test
    void crearUsuarioInexistenteDebeRechazar() {
        when(usuarioRepo.findByCorreo("inexistente@test.cl"))
                .thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.crear("inexistente@test.cl", solicitud(false, "Tarjeta", 1L, 1))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        verifyNoInteractions(productoRepo, boletaRepo);
    }

    @Test
    void crearCompraValidaDebeDescontarStockYGuardarBoleta() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProductoConStock(1L, "Vinilo A", 10000, 10);

        when(usuarioRepo.findByCorreo(usuario.getCorreo()))
                .thenReturn(Optional.of(usuario));
        when(productoRepo.findById(1L)).thenReturn(Optional.of(producto));
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse respuesta = service.crear(
                usuario.getCorreo(), solicitud(false, "Transferencia", 1L, 2)
        );

        assertEquals(16000, respuesta.total());
        assertEquals("COMPLETADA", respuesta.estado());
        assertEquals("Transferencia", respuesta.metodoPago());
        assertEquals(8, producto.getStock());
        assertEquals(1, respuesta.detalles().size());
        assertEquals(8000, respuesta.detalles().get(0).precioUnitario());
        verify(productoRepo).save(producto);
        verify(boletaRepo).save(any(Boleta.class));
    }

    @Test
    void crearMetodoPagoNuloDebeUsarTarjeta() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProductoConStock(1L, "Vinilo B", 5000, 5);

        when(usuarioRepo.findByCorreo(usuario.getCorreo()))
                .thenReturn(Optional.of(usuario));
        when(productoRepo.findById(1L)).thenReturn(Optional.of(producto));
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse respuesta = service.crear(
                usuario.getCorreo(), solicitud(false, null, 1L, 1)
        );

        assertEquals("Tarjeta", respuesta.metodoPago());
    }

    @Test
    void crearMetodoPagoEnBlancoDebeUsarTarjeta() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProductoConStock(1L, "Vinilo C", 5000, 5);

        when(usuarioRepo.findByCorreo(usuario.getCorreo()))
                .thenReturn(Optional.of(usuario));
        when(productoRepo.findById(1L)).thenReturn(Optional.of(producto));
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse respuesta = service.crear(
                usuario.getCorreo(), solicitud(false, "   ", 1L, 1)
        );

        assertEquals("Tarjeta", respuesta.metodoPago());
    }

    @Test
    void crearPagoRechazadoDebeGenerarBoletaFallidaSinDescontarStock() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProductoConStock(1L, "Vinilo D", 5000, 5);

        when(usuarioRepo.findByCorreo(usuario.getCorreo()))
                .thenReturn(Optional.of(usuario));
        when(productoRepo.findById(1L)).thenReturn(Optional.of(producto));
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaResponse respuesta = service.crear(
                usuario.getCorreo(), solicitud(true, "Tarjeta", 1L, 2)
        );

        assertEquals("FALLIDA", respuesta.estado());
        assertEquals(8000, respuesta.total());
        assertEquals(5, producto.getStock());
        verify(productoRepo, never()).save(any(Producto.class));
    }

    @Test
    void crearStockNuloDebeConsiderarseCero() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProductoConStock(1L, "Vinilo E", 5000, null);

        when(usuarioRepo.findByCorreo(usuario.getCorreo()))
                .thenReturn(Optional.of(usuario));
        when(productoRepo.findById(1L)).thenReturn(Optional.of(producto));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(usuario.getCorreo(), solicitud(false, "Tarjeta", 1L, 1))
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(boletaRepo, never()).save(any(Boleta.class));
    }

    @Test
    void crearStockInsuficienteDebeRechazar() {
        Usuario usuario = crearUsuario();
        Producto producto = crearProductoConStock(1L, "Vinilo F", 5000, 1);

        when(usuarioRepo.findByCorreo(usuario.getCorreo()))
                .thenReturn(Optional.of(usuario));
        when(productoRepo.findById(1L)).thenReturn(Optional.of(producto));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(usuario.getCorreo(), solicitud(false, "Tarjeta", 1L, 2))
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(productoRepo, never()).save(any(Producto.class));
        verify(boletaRepo, never()).save(any(Boleta.class));
    }

    @Test
    void crearProductoInexistenteDebeRechazar() {
        Usuario usuario = crearUsuario();

        when(usuarioRepo.findByCorreo(usuario.getCorreo()))
                .thenReturn(Optional.of(usuario));
        when(productoRepo.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(usuario.getCorreo(), solicitud(false, "Tarjeta", 1L, 1))
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(boletaRepo, never()).save(any(Boleta.class));
    }

    @Test
    void generarReporteSinBoletasCompletadasDebeRetornarValoresEnCero() {
        Boleta fallida = crearBoleta(EstadoBoleta.FALLIDA, 500);
        Boleta pendiente = crearBoleta(EstadoBoleta.PENDIENTE, 800);

        when(boletaRepo.findAllByOrderByFechaDesc())
                .thenReturn(List.of(fallida, pendiente));

        ReporteResponse respuesta = service.generarReporte();

        assertEquals(0, respuesta.ventasTotales());
        assertEquals(0L, respuesta.cantidadBoletas());
        assertEquals(0.0, respuesta.ticketPromedio());
        assertTrue(respuesta.productosMasVendidos().isEmpty());
    }

    @Test
    void generarReporteDebeCalcularVentasYProductosMasVendidos() {
        Producto producto1 = crearProducto(1L, "Vinilo A");
        Producto producto2 = crearProducto(2L, "Vinilo B");
        Producto producto3 = crearProducto(3L, "Vinilo C");
        Producto producto4 = crearProducto(4L, "Vinilo D");
        Producto producto5 = crearProducto(5L, "Vinilo E");
        Producto producto6 = crearProducto(6L, "Vinilo F");

        Boleta boleta1 = crearBoleta(EstadoBoleta.COMPLETADA, 1000);
        boleta1.getDetalles().add(crearDetalle(producto1, 2, 100));
        boleta1.getDetalles().add(crearDetalle(producto2, 5, 100));
        boleta1.getDetalles().add(crearDetalle(producto3, 4, 100));

        Boleta boleta2 = crearBoleta(EstadoBoleta.COMPLETADA, 2000);
        boleta2.getDetalles().add(crearDetalle(producto1, 4, 100));
        boleta2.getDetalles().add(crearDetalle(producto4, 3, 100));
        boleta2.getDetalles().add(crearDetalle(producto5, 2, 100));
        boleta2.getDetalles().add(crearDetalle(producto6, 1, 100));

        when(boletaRepo.findAllByOrderByFechaDesc())
                .thenReturn(List.of(boleta1, boleta2));

        ReporteResponse respuesta = service.generarReporte();

        assertEquals(3000, respuesta.ventasTotales());
        assertEquals(2L, respuesta.cantidadBoletas());
        assertEquals(1500.0, respuesta.ticketPromedio());

        List<ReporteResponse.ProductoVendido> productos =
                respuesta.productosMasVendidos();

        assertEquals(5, productos.size());
        assertEquals(
                List.of(1L, 2L, 3L, 4L, 5L),
                productos.stream()
                        .map(ReporteResponse.ProductoVendido::productoId)
                        .toList()
        );

        assertEquals(6L, productos.get(0).unidadesVendidas());
        assertEquals("Vinilo A", productos.get(0).nombre());
        assertEquals(600, productos.get(0).totalVendido());
    }

    private BoletaRequest solicitud(
            Boolean rechazado, String metodo, Long productoId, int cantidad) {
        return new BoletaRequest(
                List.of(new BoletaRequest.Item(productoId, cantidad)),
                "Calle 123",
                null,
                "Metropolitana",
                "Melipilla",
                "Indicaciones",
                metodo,
                rechazado
        );
    }

    private Usuario crearUsuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setRun("12345678-5");
        usuario.setNombre("Usuario");
        usuario.setApellidos("Prueba");
        usuario.setCorreo("prueba@test.cl");
        return usuario;
    }

    private Producto crearProductoConStock(
            Long id, String nombre, int precio, Integer stock) {
        Producto producto = crearProducto(id, nombre);
        producto.setPrecio(precio);
        producto.setDescuento(20);
        producto.setStock(stock);
        return producto;
    }

    private Boleta crearBoleta(EstadoBoleta estado, int total) {
        Boleta boleta = new Boleta();
        boleta.setEstado(estado);
        boleta.setTotal(total);
        return boleta;
    }

    private Producto crearProducto(Long id, String nombre) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        return producto;
    }

    private DetalleBoleta crearDetalle(
            Producto producto, int cantidad, int precioUnitario) {
        DetalleBoleta detalle = new DetalleBoleta();
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(precioUnitario);
        return detalle;
    }
}
