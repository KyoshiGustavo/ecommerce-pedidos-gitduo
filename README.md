# Sistema de Gestão de Pedidos para E-commerce

Projeto da disciplina Desenvolvimento Back-End da turma CSTADS601. O sistema cadastra produtos e clientes, mantém rascunhos de pedidos, calcula totais com `BigDecimal` e baixa o estoque em uma transação. O pagamento é simulado com Pix, boleto, cartão ou dinheiro.

## Rodar no Windows

**Com o ZIP desta entrega:** extraia a pasta inteira, instale Java 17 ou 21 e dê dois cliques em **INICIAR.cmd**. Quando aparecer `Started EcommerceApplication`, abra **http://localhost:8080**. O JAR em `executavel/` inclui o site, a API e o banco H2. Os registros ficam em `dados/` mesmo depois de fechar o programa. Para parar, use Ctrl+C. Se o CMD não encontrar Java, execute `winget install --id Microsoft.OpenJDK.17 --exact` e reabra o terminal.

**Com MySQL para a apresentação:** instale Java 17 ou 21, abra o Docker Desktop com contêineres Linux e execute **INICIAR-MYSQL.cmd**. O Docker inicia apenas o MySQL na porta local 3307. O script aguarda o banco ficar pronto e executa o JAR pelo Java do Windows na própria janela do CMD. A primeira execução pode baixar a imagem MySQL. Quando aparecer `Started EcommerceApplication`, abra **http://localhost:8080**.

Para parar o Spring Boot, pressione Ctrl+C. Para parar o MySQL mantendo os dados, rode `docker compose down` na pasta do projeto. Use `docker compose logs banco` para ver os logs do MySQL. O volume MySQL tem o mesmo nome da versão anterior. Se houver um contêiner `app` dessa versão, o iniciador o remove ao atualizar o projeto Docker. As bases H2 e MySQL são independentes.

Se a porta 3307 estiver ocupada, execute `set "MYSQL_HOST_PORT=3308"` no CMD antes de chamar `INICIAR-MYSQL.cmd`. Se você já personalizou a senha do usuário `pedidos`, exporte `MYSQL_APP_PASSWORD` no mesmo CMD antes de iniciar para reutilizar a senha existente.

**Primeira compra:** em **Clientes**, cadastre nome, documento e e-mail fictícios. Em **Produtos**, cadastre dois produtos com preço e estoque. No **Catálogo**, adicione ambos. No **Carrinho**, escolha o cliente, informe um número de pedido inédito e clique em **Criar pedido**. Em **Pedidos**, confira o total, escolha Pix e registre o pagamento simulado. O comprovante aparece no histórico e o estoque diminui. Para demonstrar o rollback, tente pagar outro pedido com quantidade superior ao estoque e confira o saldo novamente.

**Gerar o executável a partir do código** (Node 22.12+, JDK 17 ou 21 e Maven). Na raiz, pelo CMD:

```bat
cd front
npm ci
npm run build
cd ..
mvn clean verify
if not exist executavel mkdir executavel
copy /Y target\ecommerce-pedidos-1.0-SNAPSHOT.jar executavel\ecommerce.jar
INICIAR.cmd
```

## Equipe e matriz de contribuições

| Integrante | Módulos com evidência no histórico | Classes e arquivos | Evidência | Demonstração proposta |
|---|---|---|---|---|
| João Miranda | Pagamento polimórfico e CRUD transacional | `ProcessadorPagamento`, `Dinheiro`, DAOs e `FinalizadorPedidoJdbc` | `8fcd18e`, `68617a5`, PRs #10 e #15 | Pedido pago, estoque no banco e rollback |
| Gustavo Kyoshi | Domínio, herança, exceções, testes unitários e interface React | `Pedido`, formas de pagamento, pacote `excecao`, `PedidoTest` e `front/` | `9242816`, `9cc7505`, `698d4fe`, `3ea0083`, `51773ad` | Diagrama, validações e suíte de testes |

A matriz registra as contribuições identificadas no histórico desta versão. Atualizem as evidências das aulas 14 e 15 com os PRs efetivamente publicados. Para conferir autoria e revisões, usem `git shortlog -sn --no-merges` e a aba Pull requests do GitHub.

## Executar no CMD do Windows

Requisitos: JDK 17, Maven 3.6.3 ou superior e MySQL 8. Para demonstrar a variante JDBC da aula 13, usem as instruções na seção correspondente.

Em um cliente SQL conectado ao MySQL, criem o banco vazio:

```sql
CREATE DATABASE IF NOT EXISTS ecommerce CHARACTER SET utf8mb4;
```

Se forem reutilizar um banco que já contém as tabelas da aula 13, façam um backup e apliquem uma vez o [script de migração](docs/migracao-aula-14.sql). O script adiciona colunas e mantém os registros existentes.

Na raiz do projeto, em CMD, configurem a conexão e subam a aplicação:

```bat
set "DB_URL=jdbc:mysql://localhost:3306/ecommerce"
set "DB_USER=seu_usuario_mysql"
set "DB_PASSWORD=sua_senha_mysql"
mvn spring-boot:run
```

O Spring cria as tabelas ausentes com `schema.sql` e valida o mapeamento JPA. A API escuta em `http://localhost:8080/api`. Os nomes anteriores `ECOMMERCE_DB_URL`, `ECOMMERCE_DB_USER` e `ECOMMERCE_DB_PASSWORD` também são aceitos pelo Spring. A aplicação usa um banco separado em memória para os testes automatizados.

