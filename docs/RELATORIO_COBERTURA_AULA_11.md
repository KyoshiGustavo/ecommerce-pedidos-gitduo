# Relatório técnico de cobertura — Aula 11

| Campo | Valor |
| --- | --- |
| Equipe | Gustavo Kyoshi e João Miranda |
| Branch | `feature/testes-integracao` |
| Pull request | Pendente de abertura |
| JaCoCo / Mockito / JUnit Jupiter | 0.8.12 / 5.11.0 / 5.10.2 |
| Data da medição | 01/12/2026 (horário de São Paulo) |

## 1. Retrato inicial

O projeto recebido já incluía o CRUD da Aula 13 no commit `c2ee456`. Foram feitas duas medições iniciais. O commit `bc445e3` registra a versão integrada da Aula 10 no histórico deste repositório. A base `c2ee456` foi medida antes de adicionar os cinco testes desta entrega. A comparação direta usa a base recebida porque as classes e os caminhos de execução são os mesmos.

## 2. Fluxos implementados

| Fluxo | Classes principais | Verificação |
| --- | --- | --- |
| Cadastro até pagamento via Pix | ConsoleCrud, ClienteServico, DAOs, Pedido, Pix | Cadastra e consulta cliente e produto. Dois produtos distintos aparecem uma vez na lista e somam R$ 6.100,00. O pedido só pode ser pago após finalizar. O comprovante e a situação PAGO são recuperados do banco, com uma única baixa no estoque. |
| Pagamento aprovado pelo gateway | Pedido, ProcessadorPagamento, PedidoDAO | O total exato é cobrado uma vez, a situação e o comprovante são gravados, e uma segunda tentativa é recusada. |
| Pagamento recusado | Pedido, ProcessadorPagamento, DAOs | A recusa preserva FINALIZADO, total, itens e os saldos anteriores à tentativa. O comprovante segue ausente. |
| Pedido sem itens | Pedido, FinalizadorPedidoJdbc, ItemPedidoDAO | Finalização e pagamento falham, o rascunho permanece ABERTO e o processador não é acionado. |
| Estoque insuficiente | FinalizadorPedidoJdbc, ProdutoDAO, PedidoDAO | A transação desfaz a baixa do primeiro produto quando falta o segundo. O rascunho, os itens e o total são preservados e a finalização funciona após reposição. |

A primeira tentativa do novo teste encontrou um erro de compilação no acesso ao método de abertura da conexão, que é restrito ao pacote de persistência. A conexão que mantém o H2 aberto passou a ser criada via JDBC público. A configuração inicial do Mockito também falhou ao tentar anexar um agente na JVM do ambiente. A suíte passou usando `mock-maker-subclass`.

**Regra confirmada** — No CRUD atual, o estoque persistido baixa em `FinalizadorPedidoJdbc`. O pagamento ocorre depois da finalização. Uma recusa preserva o pedido FINALIZADO e conserva o estoque que já estava reservado. No caminho de objetos em memória, `Pedido.adicionarItem` baixa o estoque do objeto recebido. O modelo atual aceita linhas repetidas para um mesmo produto. O teste de múltiplos itens verifica duas inclusões de produtos distintos, cada uma gravada uma vez.

## 3. Dublês utilizados

| Colaborador | Tipo | Motivo |
| --- | --- | --- |
| Cliente, Produto, Pedido e ItemPedido | Reais | As regras de domínio precisam executar de ponta a ponta. |
| Pix | Real | Implementação local e sem operação de rede. |
| DAOs | Reais, com H2 em memória | Exercitam SQL, persistência e rollback em um banco isolado por teste. |
| ProcessadorPagamento | Mock Mockito | A interface existente é o ponto de entrada para uma cobrança externa. O projeto ainda não integra um gateway real. |
| Relógio | Sem dublê | Nenhuma asserção depende de data ou hora. |

`when` configura o resultado da cobrança. `ArgumentCaptor` verifica os R$ 6.100,00 recebidos pelo processador. `verify(gateway, never()).getComprovante()` verifica a não-ação na recusa. `verifyNoInteractions(gateway)` confirma que um pedido vazio nem chega à cobrança.

## 4. Retrato final

Cada célula de cobertura mostra **linhas / ramos**. O traço indica pacote ausente ou sem ramos executáveis.

| Pacote | Classes finais | Aula 10 (`bc445e3`) | Base recebida | Final | Variação de linhas |
| --- | ---: | --- | --- | --- | --- |
| `com.senai.ecommerce` | 1 | 0,00% / — | 0,00% / 0,00% | 0,00% / 0,00% | +0,00 p.p. |
| `com.senai.ecommerce.apresentacao` | 1 | — | 0,00% / 0,00% | 51,38% / 35,42% | +51,38 p.p. |
| `com.senai.ecommerce.excecao` | 3 | 0,00% / — | 53,33% / — | 73,33% / — | +20,00 p.p. |
| `com.senai.ecommerce.modelo` | 6 | 55,28% / 45,16% | 70,97% / 52,38% | 74,84% / 54,76% | +3,87 p.p. |
| `com.senai.ecommerce.modelo.pagamento` | 6 | 43,48% / — | 43,48% / — | 43,48% / — | +0,00 p.p. |
| `com.senai.ecommerce.persistencia` | 11 | — | 91,30% / 71,57% | 91,56% / 72,55% | +0,26 p.p. |
| `com.senai.ecommerce.repositorio` | 7 | — | 100,00% / — | 100,00% / — | +0,00 p.p. |
| `com.senai.ecommerce.servico` | 1 | — | 87,50% / 75,00% | 87,50% / 75,00% | +0,00 p.p. |
| `com.senai.ecommerce.util` | 1 | 0,00% / 0,00% | 0,00% / 0,00% | 0,00% / 0,00% | +0,00 p.p. |
| **Total** | **28** | **37,86% / 33,33%** | **64,75% / 44,78%** | **73,37% / 52,24%** | **+8,62 p.p.** |

