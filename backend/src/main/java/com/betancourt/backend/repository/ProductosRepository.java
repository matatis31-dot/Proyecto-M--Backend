package com.betancourt.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.betancourt.backend.model.Productos;

@Repository
public interface ProductosRepository extends JpaRepository<Productos, Integer> {
}
