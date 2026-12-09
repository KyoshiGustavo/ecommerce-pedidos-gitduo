package com.senai.ecommerce.repositorio.jpa;

import com.senai.ecommerce.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteJpa extends JpaRepository<Cliente, Long> {
}
