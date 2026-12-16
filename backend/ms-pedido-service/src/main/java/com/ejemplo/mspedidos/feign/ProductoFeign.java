package com.ejemplo.mspedidos.feign;

import com.ejemplo.mspedidos.dto.ProductoReferencia;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-producto-service", path = "/producto", fallbackFactory = ProductoFallbackFactory.class)
public interface ProductoFeign {

    @GetMapping("/{id}")
    ProductoReferencia buscar(@PathVariable("id") Integer id);
}
