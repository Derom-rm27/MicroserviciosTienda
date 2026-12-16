package com.ejemplo.mspedidos.feign;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class ClienteFallbackFactory implements FallbackFactory<ClienteFeign> {

    @Override
    public ClienteFeign create(Throwable causa) {
        return id -> { throw ReferenciaFallida.desde("el cliente", causa); };
    }
}
