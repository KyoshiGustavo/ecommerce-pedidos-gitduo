package com.senai.ecommerce.modelo;

import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import com.senai.ecommerce.excecao.PagamentoRecusadoException;
import com.senai.ecommerce.modelo.pagamento.Pix;
import com.senai.ecommerce.modelo.pagamento.ProcessadorPagamento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PedidoTest {

    private Cliente cliente;
    private Produto notebook;
    private Produto mouse;

    @BeforeEach
    void prepararCenario() {
        // Ordem dos parâmetros: nome, documento, email
        cliente = new Cliente("Ana Silva", "12345678900", "ana.silva@email.com");
        notebook = new Produto("Notebook", new BigDecimal("3000.00"), 10);
        mouse = new Produto("Mouse", new BigDecimal("100.00"), 20);
    }

    private Pedido criarPedidoComDoisItens() throws Exception {
        Pedido p = new Pedido(1, cliente);
        p.adicionarItem(notebook, 1);
        p.adicionarItem(mouse, 2);
        return p;
    }

    @Test
    @DisplayName("Finaliza pedido com itens e protege a lista de alterações")
    void finalizarPedido() throws Exception {
        Pedido pedido = criarPedidoComDoisItens();
        pedido.finalizar();
        assertEquals("FINALIZADO", pedido.getStatus());
        assertThrows(UnsupportedOperationException.class, () -> pedido.getItens().clear());
        assertThrows(IllegalStateException.class, () -> pedido.adicionarItem(mouse));
    }


    @Test
    @DisplayName("Consolida produtos repetidos e preserva o preço original do item")
    void consolidarProdutoRepetido() throws Exception {
        Pedido pedido = new Pedido(3, cliente);
        pedido.adicionarItem(mouse, 2);
        mouse.atualizar("Mouse", null, new BigDecimal("125.00"), 18);
        pedido.adicionarItem(mouse, 1);

        assertAll(
            () -> assertEquals(1, pedido.getItens().size()),
            () -> assertEquals(3, pedido.getItens().get(0).getQuantidade()),
            () -> assertEquals(new BigDecimal("300.00"), pedido.getTotal()),
            () -> assertEquals(17, mouse.getQuantidadeEmEstoque())
        );
    }


    @Nested
    @DisplayName("Contexto: Pedido em Aberto")
    class PedidoEmAberto {

        @Test
        @DisplayName("Deve calcular o valor total corretamente ao adicionar itens")
        void deveSomarTotalComDoisItens() throws Exception {
            Pedido pedido = criarPedidoComDoisItens();
            assertEquals(0, new BigDecimal("3200.00").compareTo(pedido.getTotal()));
        }

        @Test
        @DisplayName("Deve recusar pagamento se o pedido estiver sem itens")
        void deveRecusarPagamentoDePedidoSemItens() {
            Pedido pedidoVazio = new Pedido(2, cliente);
            assertThrows(
                IllegalStateException.class,
                () -> pedidoVazio.pagar(new Pix())
            );
        }
    }

    @Nested
    @DisplayName("Contexto: Processamento de Pagamento")
    class ProcessamentoPagamento {

        @Test
        @DisplayName("Deve alterar status para PAGO quando o pagamento for aprovado")
        void devePassarParaPagoQuandoAprovado() throws Exception {
            Pedido pedido = criarPedidoComDoisItens();
            pedido.pagar(new Pix());

            assertEquals("PAGO", pedido.getStatus());
        }
    }

    @Test
    @DisplayName("Ao recusar o pagamento, preserva o pedido aberto e sem comprovante")
    void deveManterPedidoAbertoQuandoPagamentoRecusado() throws Exception {
        Pedido pedido = criarPedidoComDoisItens();
        ProcessadorPagamento gateway = mock(ProcessadorPagamento.class);
        when(gateway.processar(pedido.getTotal())).thenReturn(false);
        when(gateway.getDescricao()).thenReturn("Cartão de teste");

        assertThrows(PagamentoRecusadoException.class, () -> pedido.pagar(gateway));
        assertAll(
            () -> assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao()),
            () -> assertNull(pedido.getComprovante())
        );
        verify(gateway, never()).getComprovante();
    }

    @Test
    @DisplayName("Bloqueia cobrança repetida e preserva o comprovante original")
    void deveRecusarPagamentoDePedidoPago() throws Exception {
        Pedido pedido = criarPedidoComDoisItens();
        pedido.pagar(new Pix());
        String comprovante = pedido.getComprovante();
        ProcessadorPagamento gateway = mock(ProcessadorPagamento.class);

        assertThrows(IllegalStateException.class, () -> pedido.pagar(gateway));
        assertEquals(comprovante, pedido.getComprovante());
        verifyNoInteractions(gateway);
    }

    @Test
    @DisplayName("Estoque insuficiente impede a inclusão do item")
    void deveRecusarItemSemEstoque() {
        Pedido pedido = new Pedido(1, cliente);

        assertThrows(EstoqueInsuficienteException.class, () -> pedido.adicionarItem(mouse, 21));
        assertAll(
            () -> assertTrue(pedido.getItens().isEmpty()),
            () -> assertEquals(0, BigDecimal.ZERO.compareTo(pedido.getTotal())),
            () -> assertEquals(20, mouse.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("Impede finalizar pedido vazio e preserva a situação")
    void deveRecusarFinalizacaoSemItens() {
        Pedido pedido = new Pedido(1, cliente);
        assertThrows(IllegalStateException.class, pedido::finalizar);
        assertEquals(SituacaoPedido.ABERTO, pedido.getSituacao());
    }
}
