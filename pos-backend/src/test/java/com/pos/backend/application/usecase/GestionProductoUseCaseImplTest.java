package com.pos.backend.application.usecase;

import com.pos.backend.application.exception.ProductoNoEncontradoException;
import com.pos.backend.application.exception.SkuDuplicadoException;
import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.SKU;
import com.pos.backend.domain.port.in.Page;
import com.pos.backend.domain.port.out.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para GestionProductoUseCaseImpl.
 */
@ExtendWith(MockitoExtension.class)
class GestionProductoUseCaseImplTest {

    @Mock
    private ProductoRepository productoRepository;

    private GestionProductoUseCaseImpl gestionProductoUseCase;

    private Producto productoTest;

    @BeforeEach
    void setUp() {
        gestionProductoUseCase = new GestionProductoUseCaseImpl(productoRepository);
        
        productoTest = new Producto(
                SKU.de("PROD-001"),
                "Producto Test",
                "Descripción test",
                Dinero.de("100.00"),
                Cantidad.de(10)
        );
    }

    @Test
    @DisplayName("Debe listar productos con paginación")
    void debeListarProductosConPaginacion() {
        // Given
        Page<Producto> mockPage = new Page<>() {
            @Override
            public List<Producto> getContent() {
                return List.of(productoTest);
            }

            @Override
            public int getPageNumber() {
                return 0;
            }

            @Override
            public int getPageSize() {
                return 20;
            }

            @Override
            public long getTotalElements() {
                return 1;
            }

            @Override
            public int getTotalPages() {
                return 1;
            }
        };
        when(productoRepository.findAll(0, 20)).thenReturn(mockPage);

        // When
        Page<Producto> result = gestionProductoUseCase.listarProductos(0, 20);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(productoRepository).findAll(0, 20);
    }

    @Test
    @DisplayName("Debe lanzar excepción si página es negativa")
    void debeLanzarExcepcionSiPaginaEsNegativa() {
        assertThrows(IllegalArgumentException.class, () ->
                gestionProductoUseCase.listarProductos(-1, 20)
        );
    }

    @Test
    @DisplayName("Debe lanzar excepción si tamaño es cero o negativo")
    void debeLanzarExcepcionSiTamanoEsCeroONegativo() {
        assertThrows(IllegalArgumentException.class, () ->
                gestionProductoUseCase.listarProductos(0, 0)
        );
        assertThrows(IllegalArgumentException.class, () ->
                gestionProductoUseCase.listarProductos(0, -1)
        );
    }

    @Test
    @DisplayName("Debe obtener producto por SKU")
    void debeObtenerProductoPorSku() {
        // Given
        when(productoRepository.findBySku(any(SKU.class))).thenReturn(Optional.of(productoTest));

        // When
        Producto result = gestionProductoUseCase.obtenerProducto(SKU.de("PROD-001"));

        // Then
        assertNotNull(result);
        assertEquals("PROD-001", result.getSku().getValor());
        verify(productoRepository).findBySku(any(SKU.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si producto no existe")
    void debeLanzarExcepcionSiProductoNoExiste() {
        // Given
        when(productoRepository.findBySku(any(SKU.class))).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductoNoEncontradoException.class, () ->
                gestionProductoUseCase.obtenerProducto(SKU.de("PROD-999"))
        );
    }

    @Test
    @DisplayName("Debe crear producto exitosamente")
    void debeCrearProductoExitosamente() {
        // Given
        when(productoRepository.existsBySku(any(SKU.class))).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenReturn(productoTest);

        // When
        Producto result = gestionProductoUseCase.crearProducto(productoTest);

        // Then
        assertNotNull(result);
        verify(productoRepository).existsBySku(any(SKU.class));
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si SKU ya existe")
    void debeLanzarExcepcionSiSkuYaExiste() {
        // Given
        when(productoRepository.existsBySku(any(SKU.class))).thenReturn(true);

        // When & Then
        assertThrows(SkuDuplicadoException.class, () ->
                gestionProductoUseCase.crearProducto(productoTest)
        );
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("Debe actualizar producto exitosamente")
    void debeActualizarProductoExitosamente() {
        // Given
        Producto productoActualizado = new Producto(
                SKU.de("PROD-001"),
                "Producto Actualizado",
                "Nueva descripción",
                Dinero.de("150.00"),
                Cantidad.de(20)
        );
        
        when(productoRepository.findBySku(any(SKU.class))).thenReturn(Optional.of(productoTest));
        when(productoRepository.update(any(Producto.class))).thenReturn(productoTest);

        // When
        Producto result = gestionProductoUseCase.actualizarProducto(
                SKU.de("PROD-001"),
                productoActualizado
        );

        // Then
        assertNotNull(result);
        verify(productoRepository).findBySku(any(SKU.class));
        verify(productoRepository).update(any(Producto.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción al actualizar producto inexistente")
    void debeLanzarExcepcionAlActualizarProductoInexistente() {
        // Given
        when(productoRepository.findBySku(any(SKU.class))).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ProductoNoEncontradoException.class, () ->
                gestionProductoUseCase.actualizarProducto(SKU.de("PROD-999"), productoTest)
        );
        verify(productoRepository, never()).update(any(Producto.class));
    }
}
