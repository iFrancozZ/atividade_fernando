package com.example.pedidos.pedidosapi.service;

import com.example.pedidos.pedidosapi.exception.PedidoNaoEncontradoException;
import com.example.pedidos.pedidosapi.model.Pedido;
import com.example.pedidos.pedidosapi.model.StatusPedido;
import com.example.pedidos.pedidosapi.repository.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void deveCriarPedidoComStatusPendenteQuandoStatusNaoInformado() {
        // Arrange (preparação)
        Pedido pedido = new Pedido();
        pedido.setCliente("Maria Silva");
        pedido.setDescricao("Notebook Gamer");
        pedido.setValorTotal(new BigDecimal("4500.00"));

        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido salvo = invocation.getArgument(0);
            salvo.setId(1L);
            return salvo;
        });

        // Act (ação)
        Pedido resultado = pedidoService.criar(pedido);

        // Assert (verificação)
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals(StatusPedido.PENDENTE, resultado.getStatus());
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoComValorInvalido() {
        // Arrange
        Pedido pedido = new Pedido();
        pedido.setCliente("Carlos Souza");
        pedido.setDescricao("Mouse");
        pedido.setValorTotal(BigDecimal.ZERO);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> pedidoService.criar(pedido));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void deveBuscarPedidoPorIdComSucesso() {
        // Arrange
        Pedido pedido = new Pedido();
        pedido.setId(10L);
        pedido.setCliente("Ana Lima");
        pedido.setDescricao("Teclado Mecânico");
        pedido.setValorTotal(new BigDecimal("350.00"));
        pedido.setStatus(StatusPedido.PENDENTE);

        when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedido));

        // Act
        Pedido resultado = pedidoService.buscarPorId(10L);

        // Assert
        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Ana Lima", resultado.getCliente());
        verify(pedidoRepository).findById(10L);
    }

    @Test
    void deveLancarExcecaoAoBuscarPedidoInexistente() {
        // Arrange
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(PedidoNaoEncontradoException.class, () -> pedidoService.buscarPorId(99L));
        verify(pedidoRepository).findById(99L);
    }

    @Test
    void deveListarTodosOsPedidos() {
        // Arrange
        Pedido p1 = new Pedido();
        p1.setId(1L);
        p1.setCliente("João");

        Pedido p2 = new Pedido();
        p2.setId(2L);
        p2.setCliente("Fernanda");

        when(pedidoRepository.findAll()).thenReturn(List.of(p1, p2));

        // Act
        var lista = pedidoService.listarTodos();

        // Assert
        assertEquals(2, lista.size());
        verify(pedidoRepository).findAll();
    }
}