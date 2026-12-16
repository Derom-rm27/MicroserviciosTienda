package com.ejemplo.mscliente;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Clientes", version = "1.0"))
public class MsClienteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsClienteServiceApplication.class, args);
    }
}
