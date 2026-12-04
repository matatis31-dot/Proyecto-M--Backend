package com.betancourt.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.betancourt.backend.model.CalificacionProveedor;

@Repository
public interface CalificacionProveedorRepository extends JpaRepository<CalificacionProveedor, Long> {
}
