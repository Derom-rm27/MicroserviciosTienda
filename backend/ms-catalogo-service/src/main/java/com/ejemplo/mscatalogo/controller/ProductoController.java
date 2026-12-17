package com.ejemplo.mscatalogo.controller;

import com.ejemplo.mscatalogo.entity.Categoria;
import com.ejemplo.mscatalogo.entity.Producto;
import com.ejemplo.mscatalogo.repository.CategoriaRepository;
import com.ejemplo.mscatalogo.repository.ProductoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/producto")
@Transactional
public class ProductoController {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;

    public ProductoController(ProductoRepository productos, CategoriaRepository categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    @GetMapping
    public List<Respuesta> listar() {
        return productos.findAll(Sort.by("id")).stream().map(ProductoController::respuesta).toList();
    }

    @GetMapping("/{id}")
    public Respuesta buscar(@PathVariable Integer id) {
        return respuesta(producto(id));
    }

    @PostMapping
    public Respuesta crear(@Valid @RequestBody Solicitud solicitud) {
        return respuesta(productos.save(new Producto(solicitud.nombre(), solicitud.precio(),
                categoria(solicitud.categoriaId()))));
    }

    @PutMapping("/{id}")
    public Respuesta actualizar(@PathVariable Integer id, @Valid @RequestBody Solicitud solicitud) {
        Producto producto = producto(id);
        producto.actualizar(solicitud.nombre(), solicitud.precio(), categoria(solicitud.categoriaId()));
        return respuesta(producto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Integer id) {
        productos.delete(producto(id));
    }

    private Producto producto(Integer id) {
        return productos.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    private Categoria categoria(Integer id) {
        return categorias.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }

    private static Respuesta respuesta(Producto producto) {
        Categoria categoria = producto.getCategoria();
        return new Respuesta(producto.getId(), producto.getNombre(), producto.getPrecio(), categoria.getId(),
                new CategoriaResumen(categoria.getId(), categoria.getNombre()));
    }

    public record Solicitud(@NotBlank @Size(max = 255) String nombre,
            @NotNull @PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal precio,
            @NotNull @Positive Integer categoriaId) {}
    public record CategoriaResumen(Integer id, String nombre) {}
    public record Respuesta(Integer id, String nombre, BigDecimal precio, Integer categoriaId,
            CategoriaResumen categoria) {}
}
