package com.senai.ecommerce.modelo;

import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import com.senai.ecommerce.excecao.PagamentoRecusadoException;
import com.senai.ecommerce.modelo.pagamento.ProcessadorPagamento;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Integer numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ItemPedido> itens = new ArrayList<>();

    // O banco da aula 13 já usa VARCHAR para a situação.
    @Convert(converter = SituacaoPedidoConverter.class)
    @Column(name = "situacao", nullable = false, length = 12)
    private SituacaoPedido situacao = SituacaoPedido.ABERTO;

    private String comprovante;

    @Column(updatable = false)
    private LocalDate data;

    protected Pedido() {}

    public Pedido(Integer numero, Cliente cliente) {
        this(null, numero, cliente);
    }

    public Pedido(Long id, Integer numero, Cliente cliente) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id do pedido deve ser positivo.");
        }
        if (numero == null || numero <= 0) {
            throw new IllegalArgumentException("Número do pedido inválido.");
        }
        this.id = id;
        this.numero = numero;
        this.data = LocalDate.now();
        alterarCliente(cliente);
    }

    /** Reconstitui dados do JDBC sem baixar o estoque novamente. */
    public static Pedido reconstituir(Long id, Integer numero, Cliente cliente,
                                      String status, String comprovante, List<ItemPedido> itens) {
        Pedido pedido = new Pedido(id, numero, cliente);
        itens.forEach(pedido::vincularItem);
        pedido.situacao = SituacaoPedido.valueOf(status);
        pedido.comprovante = comprovante;
        return pedido;
    }

    public Long getId() { return id; }
    public Integer getNumero() { return numero; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getData() { return data; }
    public String getStatus() { return situacao.name(); }
    public SituacaoPedido getSituacao() { return situacao; }
    public String getComprovante() { return comprovante; }
    public List<ItemPedido> getItens() { return Collections.unmodifiableList(itens); }

    public void alterarCliente(Cliente cliente) {
        exigirAberto();
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente é obrigatório.");
        }
        this.cliente = cliente;
    }

    public void adicionarItem(Produto produto) throws EstoqueInsuficienteException {
        adicionarItem(produto, 1);
    }

    public void adicionarItem(Produto produto, int quantidade) throws EstoqueInsuficienteException {
        exigirAberto();
        ItemPedido candidato = new ItemPedido(produto, quantidade);
        ItemPedido existente = buscarItem(produto);
        int total = quantidadeTotal(existente, quantidade);
        produto.baixarEstoque(quantidade);
        incluirOuAtualizar(candidato, existente, total);
    }

    /** No rascunho persistido, o estoque só é baixado na transação de finalização ou pagamento. */
    public void adicionarItemRascunho(Produto produto, int quantidade) {
        exigirAberto();
        ItemPedido candidato = new ItemPedido(produto, quantidade);
        ItemPedido existente = buscarItem(produto);
        incluirOuAtualizar(candidato, existente, quantidadeTotal(existente, quantidade));
    }

    private ItemPedido buscarItem(Produto produto) {
        return itens.stream().filter(item -> mesmoProduto(item.getProduto(), produto))
            .findFirst().orElse(null);
    }

    private static boolean mesmoProduto(Produto atual, Produto novo) {
        return atual == novo || (atual.getId() != null && atual.getId().equals(novo.getId()));
    }

    private static int quantidadeTotal(ItemPedido existente, int quantidade) {
        if (existente == null) {
            return quantidade;
        }
        if (quantidade > Integer.MAX_VALUE - existente.getQuantidade()) {
            throw new IllegalArgumentException("A quantidade total do item excede o limite.");
        }
        return existente.getQuantidade() + quantidade;
    }

    private void incluirOuAtualizar(ItemPedido candidato, ItemPedido existente, int quantidadeTotal) {
        if (existente == null) {
            vincularItem(candidato);
        } else {
            existente.setQuantidade(quantidadeTotal);
        }
    }


    public void removerItem(ItemPedido item) {
        exigirAberto();
        itens.remove(item);
    }

    private void vincularItem(ItemPedido item) {
        item.vincular(this);
        itens.add(item);
    }

    public void exigirAberto() {
        if (situacao != SituacaoPedido.ABERTO) {
            throw new IllegalStateException("Somente pedidos abertos podem ser alterados ou excluídos.");
        }
    }

    public void finalizar() {
        exigirAberto();
        if (itens.isEmpty()) {
            throw new IllegalStateException("Adicione pelo menos um item antes de finalizar o pedido.");
        }
        situacao = SituacaoPedido.FINALIZADO;
    }

    public BigDecimal getTotal() {
        return itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean pagar(ProcessadorPagamento processador) throws PagamentoRecusadoException {
        if (processador == null) {
            throw new IllegalArgumentException("Forma de pagamento é obrigatória.");
        }
        if (itens.isEmpty()) {
            throw new IllegalStateException("Pedido sem itens não pode ser pago.");
        }
        if (situacao == SituacaoPedido.PAGO) {
            throw new IllegalStateException("Pedido já se encontra pago.");
        }
        if (!processador.processar(getTotal())) {
            throw new PagamentoRecusadoException(processador.getDescricao(), "Transação não autorizada");
        }
        String recibo = processador.getComprovante();
        if (recibo == null || recibo.isBlank() || recibo.length() > 255) {
            throw new PagamentoRecusadoException(processador.getDescricao(), "Comprovante inválido");
        }
        comprovante = recibo;
        situacao = SituacaoPedido.PAGO;
        return true;
    }

    @Override
    public String toString() {
        return "Pedido #" + numero + " - Cliente: " + cliente.getNome()
            + " - Total: R$ " + getTotal() + " - Status: " + situacao;
    }
}
