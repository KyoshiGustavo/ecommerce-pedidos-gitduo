package com.senai.ecommerce.servico;

import com.senai.ecommerce.api.ProdutoDto;
import com.senai.ecommerce.excecao.RecursoNaoEncontradoException;
import com.senai.ecommerce.modelo.Produto;
import com.senai.ecommerce.repositorio.jpa.ProdutoJpa;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogoServico {
    private final ProdutoJpa produtos;

    public CatalogoServico(ProdutoJpa produtos) {
        this.produtos = produtos;
    }

    public List<ProdutoDto.Saida> listar() {
        return produtos.findAllByAtivoTrueOrderById().stream().map(ProdutoDto.Saida::de).toList();
    }

    public ProdutoDto.Saida buscar(long id) {
        return ProdutoDto.Saida.de(produtos.findByIdAndAtivoTrue(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id)));
    }

    @Transactional
    public ProdutoDto.Saida cadastrar(ProdutoDto.Entrada entrada) {
        Produto produto = new Produto(entrada.nome(), entrada.preco(), entrada.quantidadeEmEstoque());
        atualizarDados(produto, entrada);
        return ProdutoDto.Saida.de(produtos.saveAndFlush(produto));
    }

    @Transactional
    public ProdutoDto.Saida atualizar(long id, ProdutoDto.Entrada entrada) {
        Produto produto = bloquear(id);
        atualizarDados(produto, entrada);
        return ProdutoDto.Saida.de(produto);
    }

    @Transactional
    public void inativar(long id) {
        bloquear(id).inativar();
    }

    @Transactional
    public void reativar(long id) {
        produtos.bloquear(id).orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id)).reativar();
    }

    private Produto bloquear(long id) {
        return produtos.bloquear(id).filter(Produto::isAtivo)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    private void atualizarDados(Produto produto, ProdutoDto.Entrada entrada) {
        produto.atualizar(entrada.nome(), entrada.descricao(), entrada.preco(), entrada.quantidadeEmEstoque());
    }
}
