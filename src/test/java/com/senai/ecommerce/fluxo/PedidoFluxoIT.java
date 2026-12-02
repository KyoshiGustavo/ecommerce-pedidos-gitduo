package com.senai.ecommerce.fluxo;

import com.senai.ecommerce.apresentacao.ConsoleCrud;
import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import com.senai.ecommerce.excecao.PagamentoRecusadoException;
import com.senai.ecommerce.modelo.Cliente;
import com.senai.ecommerce.modelo.ItemPedido;
import com.senai.ecommerce.modelo.Pedido;
import com.senai.ecommerce.modelo.Produto;
import com.senai.ecommerce.modelo.pagamento.ProcessadorPagamento;
import com.senai.ecommerce.persistencia.ClienteDAO;
import com.senai.ecommerce.persistencia.ConexaoFactory;
import com.senai.ecommerce.persistencia.EsquemaBanco;
import com.senai.ecommerce.persistencia.FinalizadorPedidoJdbc;
import com.senai.ecommerce.persistencia.ItemPedidoDAO;
import com.senai.ecommerce.persistencia.PedidoDAO;
import com.senai.ecommerce.persistencia.ProdutoDAO;
import com.senai.ecommerce.servico.ClienteServico;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoFluxoIT {
    private static final BigDecimal TOTAL = new BigDecimal("6100.00");

    @Mock
    private ProcessadorPagamento gateway;

    private Connection bancoAberto;
    private ClienteDAO clientes;
    private ProdutoDAO produtos;
    private PedidoDAO pedidos;
    private ItemPedidoDAO itens;
    private FinalizadorPedidoJdbc finalizador;
    private Cliente cliente;
    private Produto notebook;
    private Produto mouse;

    @BeforeEach
    void prepararCadastros() throws SQLException {
        String banco = UUID.randomUUID().toString().replace("-", "");
        String url = "jdbc:h2:mem:aula11_" + banco + ";MODE=MySQL";
        ConexaoFactory conexoes = new ConexaoFactory(url, "sa", "");
        bancoAberto = DriverManager.getConnection(url, "sa", "");
        EsquemaBanco.preparar(conexoes);
        clientes = new ClienteDAO(conexoes);
        produtos = new ProdutoDAO(conexoes);
        pedidos = new PedidoDAO(conexoes);
        itens = new ItemPedidoDAO(conexoes);
        finalizador = new FinalizadorPedidoJdbc(conexoes);
        cliente = new ClienteServico(clientes).cadastrar(new Cliente("Ana", "529.982.247-25", "ana@exemplo.com"));
        notebook = produtos.salvar(new Produto("Notebook", new BigDecimal("3000.00"), 5));
        mouse = produtos.salvar(new Produto("Mouse", new BigDecimal("100.00"), 3));
    }

    @AfterEach
    void fecharBanco() throws SQLException {
        if (bancoAberto != null) {
            bancoAberto.close();
        }
    }

    @Test
    void deveCadastrarEMontarPedidoComDoisItensEPagarComPixPeloConsole() {
        ConsoleCrud console = new ConsoleCrud(produtos, clientes, pedidos, itens, finalizador);
        console.executar(new String[]{"--crud", "cliente", "criar", "Bruna", "111.444.777-35", "bruna@exemplo.com"});
        console.executar(new String[]{"--crud", "produto", "criar", "Monitor", "3000.00", "5"});

        Cliente compradora = clientes.buscarPorEmail("bruna@exemplo.com").orElseThrow();
        Produto monitor = produtos.buscarPorNome("Monitor").orElseThrow();
        console.executar(new String[]{"--crud", "pedido", "criar", "102", compradora.getId().toString()});
        Pedido rascunho = pedidos.listarPorCliente(compradora.getId()).get(0);
        String id = rascunho.getId().toString();
        console.executar(new String[]{"--crud", "item", "criar", id, monitor.getId().toString(), "2"});
        console.executar(new String[]{"--crud", "item", "criar", id, mouse.getId().toString(), "1"});

        console.executar(new String[]{"--crud", "pedido", "pagar", id});
        assertAll(
            () -> assertEquals("ABERTO", reler(rascunho).getStatus()),
            () -> assertNull(reler(rascunho).getComprovante()),
            () -> assertEquals(5, estoque(monitor)),
            () -> assertEquals(3, estoque(mouse))
        );

        console.executar(new String[]{"--crud", "pedido", "finalizar", id});
        console.executar(new String[]{"--crud", "pedido", "pagar", id});

        Pedido pago = reler(rascunho);
        assertAll(
            () -> assertEquals(compradora.getId(), pago.getCliente().getId()),
            () -> assertEquals(0, TOTAL.compareTo(pago.getTotal())),
            () -> assertEquals(2, pago.getItens().size()),
            () -> assertEquals(2L, pago.getItens().stream().map(item -> item.getProduto().getId()).distinct().count()),
            () -> assertEquals("PAGO", pago.getStatus()),
            () -> assertTrue(pago.getComprovante() != null && pago.getComprovante().startsWith("PIX-")),
            () -> assertEquals(3, estoque(monitor)),
            () -> assertEquals(2, estoque(mouse))
        );
    }

    @Test
    void deveCobrarOTotalUmaVezQuandoGatewayAprova() throws Exception {
        Pedido pedido = finalizador.finalizar(pedidoComDoisItens());
        when(gateway.processar(any(BigDecimal.class))).thenReturn(true);
        when(gateway.getComprovante()).thenReturn("GW-123");
        ArgumentCaptor<BigDecimal> valor = ArgumentCaptor.forClass(BigDecimal.class);

        pedido.pagar(gateway);
        pedidos.salvar(pedido);

        Pedido pago = reler(pedido);
        assertThrows(IllegalStateException.class, () -> pago.pagar(gateway));
        assertAll(
            () -> {
                verify(gateway).processar(valor.capture());
                assertEquals(0, TOTAL.compareTo(valor.getValue()));
            },
            () -> assertEquals("PAGO", pago.getStatus()),
            () -> assertEquals("GW-123", pago.getComprovante()),
            () -> assertEquals(3, estoque(notebook)),
            () -> assertEquals(2, estoque(mouse))
        );
    }

    @Test
    void devePreservarPedidoEEstoqueQuandoGatewayRecusa() throws Exception {
        Pedido pedido = finalizador.finalizar(pedidoComDoisItens());
        when(gateway.processar(TOTAL)).thenReturn(false);
        when(gateway.getDescricao()).thenReturn("Gateway de teste");

        assertThrows(PagamentoRecusadoException.class, () -> pedido.pagar(gateway));

        Pedido persistido = reler(pedido);
        assertAll(
            () -> assertEquals("FINALIZADO", pedido.getStatus()),
            () -> assertEquals("FINALIZADO", persistido.getStatus()),
            () -> assertNull(pedido.getComprovante()),
            () -> assertNull(persistido.getComprovante()),
            () -> assertEquals(2, persistido.getItens().size()),
            () -> assertEquals(0, TOTAL.compareTo(persistido.getTotal())),
            () -> assertEquals(3, estoque(notebook)),
            () -> assertEquals(2, estoque(mouse)),
            () -> verify(gateway).processar(TOTAL),
            () -> verify(gateway, never()).getComprovante()
        );
    }

    @Test
    void deveBloquearPedidoSemItensAntesDeCobrar() {
        Pedido vazio = pedidos.salvar(new Pedido(101, cliente));

        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> finalizador.finalizar(vazio)),
            () -> assertThrows(IllegalStateException.class, () -> vazio.pagar(gateway)),
            () -> assertEquals("ABERTO", reler(vazio).getStatus()),
            () -> assertEquals(0, BigDecimal.ZERO.compareTo(reler(vazio).getTotal())),
            () -> assertNull(reler(vazio).getComprovante()),
            () -> assertTrue(itens.listarPorPedido(vazio.getId()).isEmpty()),
            () -> assertEquals(5, estoque(notebook)),
            () -> verifyNoInteractions(gateway)
        );
    }

    @Test
    void deveReverterBaixaQuandoSegundoItemTemEstoqueInsuficiente() throws Exception {
        Pedido rascunho = pedidoComDoisItens();
        produtos.atualizarEstoque(mouse.getId(), 0);

        EstoqueInsuficienteException erro = assertThrows(EstoqueInsuficienteException.class,
            () -> finalizador.finalizar(rascunho));
        Pedido preservado = reler(rascunho);

        assertAll(
            () -> assertEquals(mouse.getId(), erro.getProduto().getId()),
            () -> assertEquals("ABERTO", preservado.getStatus()),
            () -> assertEquals(2, preservado.getItens().size()),
            () -> assertEquals(0, TOTAL.compareTo(preservado.getTotal())),
            () -> assertEquals(5, estoque(notebook)),
            () -> assertEquals(0, estoque(mouse))
        );

        produtos.atualizarEstoque(mouse.getId(), 1);
        Pedido finalizado = finalizador.finalizar(preservado);
        assertAll(
            () -> assertEquals("FINALIZADO", finalizado.getStatus()),
            () -> assertEquals(3, estoque(notebook)),
            () -> assertEquals(0, estoque(mouse))
        );
    }

    private Pedido pedidoComDoisItens() {
        Pedido pedido = pedidos.salvar(new Pedido(101, cliente));
        itens.inserir(pedido.getId(), new ItemPedido(notebook, 2));
        itens.inserir(pedido.getId(), new ItemPedido(mouse, 1));
        return pedido;
    }

    private Pedido reler(Pedido pedido) {
        return pedidos.buscarPorId(pedido.getId()).orElseThrow();
    }

    private int estoque(Produto produto) {
        return produtos.buscarPorId(produto.getId()).orElseThrow().getQuantidadeEmEstoque();
    }
}
