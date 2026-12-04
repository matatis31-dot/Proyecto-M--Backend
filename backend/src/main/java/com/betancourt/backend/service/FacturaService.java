package com.betancourt.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betancourt.backend.dto.facturas.FacturaRequestDTO;
import com.betancourt.backend.dto.facturas.FacturaResponseDTO;
import com.betancourt.backend.model.Factura;
import com.betancourt.backend.repository.FacturaRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class FacturaService {

    private static final BigDecimal TASA_IVA = new BigDecimal("0.19");

    private final FacturaRepository facturaRepository;

    public FacturaService(FacturaRepository facturaRepository) {
        this.facturaRepository = facturaRepository;
    }

    @Transactional(readOnly = true)
    public List<FacturaResponseDTO> listarTodas() {
        return facturaRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public FacturaResponseDTO crear(FacturaRequestDTO dto) {
        return toResponse(facturaRepository.save(aplicarDatos(new Factura(), dto)));
    }

    @Transactional
    public FacturaResponseDTO actualizar(Long id, FacturaRequestDTO dto) {
        Factura factura = facturaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Factura no encontrada: " + id));
        return toResponse(facturaRepository.save(aplicarDatos(factura, dto)));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!facturaRepository.existsById(id)) {
            throw new EntityNotFoundException("Factura no encontrada: " + id);
        }
        facturaRepository.deleteById(id);
    }

    private Factura aplicarDatos(Factura factura, FacturaRequestDTO dto) {
        BigDecimal subtotal = dto.subtotal().setScale(2, RoundingMode.HALF_UP);
        BigDecimal iva = subtotal.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);

        factura.setProveedor(dto.proveedor().trim());
        factura.setNumeroFactura(dto.numeroFactura().trim());
        factura.setFecha(dto.fecha());
        factura.setSubtotal(subtotal);
        factura.setIva(iva);
        factura.setTotal(subtotal.add(iva).setScale(2, RoundingMode.HALF_UP));
        factura.setFormaPago(dto.formaPago());
        factura.setEstado(dto.estado());
        return factura;
    }

    private FacturaResponseDTO toResponse(Factura factura) {
        return new FacturaResponseDTO(
                factura.getId(),
                factura.getProveedor(),
                factura.getNumeroFactura(),
                factura.getFecha(),
                factura.getSubtotal(),
                factura.getIva(),
                factura.getTotal(),
                factura.getFormaPago(),
                factura.getEstado()
        );
    }
}
