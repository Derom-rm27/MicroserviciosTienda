package com.ejemplo.mscatalogo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private String nombre;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal precio;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    protected Producto() {}

    public Producto(String nombre, BigDecimal precio, Categoria categoria) {
        actualizar(nombre, precio, categoria);
    }

    public void actualizar(String nombre, BigDecimal precio, Categoria categoria) {
        this.nombre = nombre.strip();
        this.precio = precio;
        this.categoria = categoria;
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecio() { return precio; }
    public Categoria getCategoria() { return categoria; }
}
