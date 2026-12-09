package com.senai.ecommerce.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Cliente extends Pessoa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 40)
    private String telefone;

    @Column(length = 255)
    private String endereco;

    protected Cliente() {}

    public Cliente(String nome, String documento, String email) {
        this(null, nome, documento, email);
    }

    public Cliente(Long id, String nome, String documento, String email) {
        super(nome, documento);
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id do cliente deve ser positivo.");
        }
        this.id = id;
        setEmail(email);
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getEndereco() { return endereco; }

    public void setEmail(String email) {
        this.email = validarEmail(email);
    }

    public static String validarEmail(String email) {
        if (email == null || email.trim().length() > 254 || !email.trim().matches("[^@\\s]+@[^@\\s]+")) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        return email.trim();
    }

    public void atualizarContato(String email, String telefone, String endereco) {
        if ((telefone != null && telefone.length() > 40) || (endereco != null && endereco.length() > 255)) {
            throw new IllegalArgumentException("Revise o tamanho do telefone ou do endereço.");
        }
        setEmail(email);
        this.telefone = telefone;
        this.endereco = endereco;
    }

    @Override
    public String getIdentificacao() {
        return getNome() + " (CPF/CNPJ: " + getDocumento() + ")";
    }

    @Override
    public String toString() {
        return "Cliente: " + getIdentificacao() + " | Email: " + email;
    }
}
