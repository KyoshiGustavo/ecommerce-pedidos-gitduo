package com.senai.ecommerce.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemPedidoTest {
    private Produto produto;
    private ItemPedido item;

    @BeforeEach
    void preparar() {
        produto = new Produto("Mouse", new BigDecimal("49.90"), 5);
        item = new ItemPedido(produto, 2);
    }

    @Test @DisplayName("Multiplica preço e quantidade com BigDecimal")
    void subtotal() {
        assertEquals(new BigDecimal("99.80"), item.getSubtotal());
    }

    @Test @DisplayName("Preserva preço praticado após a alteração do catálogo")
    void preservarPreco() {
        produto.atualizar("Mouse", null, BigDecimal.TEN, 5);
        assertEquals(new BigDecimal("49.90"), item.getPrecoPraticado());
    }

    @Test @DisplayName("Recalcula subtotal após mudar a quantidade")
    void recalcular() {
        item.setQuantidade(3);
        assertEquals(new BigDecimal("149.70"), item.getSubtotal());
    }

    @Test @DisplayName("Recusa item sem produto ou quantidade positiva")
    void recusar() {
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(null, 1));
        assertThrows(IllegalArgumentException.class, () -> item.setQuantidade(0));
    }
}
