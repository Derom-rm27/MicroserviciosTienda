package com.ejemplo.msproducto.dto;

import java.math.BigDecimal;

public record ProductoResponse(
        Integer id, String nombre, BigDecimal precio, Integer categoriaId, Categoria categoria) {
}
