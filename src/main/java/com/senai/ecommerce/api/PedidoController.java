package com.senai.ecommerce.api;

import com.senai.ecommerce.servico.PedidoServico;
import com.senai.ecommerce.excecao.ECommerceException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoServico servico;

    public PedidoController(PedidoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<PedidoDto.Saida> listar() {
        return servico.listar();
    }

    @GetMapping("/{id}")
    public PedidoDto.Saida buscar(@PathVariable @Positive long id) {
        return servico.buscar(id);
    }

    @PostMapping
    public ResponseEntity<PedidoDto.Saida> cadastrar(@Valid @RequestBody PedidoDto.Entrada entrada) {
        PedidoDto.Saida criado = servico.cadastrar(entrada);
        return ResponseEntity.created(java.net.URI.create("/api/pedidos/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public PedidoDto.Saida atualizar(@PathVariable @Positive long id,
                                      @Valid @RequestBody PedidoDto.Atualizacao entrada) {
        return servico.atualizar(id, entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive long id) {
        servico.excluir(id);
    }

    @PostMapping("/{id}/finalizacao")
    public PedidoDto.Saida finalizar(@PathVariable @Positive long id) throws ECommerceException {
        return servico.finalizar(id);
    }

    @PostMapping("/{id}/pagamentos")
    public PedidoDto.Saida pagar(@PathVariable @Positive long id,
                                  @Valid @RequestBody PedidoDto.Pagamento pagamento) throws ECommerceException {
        return servico.pagar(id, pagamento.tipo().criarProcessador());
    }
}
