package com.elvolcan.backend.service;

import com.elvolcan.backend.model.Producto;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;


@Component
public class ProductoValidator {

    public void validarId(String id) {
        if (id == null || id.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El ID del producto es obligatorio");
        }
        if (id.trim().length() > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del producto no puede superar los 20 caracteres");
        }
    }

    public void validarProducto(Producto producto, boolean requiereId) {
        if (producto == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El producto es obligatorio");
        }

        if (requiereId) {
            validarId(producto.getId());
        }

        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El nombre del producto es obligatorio");
        }
        if (producto.getNombre().trim().length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre del producto no puede superar los 100 caracteres");
        }
        if (producto.getPrecio() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El precio del producto es obligatorio");
        }
        if (producto.getPrecio().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El precio no puede ser negativo");
        }
        if (producto.getPrecio().scale() > 2
                || producto.getPrecio().precision() - producto.getPrecio().scale() > 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio debe tener hasta 10 dígitos y 2 decimales");
        }
        validarStock(producto.getStock());
        validarPrecioOferta(producto);
    }

    private void validarStock(Integer stock) {
        if (stock == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El stock del producto es obligatorio");
        }
        if (stock < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El stock no puede ser negativo");
        }
    }

    private void validarPrecioOferta(Producto producto) {
        if (!Boolean.TRUE.equals(producto.getOferta())) {
            return;
        }
        if (producto.getPrecioOferta() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio de oferta es obligatorio cuando el producto está en oferta");
        }
        if (producto.getPrecioOferta().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio de oferta no puede ser negativo");
        }
        if (producto.getPrecioOferta().compareTo(producto.getPrecio()) >= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio de oferta debe ser menor que el precio normal");
        }
        if (producto.getPrecioOferta().scale() > 2
                || producto.getPrecioOferta().precision()
                - producto.getPrecioOferta().scale() > 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio de oferta debe tener hasta 10 digitos y 2 decimales");
        }
    }
}
