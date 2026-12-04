package com.betancourt.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.betancourt.backend.dto.inventario.ProductosRequestDTO;
import com.betancourt.backend.dto.inventario.ProductosResponseDTO;
import com.betancourt.backend.model.Productos;
import com.betancourt.backend.repository.ProductosRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class ProductosService {

    private final ProductosRepository productosRepository;

    public ProductosService(ProductosRepository productosRepository) {
        this.productosRepository = productosRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductosResponseDTO> listar() {
        return productosRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductosResponseDTO crear(ProductosRequestDTO request) {
        return toResponse(productosRepository.save(aplicarDatos(new Productos(), request)));
    }

    @Transactional
    public ProductosResponseDTO actualizar(Integer id, ProductosRequestDTO request) {
        Productos producto = productosRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + id));
        return toResponse(productosRepository.save(aplicarDatos(producto, request)));
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!productosRepository.existsById(id)) {
            throw new EntityNotFoundException("Producto no encontrado: " + id);
        }
        productosRepository.deleteById(id);
    }

    private Productos aplicarDatos(Productos producto, ProductosRequestDTO request) {
        producto.setNombre(request.nombre().trim());
        producto.setCantidad(request.cantidad());
        producto.setPrecio(request.precio());
        producto.setEstado(calcularEstado(request.cantidad()));
        return producto;
    }

    private String calcularEstado(Integer cantidad) {
        if (cantidad == 0) {
            return "Sin Stock";
        }
        return cantidad <= 5 ? "Bajo Stock" : "Activo";
    }

    private ProductosResponseDTO toResponse(Productos producto) {
        return new ProductosResponseDTO(
                producto.getId_Producto(),
                producto.getNombre(),
                producto.getCantidad(),
                producto.getPrecio(),
                producto.getEstado());
    }
}
