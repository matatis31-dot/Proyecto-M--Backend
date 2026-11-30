package com.betancourt.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.betancourt.backend.dto.proveedor.ProveedorRequestDTO;
import com.betancourt.backend.dto.proveedor.ProveedorResponseDTO;
import com.betancourt.backend.exception.BusinessRuleException;
import com.betancourt.backend.model.Proveedor;
import com.betancourt.backend.repository.ProveedorRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    public ProveedorService(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    public List<ProveedorResponseDTO> listarTodos() {
        return proveedorRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public ProveedorResponseDTO obtenerPorId(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor no encontrado: " + id));
        return toResponse(proveedor);
    }

    public ProveedorResponseDTO crear(ProveedorRequestDTO dto) {
        String nit = dto.nit().trim();

        // Antes se comparaba el NIT contra el NOMBRE de la empresa y el NIT nunca se guardaba (columna obligatoria)
        if (proveedorRepository.existsByNit(nit)) {
            throw new BusinessRuleException("Ya existe un proveedor con el NIT " + nit + ".");
        }

        Proveedor proveedor = new Proveedor();
        aplicarDatos(proveedor, dto);
        return toResponse(proveedorRepository.save(proveedor));
    }

    public ProveedorResponseDTO actualizar(Long id, ProveedorRequestDTO dto) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor no encontrado: " + id));

        String nit = dto.nit().trim();
        if (!nit.equals(proveedor.getNit()) && proveedorRepository.existsByNit(nit)) {
            throw new BusinessRuleException("Ya existe otro proveedor con el NIT " + nit + ".");
        }

        aplicarDatos(proveedor, dto);
        return toResponse(proveedorRepository.save(proveedor));
    }

    public void eliminar(Long id) {
        if (!proveedorRepository.existsById(id)) {
            throw new EntityNotFoundException("Proveedor no encontrado: " + id);
        }
        proveedorRepository.deleteById(id);
    }

    private void aplicarDatos(Proveedor proveedor, ProveedorRequestDTO dto) {
        proveedor.setNit(dto.nit().trim());
        proveedor.setNombre(dto.nombre().trim());
        proveedor.setTelefono(dto.telefono());
        proveedor.setCorreo(dto.correo());
        proveedor.setCiudad(dto.ciudad());
        proveedor.setEstadoProveedor(dto.estado() == null || dto.estado().isBlank()
                ? Proveedor.ESTADO_ACTIVO
                : dto.estado());
    }

    private ProveedorResponseDTO toResponse(Proveedor proveedor) {
        return new ProveedorResponseDTO(
                proveedor.getId(),
                proveedor.getNit(),
                proveedor.getNombre(),
                proveedor.getTelefono(),
                proveedor.getCorreo(),
                proveedor.getCiudad(),
                proveedor.getEstadoProveedor()
        );
    }
}
