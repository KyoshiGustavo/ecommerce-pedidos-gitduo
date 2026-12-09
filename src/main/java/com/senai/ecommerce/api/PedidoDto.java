package com.senai.ecommerce.api;

import com.senai.ecommerce.modelo.ItemPedido;
import com.senai.ecommerce.modelo.Pedido;
import com.senai.ecommerce.modelo.SituacaoPedido;
import com.senai.ecommerce.modelo.pagamento.TipoPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class PedidoDto {
    private PedidoDto() {}

    public record Entrada(@NotNull @Positive Integer numero, @NotNull @Positive Long clienteId,
                          @NotNull List<@NotNull @Valid ItemEntrada> itens) {}

    public record Atualizacao(@NotNull @Positive Long clienteId, @NotNull List<@NotNull @Valid ItemEntrada> itens) {}

    public record ItemEntrada(@NotNull @Positive Long produtoId, @NotNull @Positive Integer quantidade) {}

    public record Pagamento(@NotNull TipoPagamento tipo) {}

    public record ItemSaida(Long id, Long produtoId, String produto, int quantidade,
                            BigDecimal precoPraticado, BigDecimal subtotal) {
        private static ItemSaida de(ItemPedido item) {
            return new ItemSaida(item.getId(), item.getProduto().getId(), item.getProduto().getNome(),
                item.getQuantidade(), item.getPrecoPraticado(), item.getSubtotal());
        }
    }

    public record Saida(Long id, int numero, Long clienteId, LocalDate data, SituacaoPedido situacao,
                        String comprovante, BigDecimal total, List<ItemSaida> itens) {
        public static Saida de(Pedido pedido) {
            return new Saida(pedido.getId(), pedido.getNumero(), pedido.getCliente().getId(), pedido.getData(),
                pedido.getSituacao(), pedido.getComprovante(), pedido.getTotal(),
                pedido.getItens().stream().map(ItemSaida::de).toList());
        }
    }
}
