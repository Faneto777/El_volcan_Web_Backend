package com.elvolcan.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemCarritoRequest(
        @NotBlank(message = "El identificador del producto es obligatorio")
        String productoId,
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser un número mayor que cero")
        Integer cantidad) {
}
