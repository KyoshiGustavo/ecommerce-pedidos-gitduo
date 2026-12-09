package com.senai.ecommerce.modelo.pagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class Boleto extends FormaPagamento {
    private final String codigoDeBarras;
    private final LocalDate dataDeVencimento;

    public Boleto() {
        this("00000000000000000000000000000000000000000000", LocalDate.now().plusDays(3));
    }

    public Boleto(String codigoDeBarras, LocalDate dataDeVencimento) {
        super("Boleto bancário");
        if (codigoDeBarras == null || !codigoDeBarras.matches("[0-9]{44}")
                || dataDeVencimento == null || dataDeVencimento.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Informe um código de 44 dígitos e um vencimento válido.");
        }
        this.codigoDeBarras = codigoDeBarras;
        this.dataDeVencimento = dataDeVencimento;
    }

    @Override
    public boolean processar(BigDecimal valor) {
        if (dataDeVencimento.isBefore(LocalDate.now())) {
            return false;
        }
        return aprovar(valor, "BOL-" + UUID.randomUUID());
    }

    public String getCodigoDeBarras() { return codigoDeBarras; }
    public LocalDate getDataDeVencimento() { return dataDeVencimento; }
}