| Métrica | Aula 10 | Base recebida | Após atualização |
| --- | ---: | ---: | ---: |
| Testes aprovados | 3 | 20 | 25 |
| Tempo da suíte JUnit | 0,09 s | 0,58 s | 11,80 s |

A medição foi executada com `javac`, JUnit Console e o agente JaCoCo. O Maven está configurado para gerar o HTML com `mvn clean test` em `target/site/jacoco/index.html`. A resolução de dependências do Maven ficou pendente neste ambiente. O HTML gerado é local e `target/` está no `.gitignore`.

### Cobertura por classe

| Classe | Linhas | Ramos |
| --- | ---: | ---: |
| `Aplicacao` | 0,00% | 0,00% |
| `ConsoleCrud` | 51,38% | 35,42% |
| `ECommerceException` | 50,00% | — |
| `EstoqueInsuficienteException` | 85,71% | — |
| `PagamentoRecusadoException` | 75,00% | — |
| `Cliente` | 88,24% | 62,50% |
| `Funcionario` | 0,00% | 0,00% |
| `ItemPedido` | 83,33% | 57,14% |
| `Pedido` | 87,27% | 69,23% |
| `Pessoa` | 85,71% | 50,00% |
| `Produto` | 70,00% | 55,00% |
| `Boleto` | 0,00% | — |
| `CartaoCredito` | 0,00% | — |
| `Dinheiro` | 0,00% | — |
| `FormaPagamento` | 85,71% | — |
| `Pix` | 100,00% | — |
| `ClienteDAO` | 91,49% | 100,00% |
| `ConexaoFactory` | 60,00% | — |
| `EsquemaBanco` | 78,57% | 83,33% |
| `FinalizadorPedidoJdbc` | 97,67% | 100,00% |
| `ItemPedidoDAO` | 95,65% | 50,00% |
| `Jdbc` | 86,67% | 65,79% |
| `PedidoDAO` | 92,94% | 62,50% |
| `PedidoDAO$Cabecalho` | 100,00% | — |
| `ProdutoDAO` | 95,71% | 87,50% |
| `RepositorioException` | 100,00% | — |
| `ClienteServico` | 87,50% | 75,00% |
| `PedidoUtils` | 0,00% | 0,00% |

## 5. Análise das lacunas

A cobertura final de 73,37% supera a meta de 70% de linhas. O resultado inclui o aplicativo inteiro e o CRUD da Aula 13. A entrega priorizou os fluxos de pedido e pagamento. O teste pelo console cobre o caminho da compra, enquanto comandos independentes de edição, exclusão e consulta seguem parcialmente descobertos.

| Classe ou trecho | Lacuna | Decisão |
| --- | --- | --- |
| Aplicacao | Inicialização, argumentos e configuração do ambiente | Cobrir a inicialização com um teste próprio do ponto de entrada. |
| ConsoleCrud | Erros de argumentos e operações fora da compra | Priorizar mensagens e tratamento de erro. Os DAOs já têm testes de CRUD. |
| PedidoUtils | Formatação e utilitários de pedido | Cobrir comportamento quando houver cenário que dependa dele. |
| Funcionario | Validações de dados do funcionário | Cobrir em teste unitário. O fluxo da compra utiliza Cliente. |
| Boleto, CartaoCredito e Dinheiro | Processadores locais fora do fluxo Pix | Verificar cada contrato em testes próprios. A simulação de recusa desta entrega usa o contrato ProcessadorPagamento. |

Getters triviais e `toString` não receberam cenários próprios só para aumentar a porcentagem.

## 6. Cobertura de ramos

| Método | Cenário descoberto nesta execução | Decisão |
| --- | --- | --- |
| Pedido.pagar | Processador nulo | Cobrir a validação em teste unitário. Ausência de itens, recusa e tentativa de reprocessar pedido pago foram exercitadas. |
| ClienteServico.cadastrar | Receber cliente que já tem ID | Cobrir em teste unitário para proteger a separação entre cadastro e atualização. |
| ConsoleCrud.executar | Quantidade de argumentos inválida | Cobrir no teste do ponto de entrada. |
| Jdbc.transacao | Falha durante o próprio rollback | Simular uma conexão que falha ao reverter, em teste específico da camada JDBC. |

## 7. Autoavaliação

A persistência é o pacote mais coberto entre os que têm volume relevante de código executável. O ponto de maior incerteza é a recuperação diante de falhas da infraestrutura de banco, principalmente se a própria conexão impedir o rollback. Os novos testes usam asserções observáveis sobre pedido, estoque, comprovante e interações. A execução foi repetida para confirmar que os testes não dependem da ordem.

## 8. Dependências da próxima etapa

O ZIP recebido já traz as etapas de persistência das Aulas 12 e 13. A suíte desta entrega usa H2 para rodar sem servidor MySQL local e reaproveita a infraestrutura JDBC do projeto.
