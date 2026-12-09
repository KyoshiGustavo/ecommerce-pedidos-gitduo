# Mapa de exceções

A equipe usa exceções verificadas para recusas de negócio previstas em estoque e pagamento. Dados inválidos e operações incompatíveis com o estado usam exceções não verificadas. No Spring, o serviço define rollback também para as exceções verificadas.

| Fluxo | Cenário | Resultado esperado | Evidência automatizada |
|---|---|---|---|
| Cadastro | Nome, documento, e-mail, preço ou estoque inválido | Avisar qual entrada precisa ser corrigida | `ProdutoTest`, `ClienteTest`, `ApiPedidosIT` |
| Cadastro | Nome de produto, e-mail ou documento duplicado | Conflito de cadastro, HTTP 409 | `CrudIntegracaoTest`, `ApiPedidosIT` |
| Pedido | Cliente ou produto inexistente | Recurso não encontrado, HTTP 404 | `ApiPedidosIT` cobre a categoria HTTP |
| Pedido | Item sem produto ou sem quantidade positiva | Entrada inválida, HTTP 400 | `ItemPedidoTest` |
| Pedido | Finalização ou pagamento sem itens | Estado inválido, HTTP 409 | `PedidoTest` |
| Pedido | Estoque insuficiente ou produto inativo | Pedido em aberto, nenhuma baixa persistida | `PedidoFluxoIT`, `CrudIntegracaoTest` |
| Pagamento | Gateway recusa a cobrança | Preservar situação e estoque, HTTP 409 | `PedidoFluxoIT` |
| Pagamento | Pedido já pago | Bloquear nova cobrança, HTTP 409 | `PedidoFluxoIT` |
| Exclusão | Cliente vinculado ou pedido fechado | Preservar histórico, HTTP 409 | `ApiPedidosIT`, `CrudIntegracaoTest` |
