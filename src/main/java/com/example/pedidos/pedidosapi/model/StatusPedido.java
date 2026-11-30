package com.example.pedidos.pedidosapi.model;

/**
 * Representa os estados possíveis de um pedido no ciclo de vida do sistema.
 * Usa enum em vez de String para restringir os valores válidos a um conjunto
 *finito e previsível, garantindo segurança de tipo e evitando estados inválidos.
 */

public enum StatusPedido {
    PENDENTE,
    PAGO,
    CANCELADO
}
