# Aula 11 — Relatório técnico de cobertura de testes

## Identificação

| Campo | Valor |
|---|---|
| Equipe | João Miranda e Gustavo Kyoshi |
| Branch e PR desta revisão | A registrar após publicação |
| JaCoCo / Mockito | 0.8.13 / 5.17.0 |
| Data da medição | 08/12/2026 |
| Comando | `mvn clean verify` com Java 17 |

## Parte 1 — O retrato inicial

A referência disponível é a entrega imediatamente anterior a esta revisão, com 58 testes. A medição original feita antes da Aula 11 não está registrada.

| Pacote | Linhas | Ramos | Classes |
|---|---|---|---|
| `com.senai.ecommerce` | 2,0% | 0,0% | 2 |
| `com.senai.ecommerce.api` | 84,4% | 0,0% | 19 |
| `com.senai.ecommerce.apresentacao` | 0,0% | 0,0% | 2 |
| `com.senai.ecommerce.excecao` | 76,5% | — | 4 |
| `com.senai.ecommerce.modelo` | 82,5% | 64,8% | 8 |
| `com.senai.ecommerce.modelo.pagamento` | 82,1% | 62,5% | 8 |
| `com.senai.ecommerce.persistencia` | 91,3% | 71,6% | 11 |
| `com.senai.ecommerce.repositorio` | 100,0% | — | 7 |
| `com.senai.ecommerce.servico` | 93,4% | 85,0% | 4 |
| `com.senai.ecommerce.util` | 0,0% | 0,0% | 1 |

## Parte 2 — Fluxos de integração implementados

| Fluxo | Evidência | O que verifica |
|---|---|---|
| Pedido com dois itens e pagamento | `PedidoFluxoIT.fluxoCompleto` | Total, estado PAGO, recibo e baixa sem duplicação |
| Pagamento recusado | `PedidoFluxoIT.pagamentoRecusado` | Rascunho e estoque preservados, sem comprovante |
| Pedido vazio | `PedidoFluxoIT.pedidoSemItens` | Estado ABERTO, estoque intacto e nenhuma cobrança |
| Falha de estoque no segundo item | `PedidoFluxoIT.estoqueInsuficiente` | Reversão da primeira baixa e nenhuma chamada ao gateway |
| CRUD e contrato HTTP | `CrudIntegracaoTest` e `ApiPedidosIT` | Validação, integridade referencial, histórico e exclusão lógica |

No fluxo persistido, adicionar um item ao rascunho preserva o estoque. A baixa ocorre na transação de finalização ou no pagamento de um pedido aberto. O serviço usa `PedidoServico` e o JDBC usa `FinalizadorPedidoJdbc`.

## Parte 3 — Dublês utilizados

| Colaborador | Uso | Justificativa |
|---|---|---|
| Pedido, item e produto | Reais | Exercitam as regras de negócio |
| Repositórios | Reais, com H2 no modo MySQL | Exercitam transação e persistência |
| Pix | Real no teste HTTP, com processamento simulado no próprio projeto | Verifica o caminho de pagamento disponível ao usuário |
| Processador de pagamento | `@Mock` em `PedidoFluxoIT` | Controla aprovação e recusa e permite observar chamadas |

`verify(gateway).processar(total)` confere o valor. `verify(gateway, never()).getComprovante()` comprova a ausência de emissão após a recusa. O cenário sem estoque confirma que a cobrança sequer é acionada.

## Parte 4 — O retrato final

| Pacote | Linhas | Ramos | Variação em linhas | Meta de 70% |
|---|---|---|---|---|
| `com.senai.ecommerce` | 2,0% | 0,0% | +0,0 p.p. | Abaixo |
| `com.senai.ecommerce.api` | 84,4% | 0,0% | +0,0 p.p. | Sim |
| `com.senai.ecommerce.apresentacao` | 0,0% | 0,0% | +0,0 p.p. | Abaixo |
| `com.senai.ecommerce.excecao` | 76,5% | — | +0,0 p.p. | Sim |
| `com.senai.ecommerce.modelo` | 83,8% | 66,9% | +1,3 p.p. | Sim |
| `com.senai.ecommerce.modelo.pagamento` | 82,1% | 62,5% | +0,0 p.p. | Sim |
| `com.senai.ecommerce.persistencia` | 91,3% | 71,6% | +0,0 p.p. | Sim |
| `com.senai.ecommerce.repositorio` | 100,0% | — | +0,0 p.p. | Sim |
| `com.senai.ecommerce.servico` | 93,4% | 85,0% | +0,0 p.p. | Sim |
| `com.senai.ecommerce.util` | 0,0% | 0,0% | +0,0 p.p. | Abaixo |

| Métrica | Revisão anterior | Atual |
|---|---|---|
| Testes | 58 | 65 |
| Cobertura de linhas | 70,9% | 71,2% |
| Cobertura de ramos | 53,3% | 54,0% |

## Parte 5 — Análise das lacunas

`apresentacao` contém o console JDBC e o inicializador da demonstração. Esses caminhos precisam da validação pelo terminal. A classe principal chama o Spring, que é iniciado diretamente pelos testes de integração. `PedidoUtils` contém os utilitários demonstrados via console. A cobertura global supera 70% e essas lacunas permanecem identificadas.

## Parte 6 — Cobertura de ramos

Os caminhos centrais de pagamento, recusa, falta de estoque e rollback são automatizados. Falhas reais de conexão e recuperação de infraestrutura continuam sendo cenários de verificação separados da suíte.

## Parte 7 — Autoavaliação

Persistência e serviços são exercitados com dados reais do teste e verificações de estado. A disponibilidade do banco e as opções do console merecem atenção durante a apresentação. A suíte roda via Maven e o workflow publica `target/site/jacoco/`.

## Parte 8 — Fica para a Aula 12

A camada JDBC continua no código em `persistencia`, com as tabelas em `schema.sql`. O MySQL é o banco de apresentação e o H2 viabiliza testes isolados.
