package com.ejemplo.mscliente.controller;

import com.ejemplo.mscliente.dto.ClienteSolicitud;
import com.ejemplo.mscliente.entity.Cliente;
import com.ejemplo.mscliente.service.ClienteService;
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
@RequestMapping("/cliente")
public class ClienteController {

    private final ClienteService clientes;

    public ClienteController(ClienteService clientes) {
        this.clientes = clientes;
    }

    @GetMapping
    public List<Cliente> listar() {
        return clientes.listar();
    }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Integer id) {
        return clientes.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody ClienteSolicitud solicitud) {
        Cliente cliente = clientes.crear(solicitud);
        return ResponseEntity.created(URI.create("/cliente/" + cliente.getId())).body(cliente);
    }

    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Integer id, @Valid @RequestBody ClienteSolicitud solicitud) {
        return clientes.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        clientes.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
