package com.senai.ecommerce.modelo.pagamento;

import java.util.function.Supplier;

public enum TipoPagamento {
    PIX(Pix::new),
    BOLETO(Boleto::new),
    CARTAO_CREDITO(CartaoCredito::new),
    DINHEIRO(Dinheiro::new);

    private final Supplier<ProcessadorPagamento> fabrica;

    TipoPagamento(Supplier<ProcessadorPagamento> fabrica) {
        this.fabrica = fabrica;
    }

    public ProcessadorPagamento criarProcessador() {
        return fabrica.get();
    }
}
