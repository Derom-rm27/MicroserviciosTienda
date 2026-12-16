package com.ejemplo.mspedidos.feign;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class ReferenciaFallida extends ResponseStatusException {

    private ReferenciaFallida(HttpStatus estado, String mensaje, Throwable causa) {
        super(estado, mensaje, causa);
    }

    static ReferenciaFallida desde(String recurso, Throwable causa) {
        for (Throwable actual = causa; actual != null; actual = actual.getCause()) {
            if (actual instanceof FeignException.NotFound) {
                return new ReferenciaFallida(HttpStatus.NOT_FOUND, "No se encontró " + recurso, causa);
            }
        }
        return new ReferenciaFallida(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo consultar " + recurso, causa);
    }
}
