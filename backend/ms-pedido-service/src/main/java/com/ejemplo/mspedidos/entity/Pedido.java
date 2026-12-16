package com.ejemplo.mspedidos.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer clienteId;

    @Column(nullable = false)
    private Integer productoId;

    @Column(nullable = false, updatable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 24, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Version
    private Long version;

    protected Pedido() {
    }

    public Pedido(Integer clienteId, Integer productoId, Integer cantidad, BigDecimal precio, EstadoPedido estado) {
        fecha = LocalDate.now();
        this.estado = EstadoPedido.PENDIENTE;
        actualizar(clienteId, productoId, cantidad, precio, estado);
    }

    public void actualizar(Integer clienteId, Integer productoId, Integer cantidad,
                           BigDecimal precioVigente, EstadoPedido estado) {
        if (!productoId.equals(this.productoId)) {
            precioUnitario = precioVigente;
        }
        this.clienteId = clienteId;
        this.productoId = productoId;
        this.cantidad = cantidad;
        total = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        if (estado != null) {
            this.estado = estado;
        }
    }

    public Integer getId() {
        return id;
    }

    public Integer getClienteId() {
        return clienteId;
    }

    public Integer getProductoId() {
        return productoId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public EstadoPedido getEstado() {
        return estado;
    }
}
