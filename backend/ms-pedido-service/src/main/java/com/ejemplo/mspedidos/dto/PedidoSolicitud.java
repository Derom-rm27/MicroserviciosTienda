package com.ejemplo.mspedidos.dto;

import com.ejemplo.mspedidos.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoSolicitud(
        @NotNull @Positive Integer clienteId,
        @NotNull @Positive Integer productoId,
        @NotNull @Positive Integer cantidad,
        EstadoPedido estado) {
}
