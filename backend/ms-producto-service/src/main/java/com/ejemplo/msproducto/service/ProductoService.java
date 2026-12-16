package com.ejemplo.msproducto.service;

import com.ejemplo.msproducto.dto.Categoria;
import com.ejemplo.msproducto.dto.ProductoRequest;
import com.ejemplo.msproducto.dto.ProductoResponse;
import com.ejemplo.msproducto.entity.Producto;
import com.ejemplo.msproducto.feign.CategoriaFeign;
import com.ejemplo.msproducto.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaFeign catalogo;

    public ProductoService(ProductoRepository productos, CategoriaFeign catalogo) {
        this.productos = productos;
        this.catalogo = catalogo;
    }

    public List<ProductoResponse> listar() {
        return productos.findAll(Sort.by("id")).stream().map(this::conCategoria).toList();
    }

    public ProductoResponse buscar(Integer id) {
        return conCategoria(buscarProducto(id));
    }

    public ProductoResponse crear(ProductoRequest solicitud) {
        Producto producto = new Producto(solicitud.nombre(), solicitud.precio(), solicitud.categoriaId());
        return respuesta(productos.save(producto), null);
    }

    @Transactional
    public ProductoResponse actualizar(Integer id, ProductoRequest solicitud) {
        Producto producto = buscarProducto(id);
        producto.actualizar(solicitud.nombre(), solicitud.precio(), solicitud.categoriaId());
        return respuesta(producto, null);
    }

    @Transactional
    public void eliminar(Integer id) {
        productos.delete(buscarProducto(id));
    }

    private Producto buscarProducto(Integer id) {
        return productos.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    private ProductoResponse conCategoria(Producto producto) {
        return respuesta(producto, catalogo.buscarPorId(producto.getCategoriaId()));
    }

    private ProductoResponse respuesta(Producto producto, Categoria categoria) {
        return new ProductoResponse(producto.getId(), producto.getNombre(), producto.getPrecio(),
                producto.getCategoriaId(), categoria);
    }
}
