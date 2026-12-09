package com.senai.ecommerce.modelo.pagamento;

import java.math.BigDecimal;
import java.util.UUID;

public class Dinheiro extends FormaPagamento {
    private final BigDecimal recebido;

    public Dinheiro() {
        this(null);
    }

    public Dinheiro(BigDecimal recebido) {
        super("Dinheiro");
        if (recebido != null && recebido.signum() <= 0) {
            throw new IllegalArgumentException("Valor recebido deve ser positivo.");
        }
        this.recebido = recebido;
    }

    @Override
    public boolean processar(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser positivo.");
        }
        if (recebido != null && recebido.compareTo(valor) < 0) {
            return false;
        }
        return aprovar(valor, "CASH-" + UUID.randomUUID());
    }
}
