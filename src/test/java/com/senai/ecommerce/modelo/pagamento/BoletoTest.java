package com.senai.ecommerce.modelo.pagamento;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BoletoTest {
    private Boleto forma;

    @BeforeEach
    void preparar() {
        forma = new Boleto("0".repeat(44), LocalDate.now().plusDays(1));
    }

    @Test @DisplayName("Aprova uma cobrança válida")
    void aprovar() {
        assertTrue(forma.processar(BigDecimal.TEN));
        assertEquals(BigDecimal.TEN, forma.getValor());
    }

    @Test @DisplayName("Gera o comprovante da forma de pagamento")
    void comprovante() {
        forma.processar(BigDecimal.TEN);
        assertTrue(forma.getComprovante().startsWith("BOL-"));
    }

    @Test @DisplayName("Registra a data e descreve o pagamento")
    void resumo() {
        LocalDate inicio = LocalDate.now();
        forma.processar(BigDecimal.TEN);
        assertFalse(forma.getDataDoPagamento().isBefore(inicio));
        assertTrue(forma.getResumo().contains(forma.getDescricao()));
    }

    @Test @DisplayName("Recusa uma configuração inválida ou valor não positivo")
    void recusar() {
        assertThrows(IllegalArgumentException.class, () -> new Boleto("0".repeat(44), LocalDate.now().minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> forma.processar(BigDecimal.ZERO));
    }
}
