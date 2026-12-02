package com.example.pedidos.pedidosapi.service;

import com.example.pedidos.pedidosapi.exception.PedidoNaoEncontradoException;
import com.example.pedidos.pedidosapi.model.Pedido;
import com.example.pedidos.pedidosapi.model.StatusPedido;
import com.example.pedidos.pedidosapi.repository.PedidoRepository;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.file.ProviderNotFoundException;
import java.util.List;
import org.slf4j.Logger;

@Service
public class PedidoService {
    private static final Logger log = LoggerFactory.getLogger(PedidoService.class);

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository){
        this.pedidoRepository = pedidoRepository;
    }

    public Pedido criar(Pedido pedido) {
        validarValorTotal(pedido.getValorTotal());

        if (pedido.getStatus() == null) {
            pedido.setStatus(StatusPedido.PENDENTE);
        }

        Pedido salvo = pedidoRepository.save(pedido);
        log.info("Pedido criado com sucesso. ID{}", salvo.getId());
        return salvo;

    }

    public List<Pedido> listarTodos(){
        log.info("Listando Todos os Pedidos");
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Tentativa de busca por pedido inexistente. ID={}", id);
                    PedidoNaoEncontradoException pedidoNaoEncontradoException = new PedidoNaoEncontradoException(id);
                    return pedidoNaoEncontradoException;
                });
    }

    public Pedido atualizar(Long id, Pedido dadosAtualizados) {
        validarValorTotal(dadosAtualizados.getValorTotal());

        Pedido pedidoExistente = buscarPorId(id);
        pedidoExistente.setCliente(dadosAtualizados.getCliente());
        pedidoExistente.setDescricao(dadosAtualizados.getDescricao());
        pedidoExistente.setValorTotal(dadosAtualizados.getValorTotal());

        if (dadosAtualizados.getStatus() != null) {
            pedidoExistente.setStatus(dadosAtualizados.getStatus());
        }

        Pedido atualzado = pedidoRepository.save(pedidoExistente);
        log.info("Pedido atualizado com sucesso. ID={}", atualzado.getId());
        return atualzado;

    }

    public void deletar(Long id) {
        Pedido pedidoExistente = buscarPorId(id);
        pedidoRepository.delete(pedidoExistente);
        log.info("Pedido excluído com sucesso. ID={}", id);
    }

    private void validarValorTotal(BigDecimal valorTotal) {
        if (valorTotal == null || valorTotal.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Tentativa de salvar pedido com valor inválido: {}", valorTotal);
            throw new IllegalArgumentException("O valor total do pedido deve ser maior que zero.");
        }
    }
}
