package com.swagvynil.swag_vynil_backend;

import com.swagvynil.swag_vynil_backend.model.Rol;
import com.swagvynil.swag_vynil_backend.model.Usuario;
import com.swagvynil.swag_vynil_backend.repository.UsuarioRepository;
import com.swagvynil.swag_vynil_backend.security.JwtService;

// Genera un token JWT real para el rol indicado. El usuario se crea en la BD de pruebas
// si no existe, porque el filtro JWT verifica el rol contra la base de datos.
class TestTokens {

    static String de(JwtService jwtService, UsuarioRepository usuarioRepo, Rol rol) {
        String correo = rol.name().toLowerCase() + "@test.cl";

        Usuario usuario = usuarioRepo.findByCorreo(correo).orElseGet(() -> {
            Usuario u = new Usuario();
            u.setRun("T-" + rol.ordinal());
            u.setNombre("Test");
            u.setApellidos(rol.name());
            u.setCorreo(correo);
            u.setContrasena("no-se-usa");
            u.setRol(rol);
            return usuarioRepo.save(u);
        });

        return "Bearer " + jwtService.generarToken(usuario);
    }
}