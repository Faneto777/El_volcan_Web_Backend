package com.elvolcan.backend.service;

import com.elvolcan.backend.model.Producto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrecioServiceTest {

    private final PrecioService precioService = new PrecioService();

    @Test
    void deberiaCalcularPrecioDeOfertaSinModificarPrecioBase() {
        Producto producto = producto("GLP-5", new BigDecimal("10000"));
        producto.setOferta(true);
        producto.setPrecioOferta(new BigDecimal("8500"));

        BigDecimal resultado = precioService.calcularPrecioFinal(producto);

        assertEquals(new BigDecimal("8500"), resultado);
        assertEquals(new BigDecimal("10000"), producto.getPrecio());
    }

    @Test
    void deberiaUsarPrecioNormalCuandoNoHayOferta() {
        Producto producto = producto("GLP-5", new BigDecimal("10000"));

        BigDecimal resultado = precioService.calcularPrecioFinal(producto);

        assertEquals(new BigDecimal("10000"), resultado);
    }

    private Producto producto(String id, BigDecimal precio) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setPrecio(precio);
        producto.setStock(5);
        return producto;
    }
}
