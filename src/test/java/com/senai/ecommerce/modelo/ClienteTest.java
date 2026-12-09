package com.senai.ecommerce.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {
    private Cliente cliente;

    @BeforeEach
    void preparar() {
        cliente = new Cliente("Ana", "123", "ana@example.com");
    }

    @Test @DisplayName("Identifica o comprador pelo nome e documento")
    void identificar() {
        assertTrue(cliente.getIdentificacao().contains("Ana"));
        assertTrue(cliente.getIdentificacao().contains("123"));
    }

    @Test @DisplayName("Remove espaços do novo e-mail")
    void atualizarEmail() {
        cliente.setEmail(" novo@example.com ");
        assertEquals("novo@example.com", cliente.getEmail());
    }

    @Test @DisplayName("Atualiza telefone e endereço")
    void atualizarContato() {
        cliente.atualizarContato("ana@example.com", "16999999999", "Rua Um, 23");
        assertEquals("16999999999", cliente.getTelefone());
        assertEquals("Rua Um, 23", cliente.getEndereco());
    }

    @Test @DisplayName("Recusa dados essenciais ausentes ou inválidos")
    void recusar() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente(" ", "123", "ana@example.com"));
        assertThrows(IllegalArgumentException.class, () -> cliente.setDocumento(null));
        assertThrows(IllegalArgumentException.class, () -> cliente.setEmail("invalido"));
    }
}
