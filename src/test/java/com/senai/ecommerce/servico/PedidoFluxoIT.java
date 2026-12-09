package com.senai.ecommerce.servico;

import com.senai.ecommerce.api.ClienteDto;
import com.senai.ecommerce.api.PedidoDto;
import com.senai.ecommerce.api.ProdutoDto;
import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import com.senai.ecommerce.excecao.PagamentoRecusadoException;
import com.senai.ecommerce.modelo.SituacaoPedido;
import com.senai.ecommerce.modelo.pagamento.ProcessadorPagamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class PedidoFluxoIT {
    @Autowired private CadastroClienteServico clientes;
    @Autowired private CatalogoServico catalogo;
    @Autowired private PedidoServico pedidos;
    @Mock private ProcessadorPagamento gateway;

    private ProdutoDto.Saida produto;
    private ProdutoDto.Saida segundoProduto;
    private ClienteDto.Saida cliente;

    @BeforeEach
    void preparar() {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        cliente = clientes.cadastrar(new ClienteDto.Entrada("Ana", sufixo, sufixo + "@example.com", null, null));
        produto = catalogo.cadastrar(new ProdutoDto.Entrada("Mouse " + sufixo, null, new BigDecimal("49.90"), 5));
        segundoProduto = catalogo.cadastrar(new ProdutoDto.Entrada("Teclado " + sufixo, null,
            new BigDecimal("100.00"), 8));
    }

    @Test
    @DisplayName("Paga um pedido com dois itens e baixa o estoque uma única vez")
    void fluxoCompleto() throws Exception {
        var pedido = criarPedido(101, 1);
        var total = new BigDecimal("149.90");
        when(gateway.processar(total)).thenReturn(true);
        when(gateway.getComprovante()).thenReturn("TESTE-101");

        pedidos.pagar(pedido.id(), gateway);
        var pago = pedidos.buscar(pedido.id());

        assertAll(
            () -> assertEquals(SituacaoPedido.PAGO, pago.situacao()),
            () -> assertEquals("TESTE-101", pago.comprovante()),
            () -> assertEquals(total, pago.total()),
            () -> assertEquals(4, catalogo.buscar(produto.id()).quantidadeEmEstoque()),
            () -> assertEquals(7, catalogo.buscar(segundoProduto.id()).quantidadeEmEstoque())
        );
        assertThrows(IllegalStateException.class, () -> pedidos.pagar(pedido.id(), gateway));
        verify(gateway).processar(total);
    }

    @Test
    @DisplayName("Reverte estoque, situação e comprovante se o pagamento for recusado")
    void pagamentoRecusado() {
        var pedido = criarPedido(102, 1);
        when(gateway.processar(pedido.total())).thenReturn(false);
        when(gateway.getDescricao()).thenReturn("Gateway de teste");

        assertThrows(PagamentoRecusadoException.class, () -> pedidos.pagar(pedido.id(), gateway));
        var relido = pedidos.buscar(pedido.id());
        assertAll(
            () -> assertEquals(SituacaoPedido.ABERTO, relido.situacao()),
            () -> assertNull(relido.comprovante()),
            () -> assertEquals(5, catalogo.buscar(produto.id()).quantidadeEmEstoque()),
            () -> assertEquals(8, catalogo.buscar(segundoProduto.id()).quantidadeEmEstoque())
        );
        verify(gateway, never()).getComprovante();
    }

    @Test
    @DisplayName("Reverte a primeira baixa e evita cobrança se faltar estoque no segundo item")
    void estoqueInsuficiente() {
        var pedido = criarPedido(103, 99);

        assertThrows(EstoqueInsuficienteException.class, () -> pedidos.pagar(pedido.id(), gateway));
        assertAll(
            () -> assertEquals(SituacaoPedido.ABERTO, pedidos.buscar(pedido.id()).situacao()),
            () -> assertEquals(5, catalogo.buscar(produto.id()).quantidadeEmEstoque()),
            () -> assertEquals(8, catalogo.buscar(segundoProduto.id()).quantidadeEmEstoque())
        );
        verify(gateway, never()).processar(any());
    }

    private PedidoDto.Saida criarPedido(int numero, int quantidadeSegundoProduto) {
        return pedidos.cadastrar(new PedidoDto.Entrada(numero, cliente.id(),
            List.of(new PedidoDto.ItemEntrada(produto.id(), 1),
                new PedidoDto.ItemEntrada(segundoProduto.id(), quantidadeSegundoProduto))));
    }

    @Test
    @DisplayName("Pedido sem itens permanece aberto e não aciona a cobrança")
    void pedidoSemItens() {
        int numero = Math.floorMod(UUID.randomUUID().hashCode(), 1_000_000_000) + 1;
        var pedido = pedidos.cadastrar(new PedidoDto.Entrada(numero, cliente.id(), List.of()));

        assertThrows(IllegalStateException.class, () -> pedidos.pagar(pedido.id(), gateway));
        var persistido = pedidos.buscar(pedido.id());
        assertAll(
            () -> assertEquals(SituacaoPedido.ABERTO, persistido.situacao()),
            () -> assertNull(persistido.comprovante()),
            () -> assertEquals(5, catalogo.buscar(produto.id()).quantidadeEmEstoque())
        );
        verifyNoInteractions(gateway);
    }
}
