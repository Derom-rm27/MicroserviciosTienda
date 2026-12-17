package com.ejemplo.mscompra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(clients = {CompraController.Catalogo.class, CompraController.Inventario.class, CompraController.Caja.class})
public class MsCompraServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsCompraServiceApplication.class, args);
    }
}
