package com.betancourt.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.betancourt.backend.dto.ProveedorRequestDTO;
import com.betancourt.backend.dto.ProveedorResponseDTO;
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
        if (proveedorRepository.existsByNombreIgnoreCase(dto.nombreEmpresa().trim())) {
            throw new BusinessRuleException("Ya existe un proveedor con ese nombre");
        }

        Proveedor proveedor = new Proveedor();
        aplicarDatos(proveedor, dto);
        return toResponse(proveedorRepository.save(proveedor));
    }

    public ProveedorResponseDTO actualizar(Long id, ProveedorRequestDTO dto) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor no encontrado: " + id));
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
        if (dto.nit() != null && !dto.nit().isBlank()) {
            proveedor.setNit(dto.nit().trim());
        } else if (proveedor.getNit() == null || proveedor.getNit().isBlank()) {
            proveedor.setNit("N/A-" + System.currentTimeMillis());
        }
        proveedor.setNombre(dto.nombreEmpresa().trim());
        proveedor.setTelefono(dto.telefonoContacto());
        proveedor.setCorreo(dto.correoContacto());
        proveedor.setDireccion(dto.direccion());
        if (dto.estado() != null) {
            proveedor.setEstado(dto.estado());
        }
    }

    private ProveedorResponseDTO toResponse(Proveedor proveedor) {
        Integer idProveedor = proveedor.getId() == null ? null : Math.toIntExact(proveedor.getId());
        return new ProveedorResponseDTO(
                idProveedor,
                proveedor.getNombre(),
                proveedor.getTelefono(),
                proveedor.getCorreo(),
                null,
                proveedor.getDireccion(),
                proveedor.getEstado()
        );
    }
}