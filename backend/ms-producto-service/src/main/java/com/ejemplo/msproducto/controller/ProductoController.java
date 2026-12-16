package com.ejemplo.msproducto.controller;

import com.ejemplo.msproducto.dto.ProductoRequest;
import com.ejemplo.msproducto.dto.ProductoResponse;
import com.ejemplo.msproducto.service.ProductoService;
import jakarta.validation.Valid;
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
@RequestMapping("/producto")
public class ProductoController {

    private final ProductoService productos;

    public ProductoController(ProductoService productos) {
        this.productos = productos;
    }

    @GetMapping
    public List<ProductoResponse> listar() {
        return productos.listar();
    }

    @GetMapping("/{id}")
    public ProductoResponse buscar(@PathVariable Integer id) {
        return productos.buscar(id);
    }

    @PostMapping
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest solicitud) {
        return productos.crear(solicitud);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoRequest solicitud) {
        return productos.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productos.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
