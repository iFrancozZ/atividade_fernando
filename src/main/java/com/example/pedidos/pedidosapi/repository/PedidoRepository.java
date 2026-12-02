package com.example.pedidos.pedidosapi.repository;

import com.example.pedidos.pedidosapi.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
