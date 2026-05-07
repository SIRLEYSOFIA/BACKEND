package com.pos.backend.infrastructure.adapter.out.persistence;

import com.pos.backend.domain.model.Pago;
import com.pos.backend.domain.port.out.PagoRepository;
import org.springframework.stereotype.Repository;

/**
 * Adaptador que implementa PagoRepository usando Spring Data JPA.
 */
@Repository
public class PagoRepositoryAdapter implements PagoRepository {
    
    private final PagoJpaRepository jpaRepository;
    private final PagoMapper mapper;

    public PagoRepositoryAdapter(PagoJpaRepository jpaRepository, PagoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Pago save(Pago pago) {
        PagoEntity entity = mapper.toEntity(pago);
        PagoEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
