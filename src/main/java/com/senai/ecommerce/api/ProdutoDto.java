package com.senai.ecommerce.api;

import com.senai.ecommerce.modelo.Produto;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class ProdutoDto {
    private ProdutoDto() {}

    public record Entrada(
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 255) String descricao,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal preco,
        @NotNull @PositiveOrZero Integer quantidadeEmEstoque
    ) {}

    public record Saida(Long id, String codigo, String nome, String descricao, BigDecimal preco,
                        int quantidadeEmEstoque, boolean ativo) {
        public static Saida de(Produto produto) {
            return new Saida(produto.getId(), produto.getCodigo(), produto.getNome(), produto.getDescricao(),
                produto.getPreco(), produto.getQuantidadeEmEstoque(), produto.isAtivo());
        }
    }
}
