package com.senai.ecommerce.api;

import com.senai.ecommerce.servico.CatalogoServico;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {
    private final CatalogoServico servico;

    public ProdutoController(CatalogoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<ProdutoDto.Saida> listar() {
        return servico.listar();
    }

    @GetMapping("/{id}")
    public ProdutoDto.Saida buscar(@PathVariable @Positive long id) {
        return servico.buscar(id);
    }

    @PostMapping
    public ResponseEntity<ProdutoDto.Saida> cadastrar(@Valid @RequestBody ProdutoDto.Entrada entrada) {
        ProdutoDto.Saida criado = servico.cadastrar(entrada);
        return ResponseEntity.created(java.net.URI.create("/api/produtos/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public ProdutoDto.Saida atualizar(@PathVariable @Positive long id,
                                      @Valid @RequestBody ProdutoDto.Entrada entrada) {
        return servico.atualizar(id, entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable @Positive long id) {
        servico.inativar(id);
    }

    @PutMapping("/{id}/reativacao")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reativar(@PathVariable @Positive long id) {
        servico.reativar(id);
    }
}
