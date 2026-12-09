package com.senai.ecommerce.servico;

import com.senai.ecommerce.api.ClienteDto;
import com.senai.ecommerce.excecao.RecursoNaoEncontradoException;
import com.senai.ecommerce.modelo.Cliente;
import com.senai.ecommerce.repositorio.jpa.ClienteJpa;
import com.senai.ecommerce.repositorio.jpa.PedidoJpa;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CadastroClienteServico {
    private final ClienteJpa clientes;
    private final PedidoJpa pedidos;

    public CadastroClienteServico(ClienteJpa clientes, PedidoJpa pedidos) {
        this.clientes = clientes;
        this.pedidos = pedidos;
    }

    public List<ClienteDto.Saida> listar() {
        return clientes.findAll(Sort.by("id")).stream().map(ClienteDto.Saida::de).toList();
    }

    public ClienteDto.Saida buscar(long id) {
        return ClienteDto.Saida.de(exigir(id));
    }

    @Transactional
    public ClienteDto.Saida cadastrar(ClienteDto.Entrada entrada) {
        Cliente cliente = new Cliente(entrada.nome(), entrada.documento(), entrada.email());
        cliente.atualizarContato(entrada.email(), entrada.telefone(), entrada.endereco());
        return ClienteDto.Saida.de(clientes.saveAndFlush(cliente));
    }

    @Transactional
    public ClienteDto.Saida atualizar(long id, ClienteDto.Entrada entrada) {
        Cliente cliente = exigir(id);
        cliente.setNome(entrada.nome());
        cliente.setDocumento(entrada.documento());
        cliente.atualizarContato(entrada.email(), entrada.telefone(), entrada.endereco());
        return ClienteDto.Saida.de(cliente);
    }

    @Transactional
    public void excluir(long id) {
        Cliente cliente = exigir(id);
        if (pedidos.existsByClienteId(id)) {
            throw new IllegalStateException("O cliente possui pedidos e deve ser preservado no histórico.");
        }
        clientes.delete(cliente);
    }

    private Cliente exigir(long id) {
        return clientes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }
}
