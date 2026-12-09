package com.senai.ecommerce.api;

import com.senai.ecommerce.servico.CadastroClienteServico;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    private final CadastroClienteServico servico;

    public ClienteController(CadastroClienteServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ClienteDto.Saida> listar() {
        return servico.listar();
    }

    @GetMapping("/{id}")
    public ClienteDto.Saida buscar(@PathVariable @Positive long id) {
        return servico.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ClienteDto.Saida> cadastrar(@Valid @RequestBody ClienteDto.Entrada entrada) {
        ClienteDto.Saida criado = servico.cadastrar(entrada);
        return ResponseEntity.created(java.net.URI.create("/api/clientes/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public ClienteDto.Saida atualizar(@PathVariable @Positive long id,
                                      @Valid @RequestBody ClienteDto.Entrada entrada) {
        return servico.atualizar(id, entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive long id) {
        servico.excluir(id);
    }
}
