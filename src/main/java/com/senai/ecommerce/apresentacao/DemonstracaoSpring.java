package com.senai.ecommerce.apresentacao;

import com.senai.ecommerce.api.ClienteDto;
import com.senai.ecommerce.api.PedidoDto;
import com.senai.ecommerce.api.ProdutoDto;
import com.senai.ecommerce.excecao.ECommerceException;
import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import com.senai.ecommerce.modelo.pagamento.TipoPagamento;
import com.senai.ecommerce.servico.CadastroClienteServico;
import com.senai.ecommerce.servico.CatalogoServico;
import com.senai.ecommerce.servico.PedidoServico;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Profile("demo")
public class DemonstracaoSpring implements CommandLineRunner {
    private final CadastroClienteServico clientes;
    private final CatalogoServico catalogo;
    private final PedidoServico pedidos;

    public DemonstracaoSpring(CadastroClienteServico clientes, CatalogoServico catalogo, PedidoServico pedidos) {
        this.clientes = clientes;
        this.catalogo = catalogo;
        this.pedidos = pedidos;
    }

    @Override
    public void run(String... args) throws ECommerceException {
        String sufixo = UUID.randomUUID().toString().substring(0, 8);
        var cliente = clientes.cadastrar(new ClienteDto.Entrada("Cliente Demo", "DEMO-" + sufixo,
            "demo+" + sufixo + "@example.com", null, null));
        var teclado = catalogo.cadastrar(new ProdutoDto.Entrada("Teclado Demo " + sufixo, null,
            new BigDecimal("120.00"), 5));
        var mouse = catalogo.cadastrar(new ProdutoDto.Entrada("Mouse Demo " + sufixo, null,
            new BigDecimal("45.50"), 8));

        int numero = ThreadLocalRandom.current().nextInt(1_000_000, 1_999_999_999);
        var pedido = pedidos.cadastrar(new PedidoDto.Entrada(numero, cliente.id(),
            List.of(new PedidoDto.ItemEntrada(teclado.id(), 2), new PedidoDto.ItemEntrada(mouse.id(), 1))));
        var pago = pedidos.pagar(pedido.id(), TipoPagamento.PIX.criarProcessador());
        System.out.printf("Cliente id=%d | Produtos id=%d, %d | Pedido id=%d%n",
            cliente.id(), teclado.id(), mouse.id(), pago.id());
        System.out.printf("Total: R$ %s | Situação: %s | Comprovante: %s%n",
            pago.total(), pago.situacao(), pago.comprovante());
        System.out.printf("Estoque após pagamento: teclado=%d, mouse=%d%n",
            catalogo.buscar(teclado.id()).quantidadeEmEstoque(), catalogo.buscar(mouse.id()).quantidadeEmEstoque());

        var semEstoque = pedidos.cadastrar(new PedidoDto.Entrada(numero + 1, cliente.id(),
            List.of(new PedidoDto.ItemEntrada(teclado.id(), 99))));
        try {
            pedidos.pagar(semEstoque.id(), TipoPagamento.PIX.criarProcessador());
        } catch (EstoqueInsuficienteException erro) {
            System.out.println(erro.getMessage() + ". Reduza a quantidade ou reponha o estoque.");
            System.out.printf("Pedido %d permanece %s e pode ser corrigido.%n",
                semEstoque.id(), pedidos.buscar(semEstoque.id()).situacao());
        }
    }
}
