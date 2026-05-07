package com.pos.backend.infrastructure.adapter.out.persistence;

import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.port.out.VentaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adaptador que implementa VentaRepository usando Spring Data JPA.
 */
@Repository
public class VentaRepositoryAdapter implements VentaRepository {
    
    private final VentaJpaRepository jpaRepository;
    private final VentaMapper mapper;

    public VentaRepositoryAdapter(VentaJpaRepository jpaRepository, VentaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Venta> findById(String id) {
        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    public Venta save(Venta venta) {
        VentaEntity entity = mapper.toEntity(venta);
        VentaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Venta update(Venta venta) {
        VentaEntity entity = mapper.toEntity(venta);
        VentaEntity updated = jpaRepository.save(entity);
        return mapper.toDomain(updated);
    }
}
