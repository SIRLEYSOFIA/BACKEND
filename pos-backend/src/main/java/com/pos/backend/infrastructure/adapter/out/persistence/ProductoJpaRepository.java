package com.pos.backend.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio Spring Data JPA para ProductoEntity.
 */
@Repository
public interface ProductoJpaRepository extends JpaRepository<ProductoEntity, String> {
    Optional<ProductoEntity> findBySku(String sku);
    boolean existsBySku(String sku);
}
