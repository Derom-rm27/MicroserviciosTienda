package com.ejemplo.mspedidos.feign;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class ProductoFallbackFactory implements FallbackFactory<ProductoFeign> {

    @Override
    public ProductoFeign create(Throwable causa) {
        return id -> { throw ReferenciaFallida.desde("el producto", causa); };
    }
}
