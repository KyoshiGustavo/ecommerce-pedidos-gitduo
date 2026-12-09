package com.senai.ecommerce.modelo.pagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class FormaPagamento implements ProcessadorPagamento {
    private final String descricao;
    private String comprovante;
    private BigDecimal valor;
    private LocalDate dataDoPagamento;

    protected FormaPagamento(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String getDescricao() { return descricao; }

    @Override
    public String getComprovante() { return comprovante; }

    public BigDecimal getValor() { return valor; }
    public LocalDate getDataDoPagamento() { return dataDoPagamento; }

    public String getResumo() {
        return descricao + " | R$ " + valor + " | " + dataDoPagamento;
    }

    protected boolean aprovar(BigDecimal valor, String comprovante) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser positivo.");
        }
        this.valor = valor;
        this.comprovante = comprovante;
        this.dataDoPagamento = LocalDate.now();
        return true;
    }

    @Override
    public abstract boolean processar(BigDecimal valor);
}
