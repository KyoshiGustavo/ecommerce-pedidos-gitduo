package com.senai.ecommerce.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiPedidosIT {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    @Test
    @DisplayName("Expõe CRUD, códigos HTTP, baixa de estoque e histórico protegido")
    void contrato() throws Exception {
        String tag = UUID.randomUUID().toString();
        String catalogo = "/api/produtos";
        var dados = Map.of("nome", tag, "preco", 50, "quantidadeEmEstoque", 4);
        long produto = criar(catalogo, dados);
        enviar(catalogo, dados).andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
        long cliente = criar("/api/clientes", Map.of("nome", "Ana", "documento", tag.substring(0, 8),
            "email", tag + "@example.com"));
        var item = Map.of("produtoId", produto, "quantidade", 2);
        long pedido = criar("/api/pedidos", Map.of("numero", 24001, "clienteId", cliente, "itens", new Object[]{item}));

        mvc.perform(put("/api/pedidos/{id}", pedido).contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(Map.of("clienteId", cliente, "itens", new Object[]{item}))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(100));

        enviar("/api/pedidos/" + pedido + "/pagamentos", Map.of("tipo", "PIX"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("PAGO"));
        mvc.perform(get(catalogo + "/{id}", produto)).andExpect(jsonPath("$.quantidadeEmEstoque").value(2));

        mvc.perform(delete("/api/clientes/{id}", cliente)).andExpect(status().isConflict());
        mvc.perform(delete("/api/pedidos/{id}", pedido)).andExpect(status().isConflict());
        mvc.perform(delete(catalogo + "/{id}", produto)).andExpect(status().isNoContent());
        mvc.perform(get(catalogo + "/{id}", produto)).andExpect(status().isNotFound());
        mvc.perform(get("/api/pedidos/{id}", pedido)).andExpect(jsonPath("$.itens[0].precoPraticado").value(50));
    }

    @Test
    @DisplayName("Devolve 400 e identifica os campos inválidos")
    void validacao() throws Exception {
        enviar("/api/produtos", Map.of("nome", "", "preco", -1, "quantidadeEmEstoque", -1))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.length()").value(3));
        mvc.perform(get("/api/produtos/0")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("O cadastro usado pela loja permite editar e remover um cliente sem pedidos")
    void manutencaoCliente() throws Exception {
        String base = "/api/clientes";
        var dados = Map.of("nome", "Maria", "documento", "cli-atualizacao", "email", "maria@example.com");
        long id = criar(base, dados);
        String url = base + "/" + id;
        var editado = Map.of("nome", "Maria Silva", "documento", "cli-atualizacao", "email", "ms@example.com");
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(editado)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Maria Silva"));
        mvc.perform(get(url)).andExpect(jsonPath("$.email").value("ms@example.com"));
        mvc.perform(get(base)).andExpect(jsonPath("$[*].id", org.hamcrest.Matchers.hasItem((int) id)));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("O catálogo reflete o novo estoque, a inativação e a reativação")
    void manutencaoProduto() throws Exception {
        String base = "/api/produtos";
        long id = criar(base, Map.of("nome", "Mesa de teste", "preco", 120, "quantidadeEmEstoque", 2));
        String url = base + "/" + id;
        var editado = Map.of("nome", "Mesa de teste", "preco", 145, "quantidadeEmEstoque", 3);
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(editado)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.preco").value(145));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
        mvc.perform(put(url + "/reativacao")).andExpect(status().isNoContent());
        mvc.perform(get(base)).andExpect(jsonPath("$[*].id", org.hamcrest.Matchers.hasItem((int) id)));
        mvc.perform(get(url)).andExpect(jsonPath("$.quantidadeEmEstoque").value(3));
    }

    @Test
    @DisplayName("O histórico lista o rascunho e permite excluir antes da baixa")
    void cancelarRascunho() throws Exception {
        long cliente = criar("/api/clientes", Map.of("nome", "Leo", "documento", "rascunho", "email", "leo@example.org"));
        String base = "/api/pedidos";
        long id = criar(base, Map.of("numero", 24002, "clienteId", cliente, "itens", java.util.List.of()));
        mvc.perform(get(base)).andExpect(jsonPath("$[*].id", org.hamcrest.Matchers.hasItem((int) id)));
        mvc.perform(delete(base + "/" + id)).andExpect(status().isNoContent());
        mvc.perform(get(base + "/" + id)).andExpect(status().isNotFound());
    }

    private long criar(String url, Object corpo) throws Exception {
        var resposta = enviar(url, corpo).andExpect(status().isCreated()).andExpect(header().exists("Location"))
            .andReturn().getResponse();
        return json.readTree(resposta.getContentAsString()).get("id").asLong();
    }

    private ResultActions enviar(String url, Object corpo) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(corpo)));
    }
}
