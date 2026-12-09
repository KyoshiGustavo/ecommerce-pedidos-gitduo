# Aula 10 — Plano de testes unitários

## Identificação

João Miranda e Gustavo Kyoshi. Java 17 e JUnit Jupiter, executado pelo Maven Surefire. Branch e PR desta revisão serão registrados após publicação. A execução isolada inclui `ClienteTest`, `ProdutoTest`, `ItemPedidoTest`, `PedidoTest`, `BoletoTest`, `CartaoCreditoTest`, `DinheiroTest` e `PixTest`.

## Parte 0 — Combinados

Os testes usam `@DisplayName`, preparam os objetos em `@BeforeEach` e verificam efeito ou retorno. A meta é 70% de linhas do domínio. Getters simples aparecem junto com as regras que produzem seus valores.

## Parte 1 — Caminho feliz

| Classe de teste | Cenários executados |
|---|---|
| `ProdutoTest` | Consulta sem alterar estoque, baixa parcial, baixa até zero e reposição |
| `ClienteTest` | Identificação, e-mail normalizado e alteração de contato |
| `ItemPedidoTest` | Subtotal, preço histórico e alteração da quantidade |
| `PedidoTest` | Total com dois itens, consolidação, finalização e pagamento aprovado |
| `PixTest`, `BoletoTest`, `CartaoCreditoTest` e `DinheiroTest` | Cada classe verifica aprovação, comprovante e resumo |

## Parte 2 — Mapa de exceções

| Caso | Verificação |
|---|---|
| Dados de cadastro inválidos | `ClienteTest.recusar`, `ProdutoTest.recusar` e `ProdutoTest.deveRecusarDadosInvalidos` |
| Item sem produto ou quantidade válida | `ItemPedidoTest.recusar` |
| Pedido vazio | `PedidoTest.deveRecusarPagamentoDePedidoSemItens` e `deveRecusarFinalizacaoSemItens` |
| Quantidade acima do estoque | `PedidoTest.deveRecusarItemSemEstoque` confirma itens, total e estoque preservados |
| Pagamento recusado | `PedidoTest.deveManterPedidoAbertoQuandoPagamentoRecusado` verifica estado e comprovante |
| Pedido já pago | `PedidoTest.deveRecusarPagamentoDePedidoPago` verifica comprovante e ausência de segunda cobrança |
| Duplicidade, chaves estrangeiras e inativação no banco | `CrudIntegracaoTest` e `ApiPedidosIT` exercitam as regras que dependem da persistência e do contrato HTTP |

## Parte 3 — Casos de borda

A suíte percorre baixa igual ao saldo, quantidade zero, pedido vazio, preço histórico, produto repetido e tentativa de pagar duas vezes.

## Parte 4 — Cobertura por classe

Medição JaCoCo rodando apenas as oito classes de testes unitários do domínio. A cobertura combinada de `modelo` e `modelo.pagamento` foi **70,7%**.

| Classe | Linhas cobertas | Percentual |
|---|---|---|
| `Pix$TipoChave` | 1/1 | 100,0% |
| `Boleto` | 9/14 | 64,3% |
| `FormaPagamento` | 14/14 | 100,0% |
| `Dinheiro` | 9/12 | 75,0% |
| `Pix` | 12/16 | 75,0% |
| `TipoPagamento` | 0/9 | 0,0% |
| `CartaoCredito` | 10/12 | 83,3% |
| `SituacaoPedido` | 2/2 | 100,0% |
| `Pessoa` | 14/15 | 93,3% |
| `SituacaoPedidoConverter` | 0/3 | 0,0% |
| `ItemPedido` | 23/28 | 82,1% |
| `Produto` | 40/50 | 80,0% |
| `Funcionario` | 0/15 | 0,0% |
| `Pedido` | 62/90 | 68,9% |
| `Cliente` | 21/26 | 80,8% |

## Parte 5 — TDD

O PDF classifica como desejável o registro de um ciclo de TDD. Esta revisão adicionou testes de regressão ao comportamento já existente, sem registro de um ciclo RED, GREEN e REFACTOR.

## Parte 6 — Defeitos encontrados

Os cenários novos passaram com a implementação atual. A revisão fechou lacunas de teste no pedido vazio, duplicidade de pagamento, recusa do gateway e estoque.

## Parte 7 — Integração

Veja o [relatório da Aula 11](A11_06_RELATORIO_DE_COBERTURA.md) para a suíte com API, banco e efeitos da transação.
