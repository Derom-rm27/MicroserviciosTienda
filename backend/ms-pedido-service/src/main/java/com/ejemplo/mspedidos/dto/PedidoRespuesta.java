package com.ejemplo.mspedidos.dto;

import com.ejemplo.mspedidos.entity.EstadoPedido;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PedidoRespuesta(Integer id, Integer clienteId, Integer productoId, LocalDate fecha, Integer cantidad,
                             BigDecimal precioUnitario, BigDecimal total, EstadoPedido estado,
                             ClienteReferencia cliente, ProductoReferencia producto) {
}
