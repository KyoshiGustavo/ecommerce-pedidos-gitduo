package com.senai.ecommerce.repositorio.jpa;

import com.senai.ecommerce.modelo.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PedidoJpa extends JpaRepository<Pedido, Long> {
    @EntityGraph(attributePaths = {"cliente", "itens", "itens.produto"})
    List<Pedido> findAllByOrderById();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> bloquear(@Param("id") Long id);

    boolean existsByClienteId(Long clienteId);
}
