package com.ejemplo.mspedidos.controller;

import com.ejemplo.mspedidos.dto.PedidoRespuesta;
import com.ejemplo.mspedidos.dto.PedidoSolicitud;
import com.ejemplo.mspedidos.service.PedidoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidos;

    public PedidoController(PedidoService pedidos) {
        this.pedidos = pedidos;
    }

    @GetMapping
    public List<PedidoRespuesta> listar() {
        return pedidos.listar();
    }

    @GetMapping("/{id}")
    public PedidoRespuesta buscar(@PathVariable Integer id) {
        return pedidos.buscar(id);
    }

    @PostMapping
    public ResponseEntity<PedidoRespuesta> crear(@Valid @RequestBody PedidoSolicitud solicitud) {
        PedidoRespuesta pedido = pedidos.crear(solicitud);
        return ResponseEntity.created(URI.create("/pedido/" + pedido.id())).body(pedido);
    }

    @PutMapping("/{id}")
    public PedidoRespuesta actualizar(@PathVariable Integer id, @Valid @RequestBody PedidoSolicitud solicitud) {
        return pedidos.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        pedidos.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
