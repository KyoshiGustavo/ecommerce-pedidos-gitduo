package com.senai.ecommerce.modelo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SituacaoPedidoConverter implements AttributeConverter<SituacaoPedido, String> {
    @Override
    public String convertToDatabaseColumn(SituacaoPedido situacao) {
        return situacao == null ? null : situacao.name();
    }

    @Override
    public SituacaoPedido convertToEntityAttribute(String situacao) {
        return situacao == null ? null : SituacaoPedido.valueOf(situacao);
    }
}
