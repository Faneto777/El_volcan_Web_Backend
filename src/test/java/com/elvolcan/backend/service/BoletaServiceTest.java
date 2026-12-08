package com.elvolcan.backend.service;

import com.elvolcan.backend.dto.CrearBoletaRequest;
import com.elvolcan.backend.dto.ItemCarritoRequest;
import com.elvolcan.backend.model.Boleta;
import com.elvolcan.backend.model.DetalleBoleta;
import com.elvolcan.backend.model.Producto;
import com.elvolcan.backend.model.Usuario;
import com.elvolcan.backend.repository.BoletaRepository;
import com.elvolcan.backend.repository.ProductoRepository;
import com.elvolcan.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.elvolcan.backend.exception.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock private BoletaRepository boletaRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private PrecioService precioService;

    private BoletaService boletaService;

    @BeforeEach
    void setUp() {
        boletaService = new BoletaService(
                boletaRepository,
                productoRepository,
                usuarioRepository,
                precioService);
    }

    @Test
    void deberiaCrearBoletaYDescontarStock() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cliente@elvolcan.cl");
        Producto producto = new Producto();
        producto.setId("CL001");
        producto.setNombre("Cilindro 5 kg");
        producto.setStock(5);
        CrearBoletaRequest request = new CrearBoletaRequest(
                List.of(new ItemCarritoRequest("CL001", 2)));

        when(usuarioRepository.findByEmail("cliente@elvolcan.cl")).thenReturn(Optional.of(usuario));
        when(productoRepository.buscarPorIdConBloqueo("CL001")).thenReturn(Optional.of(producto));
        when(precioService.calcularPrecioFinal(producto)).thenReturn(new BigDecimal("6500"));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Boleta resultado = boletaService.comprar(request, "cliente@elvolcan.cl");

        assertEquals(3, producto.getStock());
        assertEquals(new BigDecimal("13000"), resultado.getTotal());
        assertEquals(1, resultado.getDetalles().size());
        verify(boletaRepository).save(resultado);
    }

    @Test
    void deberiaRechazarCompraSinStockSuficiente() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cliente@elvolcan.cl");
        Producto producto = new Producto();
        producto.setId("CL001");
        producto.setNombre("Cilindro 5 kg");
        producto.setStock(1);
        CrearBoletaRequest request = new CrearBoletaRequest(
                List.of(new ItemCarritoRequest("CL001", 2)));

        when(usuarioRepository.findByEmail("cliente@elvolcan.cl")).thenReturn(Optional.of(usuario));
        when(productoRepository.buscarPorIdConBloqueo("CL001")).thenReturn(Optional.of(producto));

        NegocioException exception = assertThrows(
                NegocioException.class,
                () -> boletaService.comprar(request, "cliente@elvolcan.cl"));

        assertInstanceOf(ConflictoException.class, exception);
        assertEquals(1, producto.getStock());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarProductosRepetidosEnElCarrito() {
        CrearBoletaRequest request = new CrearBoletaRequest(List.of(
                new ItemCarritoRequest("CL001", 1),
                new ItemCarritoRequest("CL001", 2)));

        NegocioException exception = assertThrows(
                NegocioException.class,
                () -> boletaService.comprar(request, "cliente@elvolcan.cl"));

        assertInstanceOf(ReglaNegocioException.class, exception);
        verify(usuarioRepository, never()).findByEmail(any());
        verify(productoRepository, never()).buscarPorIdConBloqueo(any());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void deberiaRechazarCarritoVacio() {
        CrearBoletaRequest request = new CrearBoletaRequest(List.of());

        NegocioException exception = assertThrows(
                NegocioException.class,
                () -> boletaService.comprar(request, "cliente@elvolcan.cl"));

        assertInstanceOf(ReglaNegocioException.class, exception);
        verify(usuarioRepository, never()).findByEmail(any());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void deberiaConsultarSoloLasComprasDelUsuario() {
        Boleta boleta = new Boleta();
        boleta.setId(10L);
        when(boletaRepository.findAllByUsuarioEmailOrderByFechaDesc("cliente@elvolcan.cl"))
                .thenReturn(List.of(boleta));

        List<Boleta> resultado = boletaService.obtenerMisCompras("cliente@elvolcan.cl");

        assertEquals(List.of(boleta), resultado);
        verify(boletaRepository)
                .findAllByUsuarioEmailOrderByFechaDesc("cliente@elvolcan.cl");
    }

    @Test
    void deberiaAnularBoletaYDevolverStock() {
        Producto producto = new Producto();
        producto.setId("CL001");
        producto.setStock(3);
        DetalleBoleta detalle = new DetalleBoleta();
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        Boleta boleta = new Boleta();
        boleta.setId(10L);
        boleta.getDetalles().add(detalle);

        when(boletaRepository.findById(10L)).thenReturn(Optional.of(boleta));
        when(productoRepository.buscarPorIdConBloqueo("CL001")).thenReturn(Optional.of(producto));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Boleta resultado = boletaService.anular(10L);

        assertEquals("ANULADA", resultado.getEstado());
        assertEquals(5, producto.getStock());
        verify(boletaRepository).save(boleta);
    }

    @Test
    void deberiaRechazarAnularBoletaYaAnulada() {
        Boleta boleta = new Boleta();
        boleta.setId(10L);
        boleta.setEstado("ANULADA");
        when(boletaRepository.findById(10L)).thenReturn(Optional.of(boleta));

        NegocioException exception = assertThrows(
                NegocioException.class,
                () -> boletaService.anular(10L));

        assertInstanceOf(ConflictoException.class, exception);
        verify(productoRepository, never()).buscarPorIdConBloqueo(any());
        verify(boletaRepository, never()).save(any());
    }

    @Test
    void deberiaImpedirAClienteVerBoletaAjena() {
        Usuario dueno = new Usuario();
        dueno.setEmail("otro@elvolcan.cl");
        Boleta boleta = new Boleta();
        boleta.setId(10L);
        boleta.setUsuario(dueno);
        when(boletaRepository.findById(10L)).thenReturn(Optional.of(boleta));

        NegocioException exception = assertThrows(
                NegocioException.class,
                () -> boletaService.obtenerPorId(10L, "cliente@elvolcan.cl", false));

        assertInstanceOf(AccesoDenegadoException.class, exception);
    }

    @Test
    void deberiaPermitirAVendedorVerCualquierBoleta() {
        Usuario dueno = new Usuario();
        dueno.setEmail("otro@elvolcan.cl");
        Boleta boleta = new Boleta();
        boleta.setId(10L);
        boleta.setUsuario(dueno);
        when(boletaRepository.findById(10L)).thenReturn(Optional.of(boleta));

        Boleta resultado = boletaService.obtenerPorId(10L, "vendedor@elvolcan.cl", true);

        assertEquals(boleta, resultado);
    }
}
