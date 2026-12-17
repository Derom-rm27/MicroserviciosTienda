package com.ejemplo.msventa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(clients = {VentaController.Catalogo.class, VentaController.Inventario.class, VentaController.Caja.class})
public class MsVentaServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsVentaServiceApplication.class, args);
    }
}
