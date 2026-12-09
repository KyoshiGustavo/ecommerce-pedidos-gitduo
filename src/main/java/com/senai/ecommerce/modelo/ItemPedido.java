package com.senai.ecommerce.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "item_pedido")
public class ItemPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "preco_praticado", nullable = false, precision = 15, scale = 2, updatable = false)
    private BigDecimal precoPraticado;

    protected ItemPedido() {}

    public ItemPedido(Produto produto, int quantidade) {
        this(null, produto, quantidade, produto == null ? null : produto.getPreco());
    }

    public ItemPedido(Long id, Produto produto, int quantidade, BigDecimal precoPraticado) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id do item deve ser positivo.");
        }
        if (produto == null) {
            throw new IllegalArgumentException("Produto é obrigatório.");
        }
        if (precoPraticado == null || precoPraticado.signum() <= 0) {
            throw new IllegalArgumentException("Preço praticado deve ser maior que zero.");
        }
        this.id = id;
        this.produto = produto;
        setQuantidade(quantidade);
        this.precoPraticado = precoPraticado;
    }

    void vincular(Pedido pedido) { this.pedido = pedido; }

    public Long getId() { return id; }
    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getPrecoPraticado() { return precoPraticado; }

    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade do item deve ser maior que zero.");
        }
        if (pedido != null) {
            pedido.exigirAberto();
        }
        this.quantidade = quantidade;
    }

    public BigDecimal getSubtotal() {
        return precoPraticado.multiply(BigDecimal.valueOf(quantidade));
    }

    @Override
    public String toString() {
        return produto.getNome() + " x " + quantidade + " = R$ " + getSubtotal();
    }
}
