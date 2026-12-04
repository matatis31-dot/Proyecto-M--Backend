package com.betancourt.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.betancourt.backend.model.Factura;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long> {
}
