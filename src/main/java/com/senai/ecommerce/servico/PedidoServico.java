package com.senai.ecommerce.servico;

import com.senai.ecommerce.api.PedidoDto;
import com.senai.ecommerce.excecao.ECommerceException;
import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import com.senai.ecommerce.excecao.RecursoNaoEncontradoException;
import com.senai.ecommerce.modelo.Cliente;
import com.senai.ecommerce.modelo.ItemPedido;
import com.senai.ecommerce.modelo.Pedido;
import com.senai.ecommerce.modelo.Produto;
import com.senai.ecommerce.modelo.SituacaoPedido;
import com.senai.ecommerce.modelo.pagamento.ProcessadorPagamento;
import com.senai.ecommerce.repositorio.jpa.ClienteJpa;
import com.senai.ecommerce.repositorio.jpa.PedidoJpa;
import com.senai.ecommerce.repositorio.jpa.ProdutoJpa;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PedidoServico {
    private final PedidoJpa pedidos;
    private final ClienteJpa clientes;
    private final ProdutoJpa produtos;

    public PedidoServico(PedidoJpa pedidos, ClienteJpa clientes, ProdutoJpa produtos) {
        this.pedidos = pedidos;
        this.clientes = clientes;
        this.produtos = produtos;
    }

    public List<PedidoDto.Saida> listar() {
        return pedidos.findAllByOrderById().stream().map(PedidoDto.Saida::de).toList();
    }

    public PedidoDto.Saida buscar(long id) {
        return PedidoDto.Saida.de(pedidos.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id)));
    }

    @Transactional
    public PedidoDto.Saida cadastrar(PedidoDto.Entrada entrada) {
        Pedido pedido = new Pedido(entrada.numero(), cliente(entrada.clienteId()));
        atualizarItens(pedido, entrada.itens());
        return PedidoDto.Saida.de(pedidos.saveAndFlush(pedido));
    }

    @Transactional
    public PedidoDto.Saida atualizar(long id, PedidoDto.Atualizacao entrada) {
        Pedido pedido = bloquear(id);
        pedido.alterarCliente(cliente(entrada.clienteId()));
        atualizarItens(pedido, entrada.itens());
        pedidos.flush();
        return PedidoDto.Saida.de(pedido);
    }

    @Transactional
    public void excluir(long id) {
        Pedido pedido = bloquear(id);
        pedido.exigirAberto();
        pedidos.delete(pedido);
    }

    @Transactional(rollbackFor = ECommerceException.class)
    public PedidoDto.Saida finalizar(long id) throws EstoqueInsuficienteException {
        Pedido pedido = bloquear(id);
        pedido.finalizar();
        baixarEstoque(pedido);
        return PedidoDto.Saida.de(pedido);
    }

    @Transactional(rollbackFor = ECommerceException.class)
    public PedidoDto.Saida pagar(long id, ProcessadorPagamento processador) throws ECommerceException {
        Pedido pedido = bloquear(id);
        if (pedido.getSituacao() == SituacaoPedido.ABERTO) {
            pedido.finalizar();
            baixarEstoque(pedido);
        }
        pedido.pagar(processador);
        return PedidoDto.Saida.de(pedido);
    }

    private Cliente cliente(long id) {
        return clientes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private Pedido bloquear(long id) {
        return pedidos.bloquear(id).orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }

    private void atualizarItens(Pedido pedido, List<PedidoDto.ItemEntrada> entradas) {
        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        for (PedidoDto.ItemEntrada item : entradas) {
            if (quantidades.putIfAbsent(item.produtoId(), item.quantidade()) != null) {
                throw new IllegalArgumentException("Informe cada produto uma vez, com sua quantidade total.");
            }
        }

        for (ItemPedido existente : List.copyOf(pedido.getItens())) {
            Integer quantidade = quantidades.remove(existente.getProduto().getId());
            if (quantidade == null) {
                pedido.removerItem(existente);
            } else {
                existente.setQuantidade(quantidade);
            }
        }

        for (var entrada : quantidades.entrySet()) {
            Produto produto = produtos.findByIdAndAtivoTrue(entrada.getKey())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", entrada.getKey()));
            pedido.adicionarItemRascunho(produto, entrada.getValue());
        }
    }

    private void baixarEstoque(Pedido pedido) throws EstoqueInsuficienteException {
        List<ItemPedido> ordenados = pedido.getItens().stream()
            .sorted(Comparator.comparing(item -> item.getProduto().getId())).toList();
        for (ItemPedido item : ordenados) {
            long id = item.getProduto().getId();
            Produto produto = produtos.bloquear(id).filter(Produto::isAtivo)
                .orElseThrow(() -> new IllegalStateException("O produto " + id + " está indisponível."));
            produto.baixarEstoque(item.getQuantidade());
        }
    }
}
