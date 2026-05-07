package com.pos.backend.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio Spring Data JPA para VentaEntity.
 */
@Repository
public interface VentaJpaRepository extends JpaRepository<VentaEntity, String> {
}
