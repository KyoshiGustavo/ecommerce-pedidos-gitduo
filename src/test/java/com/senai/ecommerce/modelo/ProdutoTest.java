package com.senai.ecommerce.modelo;

import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProdutoTest {
    private Produto produto;

    @BeforeEach
    void preparar() {
        produto = new Produto("Mouse", new BigDecimal("49.90"), 5);
    }

    @Test @DisplayName("Consulta estoque sem consumir unidades")
    void consultar() {
        assertTrue(produto.temEstoqueDisponivel(5));
        assertEquals(5, produto.getQuantidadeEmEstoque());
    }

    @Test @DisplayName("Baixa unidades quando existe saldo")
    void baixar() throws EstoqueInsuficienteException {
        produto.baixarEstoque(2);
        assertEquals(3, produto.getQuantidadeEmEstoque());
    }

    @Test @DisplayName("Repõe estoque e preserva o código quando o nome muda")
    void atualizar() {
        String codigo = produto.getCodigo();
        produto.atualizar("Mouse sem fio", null, BigDecimal.TEN, 4);
        produto.reporEstoque(2);
        assertEquals(6, produto.getQuantidadeEmEstoque());
        assertEquals(codigo, produto.getCodigo());
    }

    @Test @DisplayName("Recusa preço inválido e baixa maior que o estoque")
    void recusar() {
        assertThrows(IllegalArgumentException.class, () -> new Produto("Mouse", BigDecimal.ZERO, 1));
        assertThrows(IllegalArgumentException.class, () -> new Produto("Mouse", BigDecimal.ONE, -1));
        assertThrows(EstoqueInsuficienteException.class, () -> produto.baixarEstoque(6));
        assertEquals(5, produto.getQuantidadeEmEstoque());
    }

    @Test @DisplayName("Permite consumir exatamente o estoque disponível")
    void deveBaixarEstoqueAteZero() throws EstoqueInsuficienteException {
        produto.baixarEstoque(5);
        assertEquals(0, produto.getQuantidadeEmEstoque());
        assertFalse(produto.temEstoqueDisponivel(1));
    }

    @Test @DisplayName("Recusa nome vazio, preço negativo e quantidade zero")
    void deveRecusarDadosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new Produto(" ", BigDecimal.ONE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Produto("Mouse", BigDecimal.ONE.negate(), 1));
        assertThrows(IllegalArgumentException.class, () -> produto.baixarEstoque(0));
        assertEquals(5, produto.getQuantidadeEmEstoque());
    }
}