## Apresentação ao vivo

Na mesma configuração de banco, iniciem com o perfil `demo`:

```bat
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

O console imprime os IDs de um cliente, dois produtos, um pedido pago via Pix e um rascunho que provoca falta de estoque. O total esperado é **R$ 285,50**. Os estoques esperados após a compra são 3 teclados e 7 mouses. O erro do segundo pedido aparece com o motivo e o rascunho continua em `ABERTO`. Cada execução grava novos dados de demonstração, então usem um banco acadêmico.

No cliente MySQL, consultem os IDs mostrados no console:

```sql
SELECT id, nome, documento, email FROM cliente ORDER BY id DESC LIMIT 3;
SELECT id, nome, preco, quantidade, ativo FROM produto ORDER BY id DESC LIMIT 4;
SELECT id, numero, cliente_id, situacao, comprovante FROM pedido ORDER BY id DESC LIMIT 4;
SELECT pedido_id, produto_id, quantidade, preco_praticado
FROM item_pedido ORDER BY id DESC LIMIT 6;
```

Mostrem também o [diagrama de domínio](docs/modelo-dominio.png), uma decisão de arquitetura, a matriz acima e o resultado de `mvn test`. Cada integrante apresenta a parte que consegue explicar e mostrar no histórico.

## Testes e CI

```bat
mvn clean test
start "" target\site\jacoco\index.html
mvn clean verify
```

- JUnit 5 cobre o domínio. Os testes da aula 13 continuam exercitando os DAOs com H2 no modo MySQL.
- `PedidoFluxoIT` usa os serviços e repositórios reais, com Mockito no processador externo. Verifica o pagamento, a recusa e o rollback por falta de estoque.
- `ApiPedidosIT` exercita o contrato HTTP com MockMvc e persistência JPA. A suíte roda sem credenciais de MySQL.
- O workflow `.github/workflows/ci.yml` usa Java 17, compila, testa e disponibiliza o relatório JaCoCo em cada push e pull request. A execução fica na aba Actions do GitHub após publicar a branch.
- A meta é **70% de linhas**. A revisão atingiu **71,2%** (65 testes aprovados), conforme o [plano e relatório de testes](docs/TESTES_E_COBERTURA.md).

## API REST

| Recurso | Operações |
|---|---|
| `/api/produtos` | `GET` e `POST` na coleção, `GET`, `PUT` e `DELETE` por ID, `PUT /{id}/reativacao` para reativar |
| `/api/clientes` | `GET` e `POST` na coleção, `GET`, `PUT` e `DELETE` por ID |
| `/api/pedidos` | `GET` e `POST` na coleção, `GET`, `PUT` e `DELETE` por ID, `POST /{id}/finalizacao` e `POST /{id}/pagamentos` |

O contrato, os exemplos JSON e a coleção Postman estão em [Documentação da API](docs/API.md). O front-end React usa a mesma API para clientes, produtos, pedidos e pagamentos. Durante o desenvolvimento, `npm run dev` em `front/` encaminha as consultas para a API em localhost:8080.

## Checklist da entrega por aula

| Aulas | O que conferir |
|---|---|
| 01–02 | README, autoria, branches e revisões nos PRs do histórico oficial |
| 03–08 | Utilitários, classes do domínio, herança, composição e pagamento pela interface |
| 09–11 | Mensagens úteis, suíte verde, cobertura de linhas no JaCoCo e registro das lacunas |
| 12–13 | CRUD JDBC, exclusão lógica, rollback e evidências do teste cruzado |
| 14 | Spring Boot, JPA, configuração por variáveis de ambiente e registro de migração |
| 15 | API REST, coleção Postman e execução bem-sucedida do workflow no GitHub |
| 16 | Demonstração ao vivo, matriz de contribuições e evidências dos PRs publicados |

A apresentação se concentra no fluxo das aulas 01 a 14. A API pode ser usada como forma de demonstração. O desafio da aula 15 também pede a confirmação do pipeline de integração contínua.


## Arquitetura e documentação

- `modelo/` aplica encapsulamento, herança, composição e polimorfismo. `Pedido` controla seus itens e delega o pagamento a `ProcessadorPagamento`.
- `servico/` concentra o cadastro e as operações transacionais. `repositorio/jpa/` cuida da persistência Spring Data.
- `api/` recebe DTOs, valida o JSON, encaminha as operações e padroniza erros HTTP.
- `persistencia/`, as interfaces JDBC e `Aplicacao` preservam a implementação das aulas 12 e 13. Com as variáveis `ECOMMERCE_DB_URL`, `ECOMMERCE_DB_USER` e `ECOMMERCE_DB_PASSWORD`, use `mvn compile exec:java "-Dexec.args=--crud preparar"` e `mvn exec:java "-Dexec.args=--crud ajuda"`. Para demonstrar os utilitários da aula 03, use `mvn compile exec:java "-Dexec.args=--utilitarios"`.
- [Decisão sobre herança](REGISTRO_HERANCA.md) · [Diagrama editável](docs/modelo-dominio.drawio) · [Mapa de exceções](docs/EXCECOES.md) · [Políticas de exclusão](docs/POLITICAS_EXCLUSAO_AULA_13.md) · [Teste cruzado](docs/REGISTRO_DE_TESTE_CRUZADO_AULA_13.md) · [Registro de migração e decisões](docs/MIGRACAO_E_ARQUITETURA.md)

Projeto acadêmico da Faculdade de Tecnologia SENAI Antonio Adolpho Lobbe.
