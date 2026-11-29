package com.betancourt.backend.repository;

import com.betancourt.backend.model.ProFactura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProFacturaRepository extends JpaRepository<ProFactura, Long> {
}