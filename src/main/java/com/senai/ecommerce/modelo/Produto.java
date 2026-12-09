package com.senai.ecommerce.modelo;

import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
public class Produto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 36, updatable = false)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 255)
    private String descricao;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal preco;

    @Column(name = "quantidade", nullable = false)
    private int quantidadeEmEstoque;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Produto() {}

    public Produto(String nome, BigDecimal preco, int quantidadeEmEstoque) {
        this(null, nome, preco, quantidadeEmEstoque);
    }

    public Produto(Long id, String nome, BigDecimal preco, int quantidadeEmEstoque) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id do produto deve ser positivo.");
        }
        this.id = id;
        this.codigo = id == null ? UUID.randomUUID().toString() : null;
        atribuirDados(nome, null, preco, quantidadeEmEstoque);
    }

    public void atualizar(String nome, String descricao, BigDecimal preco, int quantidade) {
        if (preco != null && (preco.stripTrailingZeros().scale() > 2
                || preco.compareTo(new BigDecimal("9999999999999.99")) > 0)) {
            throw new IllegalArgumentException("Informe um preço com até 13 dígitos inteiros e duas casas decimais.");
        }
        atribuirDados(nome, descricao, preco, quantidade);
    }

    private void atribuirDados(String nome, String descricao, BigDecimal preco, int quantidade) {
        if (nome == null || nome.isBlank() || nome.trim().length() > 150) {
            throw new IllegalArgumentException("Informe um nome de produto com até 150 caracteres.");
        }
        if (descricao != null && descricao.length() > 255) {
            throw new IllegalArgumentException("A descrição deve ter até 255 caracteres.");
        }
        if (preco == null || preco.signum() <= 0) {
            throw new IllegalArgumentException("Informe um preço positivo com até duas casas decimais.");
        }
        if (quantidade < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo.");
        }
        this.nome = nome.trim();
        this.descricao = descricao;
        this.preco = preco;
        this.quantidadeEmEstoque = quantidade;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo != null ? codigo : "PROD-" + id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public BigDecimal getPreco() { return preco; }
    public int getQuantidadeEmEstoque() { return quantidadeEmEstoque; }
    public boolean isAtivo() { return ativo; }

    public void inativar() { ativo = false; }
    public void reativar() { ativo = true; }

    public boolean temEstoqueDisponivel(int quantidade) {
        return ativo && quantidade > 0 && quantidade <= quantidadeEmEstoque;
    }

    public void baixarEstoque(int quantidade) throws EstoqueInsuficienteException {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        }
        if (!temEstoqueDisponivel(quantidade)) {
            throw new EstoqueInsuficienteException(this, quantidade);
        }
        quantidadeEmEstoque -= quantidade;
    }

    public void reporEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > Integer.MAX_VALUE - quantidadeEmEstoque) {
            throw new IllegalArgumentException("Quantidade inválida para reposição.");
        }
        quantidadeEmEstoque += quantidade;
    }

    @Override
    public String toString() {
        return nome + " | R$ " + preco + " | Estoque: " + quantidadeEmEstoque;
    }
}
