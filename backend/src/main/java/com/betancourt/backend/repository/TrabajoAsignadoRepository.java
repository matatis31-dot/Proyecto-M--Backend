package com.betancourt.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.betancourt.backend.model.TrabajoAsignado;

@Repository
public interface TrabajoAsignadoRepository extends JpaRepository<TrabajoAsignado, Long> {

    List<TrabajoAsignado> findAllByOrderByFechaAsc();

    List<TrabajoAsignado> findAllByTrabajador_EmailOrderByFechaAsc(String email);
}
