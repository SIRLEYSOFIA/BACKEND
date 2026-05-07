package com.pos.backend.infrastructure.adapter.out.persistence;

import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.SKU;
import com.pos.backend.domain.port.in.Page;
import com.pos.backend.domain.port.out.ProductoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Adaptador que implementa ProductoRepository usando Spring Data JPA.
 */
@Repository
public class ProductoRepositoryAdapter implements ProductoRepository {
    
    private final ProductoJpaRepository jpaRepository;
    private final ProductoMapper mapper;

    public ProductoRepositoryAdapter(ProductoJpaRepository jpaRepository, ProductoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Producto> findBySku(SKU sku) {
        return jpaRepository.findBySku(sku.getValor())
            .map(mapper::toDomain);
    }

    @Override
    public boolean existsBySku(SKU sku) {
        return jpaRepository.existsBySku(sku.getValor());
    }

    @Override
    public Page<Producto> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        org.springframework.data.domain.Page<ProductoEntity> pageEntity = jpaRepository.findAll(pageable);
        
        return new Page<Producto>() {
            @Override
            public java.util.List<Producto> getContent() {
                return pageEntity.getContent().stream()
                    .map(mapper::toDomain)
                    .toList();
            }

            @Override
            public int getPageNumber() {
                return pageEntity.getNumber();
            }

            @Override
            public int getPageSize() {
                return pageEntity.getSize();
            }

            @Override
            public long getTotalElements() {
                return pageEntity.getTotalElements();
            }

            @Override
            public int getTotalPages() {
                return pageEntity.getTotalPages();
            }
        };
    }

    @Override
    public Producto save(Producto producto) {
        ProductoEntity entity = mapper.toEntity(producto);
        ProductoEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Producto update(Producto producto) {
        ProductoEntity entity = mapper.toEntity(producto);
        ProductoEntity updated = jpaRepository.save(entity);
        return mapper.toDomain(updated);
    }

    @Override
    public Optional<Producto> findById(String id) {
        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }
}
