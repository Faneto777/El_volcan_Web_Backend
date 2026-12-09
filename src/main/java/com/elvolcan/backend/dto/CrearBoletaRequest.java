package com.elvolcan.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CrearBoletaRequest(
        @NotEmpty(message = "El carrito debe incluir al menos un producto")
        List<@NotNull(message = "El carrito contiene un producto vacío") @Valid ItemCarritoRequest> items) {
}
