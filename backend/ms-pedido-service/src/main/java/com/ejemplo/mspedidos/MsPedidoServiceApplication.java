package com.ejemplo.mspedidos;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@OpenAPIDefinition(info = @Info(title = "API Pedidos", version = "1.0"))
public class MsPedidoServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsPedidoServiceApplication.class, args);
    }
}
