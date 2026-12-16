package com.ejemplo.msproducto.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal precio;

    @Column(name = "categoria_id", nullable = false)
    private Integer categoriaId;

    protected Producto() {
    }

    public Producto(String nombre, BigDecimal precio, Integer categoriaId) {
        actualizar(nombre, precio, categoriaId);
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public Integer getCategoriaId() {
        return categoriaId;
    }

    public void actualizar(String nombre, BigDecimal precio, Integer categoriaId) {
        this.nombre = nombre.strip();
        this.precio = precio;
        this.categoriaId = categoriaId;
    }
}
