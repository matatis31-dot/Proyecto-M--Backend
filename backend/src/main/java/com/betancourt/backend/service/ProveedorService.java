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
        Proveedor proveedor = new Proveedor();
        validarNombreUnico(dto.nombreEmpresa().trim(), null);
        validarNitUnico(normalizarNit(dto.nit()), null);
        aplicarDatos(proveedor, dto);
        return toResponse(proveedorRepository.save(proveedor));
    }

    public ProveedorResponseDTO actualizar(Long id, ProveedorRequestDTO dto) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proveedor no encontrado: " + id));
        validarNombreUnico(dto.nombreEmpresa().trim(), id);
        validarNitUnico(normalizarNit(dto.nit()), id);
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
        proveedor.setNit(normalizarNit(dto.nit()));
        proveedor.setNombre(dto.nombreEmpresa().trim());
        proveedor.setTelefono(dto.telefonoContacto());
        proveedor.setCorreo(dto.correoContacto());
        proveedor.setDireccion(dto.direccion());
        if (dto.estado() != null) {
            proveedor.setEstado(dto.estado());
        }
    }

    private void validarNombreUnico(String nombre, Long idProveedor) {
        boolean existe = idProveedor == null
                ? proveedorRepository.existsByNombreIgnoreCase(nombre)
                : proveedorRepository.existsByNombreIgnoreCaseAndIdNot(nombre, idProveedor);
        if (existe) {
            throw new BusinessRuleException("Ya existe un proveedor con ese nombre");
        }
    }

    private void validarNitUnico(String nit, Long idProveedor) {
        if (nit == null) {
            return;
        }
        proveedorRepository.findByNit(nit)
                .filter(proveedor -> !proveedor.getId().equals(idProveedor))
                .ifPresent(proveedor -> {
                    throw new BusinessRuleException("Ya existe un proveedor con ese NIT");
                });
    }

    private String normalizarNit(String nit) {
        if (nit == null || nit.isBlank()) {
            throw new BusinessRuleException("El NIT es obligatorio");
        }
        return nit.trim();
    }

    private ProveedorResponseDTO toResponse(Proveedor proveedor) {
        Integer idProveedor = proveedor.getId() == null ? null : Math.toIntExact(proveedor.getId());
        return new ProveedorResponseDTO(
                idProveedor,
                proveedor.getNit(),
                proveedor.getNombre(),
                proveedor.getTelefono(),
                proveedor.getCorreo(),
                null,
                proveedor.getDireccion(),
                proveedor.getEstado()
        );
    }
}