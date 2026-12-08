package com.elvolcan.backend.service;

import com.elvolcan.backend.model.Producto;
import org.springframework.stereotype.Service;
import com.elvolcan.backend.exception.ReglaNegocioException;

import java.math.BigDecimal;

@Service
public class PrecioService {

    public BigDecimal calcularPrecioFinal(Producto producto) {
        if (producto == null || producto.getPrecio() == null) {
            throw new ReglaNegocioException("El producto y su precio son obligatorios");
        }
        if (Boolean.TRUE.equals(producto.getOferta())
                && producto.getPrecioOferta() != null) {
            return producto.getPrecioOferta();
        }
        return producto.getPrecio();
    }
}
