package com.ejemplo.mscatalogo.controller;

import com.ejemplo.mscatalogo.entity.Categoria;
import com.ejemplo.mscatalogo.service.CategoriaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
@RequestMapping("/categoria")
public class CategoriaController {

    private static final Logger LOG = LoggerFactory.getLogger(CategoriaController.class);

    private final CategoriaService categorias;
    private final String puerto;

    public CategoriaController(CategoriaService categorias, @Value("${server.port}") String puerto) {
        this.categorias = categorias;
        this.puerto = puerto;
    }

    @GetMapping
    public List<Categoria> listar() {
        return categorias.listar();
    }

    @GetMapping("/{id}")
    public Categoria buscar(@PathVariable Integer id) {
        Categoria categoria = categorias.buscar(id);
        LOG.info("Categoría {} atendida por la instancia del puerto {}", id, puerto);
        return categoria;
    }

    @PostMapping
    public ResponseEntity<Categoria> crear(@Valid @RequestBody CategoriaRequest solicitud) {
        Categoria categoria = categorias.crear(solicitud.nombre());
        return ResponseEntity.created(URI.create("/categoria/" + categoria.getId())).body(categoria);
    }

    @PutMapping("/{id}")
    public Categoria actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaRequest solicitud) {
        return categorias.actualizar(id, solicitud.nombre());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        categorias.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
