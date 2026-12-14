package com.swagvynil.swag_vynil_backend.service;

import com.swagvynil.swag_vynil_backend.dto.UsuarioRequest;
import com.swagvynil.swag_vynil_backend.model.Rol;
import com.swagvynil.swag_vynil_backend.model.Usuario;
import com.swagvynil.swag_vynil_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.dao.DataIntegrityViolationException;

class UsuarioServiceTest {

    private UsuarioRepository repo;
    private PasswordEncoder encoder;
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        repo = mock(UsuarioRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new UsuarioService(repo, encoder);
    }

    @Test
    void obtenerUsuarioExistente() {
        Usuario usuario = usuarioBase();
        when(repo.findById(1L)).thenReturn(Optional.of(usuario));

        var respuesta = service.obtener(1L);

        assertEquals(1L, respuesta.id());
        assertEquals("usuario@test.cl", respuesta.correo());
    }

    @Test
    void obtenerUsuarioInexistente() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.obtener(99L)
        );

        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void actualizarUsuarioSinCambiarContrasena() {
        Usuario usuario = usuarioBase();
        when(repo.findById(1L)).thenReturn(Optional.of(usuario));
        when(repo.findByCorreo("nuevo@test.cl")).thenReturn(Optional.empty());
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        var respuesta = service.actualizar(1L, solicitud(null));

        assertEquals("nuevo@test.cl", respuesta.correo());
        assertEquals("clave-anterior", usuario.getContrasena());
        verify(encoder, never()).encode(anyString());
    }

    @Test
    void actualizarUsuarioCambiandoContrasena() {
        Usuario usuario = usuarioBase();
        when(repo.findById(1L)).thenReturn(Optional.of(usuario));
        when(repo.findByCorreo("nuevo@test.cl")).thenReturn(Optional.empty());
        when(encoder.encode("nueva123")).thenReturn("clave-encriptada");
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        service.actualizar(1L, solicitud("nueva123"));

        assertEquals("clave-encriptada", usuario.getContrasena());
        verify(encoder).encode("nueva123");
    }

    @Test
    void actualizarConCorreoDeOtroUsuarioDebeRechazar() {
        Usuario usuario = usuarioBase();
        Usuario otro = usuarioBase();
        otro.setId(2L);

        when(repo.findById(1L)).thenReturn(Optional.of(usuario));
        when(repo.findByCorreo("nuevo@test.cl")).thenReturn(Optional.of(otro));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.actualizar(1L, solicitud(null))
        );

        assertEquals(409, error.getStatusCode().value());
        verify(repo, never()).save(any(Usuario.class));
    }
    @Test
    void crearUsuarioSinContrasenaDebeRechazar() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(solicitud(null))
        );

        assertEquals(400, error.getStatusCode().value());
        verify(repo, never()).save(any(Usuario.class));
    }
    @Test
    void crearUsuarioConCorreoDuplicadoDebeRechazar() {
        when(repo.existsByCorreo("nuevo@test.cl")).thenReturn(true);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(solicitud("nueva123"))
        );

        assertEquals(409, error.getStatusCode().value());
        verify(repo, never()).save(any(Usuario.class));
    }
    @Test
    void crearUsuarioConRunDuplicadoDebeRechazar() {
        when(repo.existsByCorreo("nuevo@test.cl")).thenReturn(false);
        when(repo.existsByRun("12345678-9")).thenReturn(true);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.crear(solicitud("nueva123"))
        );

        assertEquals(409, error.getStatusCode().value());
        verify(repo, never()).save(any(Usuario.class));
    }
    @Test
    void eliminarPropiaCuentaDebeRechazar() {
        Usuario usuario = usuarioBase();
        when(repo.findById(1L)).thenReturn(Optional.of(usuario));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.eliminar(1L, "usuario@test.cl")
        );

        assertEquals(400, error.getStatusCode().value());
        verify(repo, never()).delete(any(Usuario.class));
    }
    @Test
    void eliminarOtroUsuarioCorrectamente() {
        Usuario usuario = usuarioBase();
        usuario.setCorreo("otro@test.cl");

        when(repo.findById(1L)).thenReturn(Optional.of(usuario));

        assertDoesNotThrow(() -> service.eliminar(1L, "admin@test.cl"));

        verify(repo).delete(usuario);
    }
    @Test
    void eliminarUsuarioConBoletasAsociadasDebeRechazar() {
        Usuario usuario = usuarioBase();
        usuario.setCorreo("otro@test.cl");

        when(repo.findById(1L)).thenReturn(Optional.of(usuario));
        doThrow(new DataIntegrityViolationException("Restricción de integridad"))
                .when(repo).delete(usuario);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.eliminar(1L, "admin@test.cl")
        );

        assertEquals(409, error.getStatusCode().value());
        verify(repo).delete(usuario);
    }
    @Test
    void eliminarUsuarioInexistenteDebeRechazar() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.eliminar(99L, "admin@test.cl")
        );

        assertEquals(404, error.getStatusCode().value());
        verify(repo, never()).delete(any(Usuario.class));
    }

    private Usuario usuarioBase() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setRun("12345678-9");
        usuario.setNombre("Juan");
        usuario.setApellidos("Prueba");
        usuario.setCorreo("usuario@test.cl");
        usuario.setContrasena("clave-anterior");
        usuario.setRol(Rol.CLIENTE);
        usuario.setRegion("Metropolitana");
        usuario.setComuna("Melipilla");
        usuario.setDireccion("Calle de prueba");
        return usuario;
    }

    private UsuarioRequest solicitud(String contrasena) {
        return new UsuarioRequest(
                "12345678-9",
                "Juan",
                "Prueba",
                "nuevo@test.cl",
                contrasena,
                Rol.CLIENTE,
                "Metropolitana",
                "Melipilla",
                "Calle de prueba",
                null
        );
    }
}
