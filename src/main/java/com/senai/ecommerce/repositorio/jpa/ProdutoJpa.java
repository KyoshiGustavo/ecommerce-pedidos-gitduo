package com.senai.ecommerce.repositorio.jpa;

import com.senai.ecommerce.modelo.Produto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProdutoJpa extends JpaRepository<Produto, Long> {
    List<Produto> findAllByAtivoTrueOrderById();
    Optional<Produto> findByIdAndAtivoTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> bloquear(@Param("id") Long id);
}
