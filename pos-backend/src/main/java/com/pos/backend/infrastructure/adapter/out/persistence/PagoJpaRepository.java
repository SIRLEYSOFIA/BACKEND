package com.pos.backend.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio Spring Data JPA para PagoEntity.
 */
@Repository
public interface PagoJpaRepository extends JpaRepository<PagoEntity, String> {
}
