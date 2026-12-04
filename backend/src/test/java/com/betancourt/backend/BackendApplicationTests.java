package com.betancourt.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import com.betancourt.backend.dto.auth.ResetPasswordRequestDTO;
import com.betancourt.backend.dto.calificaciones.CalificacionRequestDTO;
import com.betancourt.backend.dto.facturas.FacturaRequestDTO;
import com.betancourt.backend.dto.inventario.ProductosRequestDTO;
import com.betancourt.backend.dto.proveedor.ProveedorRequestDTO;
import com.betancourt.backend.dto.servicios.ActualizarEstadoServicioDTO;
import com.betancourt.backend.dto.servicios.ServicioAsignadoRequestDTO;
import com.betancourt.backend.dto.user.UserCreateDTO;
import com.betancourt.backend.domain.enums.UserRole;
import com.betancourt.backend.exception.BusinessRuleException;
import com.betancourt.backend.model.Usuario;
import com.betancourt.backend.repository.CalificacionProveedorRepository;
import com.betancourt.backend.repository.FacturaRepository;
import com.betancourt.backend.repository.ProductosRepository;
import com.betancourt.backend.repository.PasswordResetTokenRepository;
import com.betancourt.backend.repository.ProveedorRepository;
import com.betancourt.backend.repository.UsuarioRepository;
import com.betancourt.backend.service.CalificacionProveedorService;
import com.betancourt.backend.service.FacturaService;
import com.betancourt.backend.service.ProductosService;
import com.betancourt.backend.service.PasswordResetService;
import com.betancourt.backend.service.ProveedorService;
import com.betancourt.backend.service.TrabajoAsignadoService;
import com.betancourt.backend.service.UsuarioService;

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

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TrabajoAsignadoService trabajoAsignadoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordResetService passwordResetService;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private JavaMailSender mailSender;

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

    @Test
    @Transactional
    void cadaTrabajadorSoloListaSusServiciosYPuedeActualizarLosPropios() {
        Usuario trabajadorUno = crearTrabajador("uno@example.com", "Ana", "Uno");
        Usuario trabajadorDos = crearTrabajador("dos@example.com", "Luis", "Dos");

        var trabajoUno = trabajoAsignadoService.crear(new ServicioAsignadoRequestDTO(
                "Cambio de aceite", "Mantenimiento preventivo", trabajadorUno.getId(), LocalDate.of(2026, 12, 3)));
        trabajoAsignadoService.crear(new ServicioAsignadoRequestDTO(
                "Revisión de frenos", "Inspección general", trabajadorDos.getId(), LocalDate.of(2026, 12, 4)));

        var serviciosDelUno = trabajoAsignadoService.listarDelTrabajador(trabajadorUno.getEmail());

        assertEquals(1, serviciosDelUno.size());
        assertEquals(trabajoUno.id(), serviciosDelUno.get(0).id());
        assertEquals("Ana Uno", serviciosDelUno.get(0).trabajador());

        var actualizado = trabajoAsignadoService.actualizarEstado(
                trabajoUno.id(),
                new ActualizarEstadoServicioDTO("Asignado"),
                trabajadorUno.getEmail());

        assertEquals("Asignado", actualizado.estado());
    }

    @Test
    @Transactional
    void asignacionSoloListaYPermiteSeleccionarUsuariosConRolTrabajador() {
        Usuario trabajador = crearTrabajador("asignable@example.com", "Ana", "Trabajadora");
        Usuario mecanico = usuarioRepository.save(Usuario.builder()
                .firstName("Luis")
                .lastName("Mecánico")
                .email("mecanico@example.com")
                .passwordHash("hash-de-prueba")
                .role(UserRole.MECANICO)
                .isActive(true)
                .build());

        var lista = trabajoAsignadoService.listarTrabajadores();

        assertEquals(1, lista.size());
        assertEquals(trabajador.getId(), lista.get(0).id());
        assertThrows(EntityNotFoundException.class, () -> trabajoAsignadoService.crear(
                new ServicioAsignadoRequestDTO(
                        "Alineación", "Alineación general", mecanico.getId(), LocalDate.of(2026, 12, 3))));
    }

    @Test
    @Transactional
    void crearUsuarioAceptaYNormalizaCorreoPersonal() {
        UserCreateDTO request = new UserCreateDTO();
        request.setFirstName("Duvan");
        request.setLastName("Felipe");
        request.setEmail("Duvan.Felipe@GMAIL.com");
        request.setPassword("ContrasenaSegura2026");
        request.setRole(UserRole.TRABAJADOR);

        var response = usuarioService.createUser(request);

        assertEquals("duvan.felipe@gmail.com", response.getEmail());
        assertEquals(UserRole.TRABAJADOR, response.getRole());
        assertTrue(usuarioRepository.findByEmail("duvan.felipe@gmail.com").isPresent());
    }

    private Usuario crearTrabajador(String email, String nombre, String apellido) {
        return usuarioRepository.save(Usuario.builder()
                .firstName(nombre)
                .lastName(apellido)
                .email(email)
                .passwordHash("hash-de-prueba")
                .role(UserRole.TRABAJADOR)
                .isActive(true)
                .build());
    }

    @Test
    @Transactional
    void restablecerContrasenaConTokenEnviadoPorCorreoEsDeUnSoloUso() {
        Usuario usuario = usuarioRepository.save(Usuario.builder()
                .firstName("Usuario")
                .lastName("Recuperación")
                .email("recuperacion@example.com")
                .passwordHash(passwordEncoder.encode("ContrasenaAnterior2026"))
                .role(UserRole.TRABAJADOR)
                .isActive(true)
                .build());

        passwordResetService.solicitarRestablecimiento(usuario.getEmail());

        ArgumentCaptor<SimpleMailMessage> correoCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(correoCaptor.capture());
        Matcher tokenMatcher = Pattern.compile("[?&]token=([A-Za-z0-9_-]+)")
                .matcher(correoCaptor.getValue().getText());
        assertTrue(tokenMatcher.find());
        String token = tokenMatcher.group(1);

        passwordResetService.restablecerContrasena(
                new ResetPasswordRequestDTO(token, "NuevaContrasenaSegura2026"));

        Usuario actualizado = usuarioRepository.findById(usuario.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("NuevaContrasenaSegura2026", actualizado.getPasswordHash()));
        assertEquals(0, passwordResetTokenRepository.count());
        assertThrows(BusinessRuleException.class, () -> passwordResetService.restablecerContrasena(
                new ResetPasswordRequestDTO(token, "OtraContrasenaSegura2026")));
    }
}
