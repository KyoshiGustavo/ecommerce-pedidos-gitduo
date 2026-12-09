package com.senai.ecommerce.modelo.pagamento;

import java.math.BigDecimal;
import java.util.UUID;

public class Pix extends FormaPagamento {
    public enum TipoChave { EMAIL, CPF, TELEFONE, ALEATORIA }

    private final String chave;
    private final TipoChave tipoDaChave;

    public Pix() {
        this("simulacao@example.com", TipoChave.EMAIL);
    }

    public Pix(String chave, TipoChave tipoDaChave) {
        super("PIX");
        if (chave == null || tipoDaChave == null || !validar(chave, tipoDaChave)) {
            throw new IllegalArgumentException("Informe uma chave Pix compatível com o tipo selecionado.");
        }
        this.chave = chave;
        this.tipoDaChave = tipoDaChave;
    }

    private static boolean validar(String chave, TipoChave tipo) {
        return switch (tipo) {
            case EMAIL -> chave.matches("[^@\\s]+@[^@\\s]+");
            case CPF -> chave.matches("[0-9]{11}");
            case TELEFONE -> chave.matches("\\+[1-9][0-9]{7,14}");
            case ALEATORIA -> chave.matches("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");
        };
    }

    @Override
    public boolean processar(BigDecimal valor) {
        return aprovar(valor, "PIX-" + UUID.randomUUID());
    }

    public String getChave() { return chave; }
    public TipoChave getTipoDaChave() { return tipoDaChave; }
}
