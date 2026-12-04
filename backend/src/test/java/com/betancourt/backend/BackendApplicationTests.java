package com.betancourt.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.betancourt.backend.dto.calificaciones.CalificacionRequestDTO;
import com.betancourt.backend.dto.facturas.FacturaRequestDTO;
import com.betancourt.backend.dto.inventario.ProductosRequestDTO;
import com.betancourt.backend.dto.proveedor.ProveedorRequestDTO;
import com.betancourt.backend.repository.CalificacionProveedorRepository;
import com.betancourt.backend.repository.FacturaRepository;
import com.betancourt.backend.repository.ProductosRepository;
import com.betancourt.backend.repository.ProveedorRepository;
import com.betancourt.backend.service.CalificacionProveedorService;
import com.betancourt.backend.service.FacturaService;
import com.betancourt.backend.service.ProductosService;
import com.betancourt.backend.service.ProveedorService;

@SpringBootTest
class BackendApplicationTests {

    @Autowired
    private ProveedorService proveedorService;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private FacturaService facturaService;

    @Autowired
    private FacturaRepository facturaRepository;

    @Autowired
    private CalificacionProveedorService calificacionService;

    @Autowired
    private CalificacionProveedorRepository calificacionRepository;

    @Autowired
    private ProductosService productosService;

    @Autowired
    private ProductosRepository productosRepository;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void registrarProveedorConNitGuardaLosDatosDelFormulario() {
        ProveedorRequestDTO request = new ProveedorRequestDTO(
                "900123456-1",
                "Proveedor de prueba",
                "3001234567",
                "proveedor@example.com",
                "Bogotá",
                true);

        var response = proveedorService.crear(request);

        assertNotNull(response.idProveedor());
        assertEquals("900123456-1", response.nit());
        assertEquals("Proveedor de prueba", response.nombreEmpresa());
        assertEquals("3001234567", response.telefonoContacto());
        assertEquals("proveedor@example.com", response.correoContacto());
        assertEquals("Bogotá", response.direccion());
        assertEquals("900123456-1", proveedorRepository.findById(response.idProveedor().longValue())
                .orElseThrow().getNit());
    }

    @Test
    @Transactional
    void registrarFacturaCalculaIvaYTotal() {
        FacturaRequestDTO request = new FacturaRequestDTO(
                "Proveedor de prueba",
                "FAC-001",
                LocalDate.of(2026, 12, 3),
                new BigDecimal("1000.00"),
                "Transferencia",
                "Pendiente");

        var response = facturaService.crear(request);

        assertNotNull(response.id());
        assertEquals(new BigDecimal("190.00"), response.iva());
        assertEquals(new BigDecimal("1190.00"), response.total());
        assertEquals(1, facturaRepository.findAll().size());
    }

    @Test
    @Transactional
    void registrarCalificacionCalculaPromedio() {
        CalificacionRequestDTO request = new CalificacionRequestDTO(
                "Proveedor de prueba",
                LocalDate.of(2026, 12, 3),
                5,
                4,
                3,
                2);

        var response = calificacionService.crear(request);

        assertNotNull(response.id());
        assertEquals(new BigDecimal("3.50"), response.promedio());
        assertEquals(1, calificacionRepository.findAll().size());
    }

    @Test
    @Transactional
    void crearProductoLoListaYActualizaSuEstadoSegunElStock() {
        var creado = productosService.crear(new ProductosRequestDTO("Filtro de Aceite", 4, 29.99));

        assertNotNull(creado.idProducto());
        assertEquals("Bajo Stock", creado.estado());
        assertEquals("Filtro de Aceite", productosRepository.findById(creado.idProducto())
                .orElseThrow().getNombre());

        var actualizado = productosService.actualizar(
                creado.idProducto(),
                new ProductosRequestDTO("Filtro de Aceite", 0, 29.99));

        assertEquals("Sin Stock", actualizado.estado());
        assertEquals(1, productosService.listar().size());

        productosService.eliminar(creado.idProducto());
        assertEquals(0, productosRepository.count());
    }
}
