package com.pos.backend.application.usecase;

import com.pos.backend.application.exception.EstadoVentaInvalidoException;
import com.pos.backend.application.exception.PagoInsuficienteException;
import com.pos.backend.application.exception.VentaNoEncontradaException;
import com.pos.backend.domain.model.ItemVenta;
import com.pos.backend.domain.model.Pago;
import com.pos.backend.domain.model.Producto;
import com.pos.backend.domain.model.Venta;
import com.pos.backend.domain.model.vo.Cantidad;
import com.pos.backend.domain.model.vo.Dinero;
import com.pos.backend.domain.model.vo.EstadoVenta;
import com.pos.backend.domain.model.vo.MetodoPago;
import com.pos.backend.domain.port.in.ProcesarPagoUseCase;
import com.pos.backend.domain.port.out.PagoRepository;
import com.pos.backend.domain.port.out.ProductoRepository;
import com.pos.backend.domain.port.out.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del caso de uso de procesamiento de pagos.
 */
@Service
@Transactional
public class ProcesarPagoUseCaseImpl implements ProcesarPagoUseCase {
    
    private final VentaRepository ventaRepository;
    private final PagoRepository pagoRepository;
    private final ProductoRepository productoRepository;

    public ProcesarPagoUseCaseImpl(VentaRepository ventaRepository,
                                  PagoRepository pagoRepository,
                                  ProductoRepository productoRepository) {
        this.ventaRepository = ventaRepository;
        this.pagoRepository = pagoRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public Pago registrarPago(String ventaId, MetodoPago metodoPago, Dinero monto) {
        Venta venta = ventaRepository.findById(ventaId)
            .orElseThrow(() -> new VentaNoEncontradaException(ventaId));

        if (!venta.getEstado().equals(EstadoVenta.CONFIRMADA)) {
            throw new EstadoVentaInvalidoException(venta.getEstado(), "pagar");
        }

        if (!monto.esMayorOIgualA(venta.getTotalFinal())) {
            throw new PagoInsuficienteException(venta.getTotalFinal(), monto);
        }

        // Calcular vuelto
        Dinero vuelto = monto.restar(venta.getTotalFinal());

        // Decrementar stock de todos los productos
        for (ItemVenta item : venta.getItems()) {
            Producto producto = productoRepository.findBySku(item.getSku())
                .orElseThrow(() -> new IllegalStateException(
                    String.format("Producto con SKU %s no encontrado", item.getSku())
                ));
            
            producto.decrementarStock(item.getCantidad());
            productoRepository.update(producto);
        }

        // Registrar pago
        Pago pago = new Pago(ventaId, metodoPago, monto, vuelto);
        pagoRepository.save(pago);

        // Cambiar estado de venta a PAGADA
        venta.pagar();
        ventaRepository.update(venta);

        return pago;
    }
}
