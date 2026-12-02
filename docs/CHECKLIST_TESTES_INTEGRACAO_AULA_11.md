# Checklist de testes de integração — Aula 11

| Campo | Informação |
| --- | --- |
| Equipe | Gustavo Kyoshi e João Miranda |
| Fluxos | Cadastro, pedido, pagamento e estoque |
| Pull request | Pendente de abertura |

- [x] Mockito em escopo de teste e JaCoCo com `prepare-agent` e `report`.
- [x] `target/` ignorado pelo Git e testes novos identificados pelo sufixo `IT`.
- [x] Fluxo completo de cadastro até Pix, pagamento recusado, pedido vazio e estoque insuficiente.
- [x] `assertAll`, verificação do valor cobrado e `verify(..., never())`.
- [x] Em cenários de erro, verificação do estado do pedido, do comprovante e do estoque conforme o fluxo.
- [x] Um banco H2 isolado por teste e um dublê da fronteira de pagamento, com justificativa documentada.
- [x] Medição histórica, medição antes da atualização, medição final e análise de linhas e ramos por pacote e classe.
- [x] Meta de 70% de linhas atingida.
- [x] Suíte repetida com 25 testes aprovados, sem falhas ou testes pulados, via JUnit Console.
- [ ] Confirmar `mvn clean test` e a saída em `target/site/jacoco/index.html` em ambiente com acesso às dependências.
- [ ] Fazer commits, push e abrir o pull request para revisão da dupla.

**Cobertura** — 64,75% → 73,37% em linhas. Ramos finais: 52,24%.

**Regra confirmada** — O estoque persistido baixa na finalização. Ao recusar cobrança, o pedido continua FINALIZADO e sem comprovante. Se falta estoque durante a finalização, o rascunho continua ABERTO e o banco reverte baixas anteriores da mesma transação.

**Primeira execução** — O acesso à conexão e o mecanismo de criação do dublê precisaram de ajuste para executar no ambiente. A regra de negócio já estava implementada no CRUD.

**Ponto de atenção** — A recuperação quando a própria infraestrutura impede o rollback ainda precisa de teste específico. Consulte o relatório de cobertura para as demais lacunas.
