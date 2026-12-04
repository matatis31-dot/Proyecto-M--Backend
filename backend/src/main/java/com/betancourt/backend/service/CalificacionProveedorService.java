package com.betancourt.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betancourt.backend.dto.calificaciones.CalificacionRequestDTO;
import com.betancourt.backend.dto.calificaciones.CalificacionResponseDTO;
import com.betancourt.backend.model.CalificacionProveedor;
import com.betancourt.backend.repository.CalificacionProveedorRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class CalificacionProveedorService {

    private final CalificacionProveedorRepository calificacionRepository;

    public CalificacionProveedorService(CalificacionProveedorRepository calificacionRepository) {
        this.calificacionRepository = calificacionRepository;
    }

    @Transactional(readOnly = true)
    public List<CalificacionResponseDTO> listarTodas() {
        return calificacionRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CalificacionResponseDTO crear(CalificacionRequestDTO dto) {
        return toResponse(calificacionRepository.save(aplicarDatos(new CalificacionProveedor(), dto)));
    }

    @Transactional
    public CalificacionResponseDTO actualizar(Long id, CalificacionRequestDTO dto) {
        CalificacionProveedor calificacion = calificacionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Calificación no encontrada: " + id));
        return toResponse(calificacionRepository.save(aplicarDatos(calificacion, dto)));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!calificacionRepository.existsById(id)) {
            throw new EntityNotFoundException("Calificación no encontrada: " + id);
        }
        calificacionRepository.deleteById(id);
    }

    private CalificacionProveedor aplicarDatos(CalificacionProveedor calificacion, CalificacionRequestDTO dto) {
        BigDecimal promedio = BigDecimal.valueOf(
                dto.tiempo() + dto.calidad() + dto.cumplimiento() + dto.precio())
                .divide(BigDecimal.valueOf(4), 2, RoundingMode.HALF_UP);

        calificacion.setProveedor(dto.proveedor().trim());
        calificacion.setFecha(dto.fecha());
        calificacion.setTiempo(dto.tiempo());
        calificacion.setCalidad(dto.calidad());
        calificacion.setCumplimiento(dto.cumplimiento());
        calificacion.setPrecio(dto.precio());
        calificacion.setPromedio(promedio);
        return calificacion;
    }

    private CalificacionResponseDTO toResponse(CalificacionProveedor calificacion) {
        return new CalificacionResponseDTO(
                calificacion.getId(),
                calificacion.getProveedor(),
                calificacion.getFecha(),
                calificacion.getTiempo(),
                calificacion.getCalidad(),
                calificacion.getCumplimiento(),
                calificacion.getPrecio(),
                calificacion.getPromedio()
        );
    }
}
