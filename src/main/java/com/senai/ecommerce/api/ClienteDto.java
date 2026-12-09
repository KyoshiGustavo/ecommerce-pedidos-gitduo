package com.senai.ecommerce.api;

import com.senai.ecommerce.modelo.Cliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class ClienteDto {
    private ClienteDto() {}

    public record Entrada(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 32) String documento,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 40) String telefone,
        @Size(max = 255) String endereco
    ) {}

    public record Saida(Long id, String nome, String documento, String email, String telefone, String endereco) {
        public static Saida de(Cliente cliente) {
            return new Saida(cliente.getId(), cliente.getNome(), cliente.getDocumento(), cliente.getEmail(),
                cliente.getTelefone(), cliente.getEndereco());
        }
    }
}
