package com.betancourt.backend.repository;

import com.betancourt.backend.model.Cliente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Override
    @EntityGraph(attributePaths = "vehiculos") // trae los vehículos en la misma consulta
    List<Cliente> findAll();

    Optional<Cliente> findByCedula(String cedula);
}
