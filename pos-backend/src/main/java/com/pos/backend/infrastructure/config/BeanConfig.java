package com.pos.backend.infrastructure.config;

import com.pos.backend.application.usecase.GestionProductoUseCaseImpl;
import com.pos.backend.application.usecase.GestionVentaUseCaseImpl;
import com.pos.backend.application.usecase.ProcesarPagoUseCaseImpl;
import com.pos.backend.domain.port.in.GestionProductoUseCase;
import com.pos.backend.domain.port.in.GestionVentaUseCase;
import com.pos.backend.domain.port.in.ProcesarPagoUseCase;
import com.pos.backend.domain.port.out.PagoRepository;
import com.pos.backend.domain.port.out.ProductoRepository;
import com.pos.backend.domain.port.out.VentaRepository;
import com.pos.backend.domain.service.CalculadorTotalesService;
import com.pos.backend.domain.service.GestorEstadoVentaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de beans de la aplicación.
 * Define los casos de uso y servicios de dominio.
 */
@Configuration
public class BeanConfig {

    @Bean
    public GestorEstadoVentaService gestorEstadoVentaService() {
        return new GestorEstadoVentaService();
    }

    @Bean
    public GestionProductoUseCase gestionProductoUseCase(ProductoRepository productoRepository) {
        return new GestionProductoUseCaseImpl(productoRepository);
    }

    @Bean
    public GestionVentaUseCase gestionVentaUseCase(
            VentaRepository ventaRepository,
            ProductoRepository productoRepository,
            CalculadorTotalesService calculadorTotales,
            GestorEstadoVentaService gestorEstado) {
        return new GestionVentaUseCaseImpl(
                ventaRepository,
                productoRepository,
                calculadorTotales,
                gestorEstado
        );
    }

    @Bean
    public ProcesarPagoUseCase procesarPagoUseCase(
            VentaRepository ventaRepository,
            PagoRepository pagoRepository,
            ProductoRepository productoRepository) {
        return new ProcesarPagoUseCaseImpl(
                ventaRepository,
                pagoRepository,
                productoRepository
        );
    }
}
