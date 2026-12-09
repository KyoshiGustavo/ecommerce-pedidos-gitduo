# Contrato HTTP e coleção de requisições

Importe [ecommerce.postman_collection.json](ecommerce.postman_collection.json) no Postman. A coleção usa `http://localhost:8080` e extrai os identificadores das respostas. Execute a pasta de fluxo em ordem com a aplicação Spring ligada. Os endpoints recebem `Content-Type: application/json`.

| Método e caminho | Corpo | Sucesso |
|---|---|---|
| `GET /api/produtos` | — | 200 e lista do catálogo ativo |
| `POST /api/produtos` | `{"nome":"Mouse","descricao":"USB","preco":49.90,"quantidadeEmEstoque":10}` | 201, DTO e cabeçalho `Location` |
| `GET /api/produtos/{id}` | — | 200 e DTO |
| `PUT /api/produtos/{id}` | Mesmo formato de criação | 200 e DTO |
| `DELETE /api/produtos/{id}` | — | 204, produto inativado |
| `PUT /api/produtos/{id}/reativacao` | — | 204, produto reativado |
| `GET /api/clientes` ou `GET /api/clientes/{id}` | — | 200 e lista ou DTO |
| `POST /api/clientes` | `{"nome":"Ana","documento":"12345678900","email":"ana@example.com"}` | 201, DTO e `Location` |
| `PUT /api/clientes/{id}` | Mesmo formato de criação. `telefone` e `endereco` são opcionais | 200 e DTO |
| `DELETE /api/clientes/{id}` | — | 204, quando o cliente não possui pedidos |
| `GET /api/pedidos` ou `GET /api/pedidos/{id}` | — | 200 e lista ou DTO |
| `POST /api/pedidos` | `{"numero":1001,"clienteId":1,"itens":[{"produtoId":1,"quantidade":2}]}` | 201, DTO e `Location` |
| `PUT /api/pedidos/{id}` | `{"clienteId":1,"itens":[{"produtoId":1,"quantidade":1}]}` | 200, atualiza o rascunho e a composição de itens |
| `DELETE /api/pedidos/{id}` | — | 204, apenas em rascunho |
| `POST /api/pedidos/{id}/finalizacao` | — | 200, pedido finalizado e estoque atualizado |
| `POST /api/pedidos/{id}/pagamentos` | `{"tipo":"PIX"}` | 200, pedido pago e comprovante |

A lista de itens pode estar vazia enquanto o pedido é um rascunho. O número do pedido é imutável. Um item reaproveitado na atualização mantém o preço original. Os valores de pagamento disponíveis são `PIX`, `BOLETO`, `CARTAO_CREDITO` e `DINHEIRO`. O processamento é simulado.

## Respostas de erro

| Status | Exemplo |
|---|---|
| 400 | JSON incorreto, preço negativo ou identificador inválido |
| 404 | Produto ativo, cliente ou pedido não localizado |
| 409 | Cadastro duplicado, estoque insuficiente, pagamento recusado ou pedido já pago |
| 503 | Falha de acesso ao banco |
| 500 | Falha inesperada |

Exemplo de formato:

```json
{
  "status": 400,
  "mensagem": "Revise os campos enviados.",
  "caminho": "/api/produtos",
  "campos": [{"campo": "preco", "mensagem": "deve ser maior que 0"}]
}
```

O campo `campos` pode vir vazio. Nenhuma resposta de erro inclui stack trace.
