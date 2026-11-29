package com.betancourt.backend.service;

import com.betancourt.backend.domain.enums.EstadoCliente;
import com.betancourt.backend.dto.ClienteVehiculoRequest;
import com.betancourt.backend.model.Cliente;
import com.betancourt.backend.model.Vehiculo;
import com.betancourt.backend.repository.ClienteRepository;
import com.betancourt.backend.repository.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;

    public ClienteService(ClienteRepository clientes, VehiculoRepository vehiculos) {
        this.clientes = clientes;
        this.vehiculos = vehiculos;
    }

    @Transactional(readOnly = true)
    public List<Cliente> listar() {
        return clientes.findAll();
    }

    @Transactional
    public Cliente crear(ClienteVehiculoRequest req) {
        String placa = normalizarPlaca(req.placa());
        validarPlacaLibre(placa, null);

        Cliente cliente = clientes.findByCedula(req.cedula().trim()).orElseGet(() -> {
            Cliente nuevo = new Cliente();
            nuevo.setCedula(req.cedula().trim());
            copiarDatosCliente(nuevo, req);
            return nuevo;
        });

        Vehiculo vehiculo = new Vehiculo();
        copiarDatosVehiculo(vehiculo, req, placa);
        vehiculo.setCliente(cliente);
        cliente.getVehiculos().add(vehiculo);
        return clientes.save(cliente);
    }

    @Transactional
    public Cliente actualizar(Long id, ClienteVehiculoRequest req) {
        Cliente cliente = buscarCliente(id);

        String cedula = req.cedula().trim();
        clientes.findByCedula(cedula).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con esa cédula");
            }
        });
        cliente.setCedula(cedula);
        copiarDatosCliente(cliente, req);

        Vehiculo vehiculo = elegirVehiculo(cliente, req.vehiculoId());
        if (vehiculo != null) {
            String placa = normalizarPlaca(req.placa());
            validarPlacaLibre(placa, vehiculo.getId());
            copiarDatosVehiculo(vehiculo, req, placa);
        }
        return clientes.save(cliente);
    }

    @Transactional
    public void eliminar(Long id) {
        clientes.delete(buscarCliente(id));
    }

    @Transactional
    public void eliminarVehiculo(Long vehiculoId) {
        Vehiculo vehiculo = vehiculos.findById(vehiculoId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehículo no encontrado"));
        vehiculo.getCliente().getVehiculos().remove(vehiculo);
    }

    private Cliente buscarCliente(Long id) {
        return clientes.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }

    private Vehiculo elegirVehiculo(Cliente cliente, Long vehiculoId) {
        if (vehiculoId != null) {
            return cliente.getVehiculos().stream()
                    .filter(v -> v.getId().equals(vehiculoId))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "El vehículo no pertenece a este cliente"));
        }
        return cliente.getVehiculos().size() == 1 ? cliente.getVehiculos().get(0) : null;
    }

    private void validarPlacaLibre(String placa, Long vehiculoIdActual) {
        vehiculos.findByPlacaIgnoreCase(placa).ifPresent(existente -> {
            if (!existente.getId().equals(vehiculoIdActual)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ya existe un vehículo registrado con esta placa");
            }
        });
    }

    private String normalizarPlaca(String placa) {
        return placa.trim().toUpperCase();
    }

    private void copiarDatosCliente(Cliente c, ClienteVehiculoRequest r) {
        c.setNombre(r.nombre().trim());
        c.setApellido(r.apellido().trim());
        c.setTelefono(r.telefono().trim());
        c.setCorreo(r.correo().trim());
        c.setEstado(parsearEstado(r.estado()));
    }

    private EstadoCliente parsearEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return EstadoCliente.ACTIVO;
        }
        try {
            return EstadoCliente.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de cliente inválido: " + estado);
        }
    }

    private void copiarDatosVehiculo(Vehiculo v, ClienteVehiculoRequest r, String placa) {
        v.setTipoVehiculo(r.tipoVehiculo());
        v.setPlaca(placa);
        v.setMarca(r.marca().trim());
        v.setModelo(r.modelo().trim());
        v.setColor(r.color().trim());
    }
}