package com.senai.ecommerce.modelo.pagamento;

import java.math.BigDecimal;
import java.util.UUID;

public class CartaoCredito extends FormaPagamento {
    private final String numeroMascarado;
    private final String bandeira;
    private final int quantidadeDeParcelas;

    public CartaoCredito() {
        this("**** 0000", "Simulação", 1);
    }

    public CartaoCredito(String numeroMascarado, String bandeira, int quantidadeDeParcelas) {
        super("Cartão de crédito");
        if (numeroMascarado == null || !numeroMascarado.matches("\\*{4} [0-9]{4}")
                || bandeira == null || bandeira.isBlank() || quantidadeDeParcelas < 1 || quantidadeDeParcelas > 12) {
            throw new IllegalArgumentException("Informe o cartão mascarado, a bandeira e de 1 a 12 parcelas.");
        }
        this.numeroMascarado = numeroMascarado;
        this.bandeira = bandeira;
        this.quantidadeDeParcelas = quantidadeDeParcelas;
    }

    @Override
    public boolean processar(BigDecimal valor) {
        return aprovar(valor, "CARD-" + UUID.randomUUID());
    }

    @Override
    public String getResumo() {
        return super.getResumo() + " | " + bandeira + " " + numeroMascarado + " | " + quantidadeDeParcelas + "x";
    }
}
