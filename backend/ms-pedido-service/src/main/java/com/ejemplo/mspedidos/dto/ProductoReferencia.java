package com.ejemplo.mspedidos.dto;

import java.math.BigDecimal;

public record ProductoReferencia(Integer id, String nombre, BigDecimal precio) {
}
