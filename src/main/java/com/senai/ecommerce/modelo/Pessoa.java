package com.senai.ecommerce.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Pessoa {
    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 32)
    private String documento;

    protected Pessoa() {}

    public Pessoa(String nome, String documento) {
        setNome(nome);
        setDocumento(documento);
    }

    public String getNome() { return nome; }
    public String getDocumento() { return documento; }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank() || nome.trim().length() > 150) {
            throw new IllegalArgumentException("Informe um nome com até 150 caracteres.");
        }
        this.nome = nome.trim();
    }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank() || documento.trim().length() > 32) {
            throw new IllegalArgumentException("Informe um documento com até 32 caracteres.");
        }
        this.documento = documento.trim();
    }

    public abstract String getIdentificacao();
}
