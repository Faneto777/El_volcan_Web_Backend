package com.elvolcan.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @Column(length = 20, nullable = false, unique = true)
    @NotBlank(message = "El código del producto es obligatorio")
    @Size(max = 20, message = "El código del producto no puede superar los 20 caracteres")
    private String id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100, message = "El nombre del producto no puede superar los 100 caracteres")
    private String nombre;

    @Column(length = 250)
    @Size(max = 250, message = "La descripción no puede superar los 250 caracteres")
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "El precio del producto es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 8 dígitos enteros y 2 decimales")
    private BigDecimal precio;

    @Column(nullable = false)
    @NotNull(message = "El stock del producto es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    private Integer stock = 0;

    @Column(name = "en_oferta")
    private Boolean oferta = false;

    @Column(name = "precio_oferta", precision = 10, scale = 2)
    @DecimalMin(value = "0.00", message = "El precio de oferta no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El precio de oferta admite hasta 8 dígitos enteros y 2 decimales")
    private BigDecimal precioOferta;

    @Column(name = "url_imagen", length = 500)
    @Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres")
    private String imagen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    @NotNull(message = "La categoría del producto es obligatoria")
    private Categoria categoria;
}
