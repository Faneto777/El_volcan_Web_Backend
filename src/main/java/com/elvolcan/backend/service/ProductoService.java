package com.elvolcan.backend.service;

import com.elvolcan.backend.model.Producto;
import com.elvolcan.backend.model.Categoria;
import com.elvolcan.backend.repository.CategoriaRepository;
import com.elvolcan.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoValidator validador;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           ProductoValidator validador) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.validador = validador;
    }

    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public Producto obtenerPorId(String id) {
        validador.validarId(id);
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public List<Producto> obtenerPorCategoria(Long categoriaId) {
        verificarCategoria(categoriaId);
        return productoRepository.findByCategoriaId(categoriaId);
    }

    public List<Producto> obtenerOfertas() {
        return productoRepository.findByOfertaTrue();
    }

    public Producto crear(Producto producto) {
        validador.validarProducto(producto, true);
        validarIdDisponible(producto.getId());
        producto.setCategoria(obtenerCategoria(producto.getCategoria()));
        return productoRepository.save(producto);
    }

    public Producto actualizar(String id, Producto datosActualizados) {
        validador.validarId(id);
        validador.validarProducto(datosActualizados, false);

        Producto producto = obtenerPorId(id);
        producto.setNombre(datosActualizados.getNombre());
        producto.setDescripcion(datosActualizados.getDescripcion());
        producto.setPrecio(datosActualizados.getPrecio());
        producto.setStock(datosActualizados.getStock());
        producto.setOferta(datosActualizados.getOferta());
        producto.setPrecioOferta(datosActualizados.getPrecioOferta());
        producto.setImagen(datosActualizados.getImagen());
        producto.setCategoria(obtenerCategoria(datosActualizados.getCategoria()));
        return productoRepository.save(producto);
    }

    public void eliminar(String id) {
        validador.validarId(id);
        Producto producto = obtenerPorId(id);
        productoRepository.delete(producto);
    }

    private Categoria obtenerCategoria(Categoria categoria) {
        if (categoria == null || !esIdCategoriaValido(categoria.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La categoria es obligatoria");
        }
        return categoriaRepository.findById(categoria.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "La categoria no existe"));
    }

    private void verificarCategoria(Long categoriaId) {
        if (!esIdCategoriaValido(categoriaId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El ID de la categoria es obligatorio");
        }
        if (!categoriaRepository.existsById(categoriaId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Categoria no encontrada");
        }
    }

    private void validarIdDisponible(String id) {
        if (productoRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un producto con ese ID");
        }
    }

    private boolean esIdCategoriaValido(Long categoriaId) {
        return categoriaId != null && categoriaId > 0;
    }
}
