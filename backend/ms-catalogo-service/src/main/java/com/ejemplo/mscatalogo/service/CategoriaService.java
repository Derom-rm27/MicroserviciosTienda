package com.ejemplo.mscatalogo.service;

import com.ejemplo.mscatalogo.entity.Categoria;
import com.ejemplo.mscatalogo.repository.CategoriaRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categorias;

    public CategoriaService(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    public List<Categoria> listar() {
        return categorias.findAll(Sort.by("id"));
    }

    public Categoria buscar(Integer id) {
        return categorias.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }

    @Transactional
    public Categoria crear(String nombre) {
        return categorias.save(new Categoria(nombre.strip()));
    }

    @Transactional
    public Categoria actualizar(Integer id, String nombre) {
        Categoria categoria = buscar(id);
        categoria.cambiarNombre(nombre.strip());
        return categoria;
    }

    @Transactional
    public void eliminar(Integer id) {
        categorias.delete(buscar(id));
        try {
            categorias.flush();
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría tiene productos registrados", error);
        }
    }
}
