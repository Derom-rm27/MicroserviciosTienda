package com.ejemplo.mspedidos.feign;

import com.ejemplo.mspedidos.dto.ClienteReferencia;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-cliente-service", path = "/cliente", fallbackFactory = ClienteFallbackFactory.class)
public interface ClienteFeign {

    @GetMapping("/{id}")
    ClienteReferencia buscar(@PathVariable("id") Integer id);
}
