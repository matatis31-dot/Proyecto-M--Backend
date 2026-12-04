package com.betancourt.backend.repository;

import com.betancourt.backend.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    List<Servicio> findByTrabajadorIgnoreCase(String trabajador);
}