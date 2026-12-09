# Registro de migração e decisões técnicas

| Área | Aula 13 | Aula 14 em diante | Responsabilidade |
|---|---|---|---|
| Mapeamento | SQL e montagem de objetos em cada DAO | Quatro classes anotadas como entidades | A equipe define nomes de campos, chaves e relacionamentos |
| CRUD | DAOs e PreparedStatement | Três repositórios Spring Data. Os itens são gerenciados pelo pedido | A equipe define o que pode ser alterado ou excluído |
| Conexões | Abertura e fechamento explícitos no JDBC | DataSource e pool configurados pelo Spring | Credenciais são externas ao código |
| Transação | A mesma Connection é usada para gravar pedido e atualizar estoque | `@Transactional` e bloqueio dos produtos na mesma ordem de ID | A equipe define o limite da transação e o comportamento em falhas |
| Interface | Console JDBC | Recepção HTTP e demonstração Spring usando os mesmos serviços | O domínio continua responsável por total, estado e formas de pagamento |
| Exclusão | Regras nas operações SQL e nas chaves estrangeiras | Composição JPA, exclusão lógica de produto e proteção do histórico | A equipe escolhe a política de cada relacionamento |

## Decisões

- **Composição.** O item pertence a um único pedido, guarda o preço da compra e é removido com o rascunho que o contém. Cliente e produto têm existência própria e mantêm o vínculo para consulta histórica.
- **Polimorfismo.** O pedido recebe o contrato `ProcessadorPagamento`. Pix, boleto, cartão e dinheiro encapsulam suas próprias validações. A seleção do tipo de pagamento fica na fronteira da aplicação.
- **Persistência.** O padrão Repository reduz o acoplamento com o banco. O Spring gera o SQL comum e a transação fica na camada de serviço. O schema SQL preserva os nomes e as restrições do banco anterior.
- **Status do pedido.** Uma compra direta passa de aberto para pago com a baixa de estoque na mesma transação. Um pedido previamente finalizado já baixou estoque e paga sem um segundo desconto. A simulação registra o comprovante na compra. Um gateway financeiro real exigiria idempotência e conciliação independentes do rollback do banco.
- **API.** DTOs representam o contrato externo. A aplicação converte erros esperados em 400, 404 ou 409, indisponibilidade do banco em 503 e falhas inesperadas em 500.

## Comparação de código

O modo JDBC permanece para consulta histórica e aula 13. A comparação mede somente os arquivos que implementam a infraestrutura de cada opção. Neste instantâneo, são **885 linhas** nos arquivos de persistência JDBC e **50 linhas** nas interfaces Spring Data, contando comentários e linhas em branco. No PowerShell, a partir da raiz, confira os mesmos arquivos:

```powershell
$base = 'src/main/java/com/senai/ecommerce'
(Get-ChildItem "$base/persistencia" -Filter '*.java' | ForEach-Object { [IO.File]::ReadAllLines($_.FullName).Count } | Measure-Object -Sum).Sum
(Get-ChildItem "$base/repositorio/jpa" -Filter '*.java' | ForEach-Object { [IO.File]::ReadAllLines($_.FullName).Count } | Measure-Object -Sum).Sum
```

As validações e os serviços continuam fazendo parte do projeto em ambas as versões. O [script de migração](migracao-aula-14.sql) atualiza os campos de um banco criado antes da migração. O [checklist de testes](TESTES_E_COBERTURA.md) registra os fluxos de verificação.
