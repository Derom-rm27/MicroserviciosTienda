package com.ejemplo.mspedidos.repository;

import com.ejemplo.mspedidos.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
}
