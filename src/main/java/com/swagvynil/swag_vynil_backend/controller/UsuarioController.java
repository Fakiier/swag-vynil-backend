package com.swagvynil.swag_vynil_backend.controller;

import com.swagvynil.swag_vynil_backend.dto.UsuarioRequest;
import com.swagvynil.swag_vynil_backend.dto.UsuarioResponse;
import com.swagvynil.swag_vynil_backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "CRUD de usuarios (solo Administrador)")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "Listar usuarios",
            description = "Devuelve todos los usuarios registrados, sin las contraseñas. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usuarios"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador")
    })
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener un usuario por id",
            description = "Devuelve los datos de un usuario, sin la contraseña. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id")
    })
    public UsuarioResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear un usuario",
            description = "Crea un usuario con el rol indicado (ADMINISTRADOR, VENDEDOR o CLIENTE). "
                    + "La contraseña es obligatoria al crear y se guarda cifrada. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos (RUN, correo, contraseña o rol)"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "409", description = "El correo o el RUN ya están registrados")
    })
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar un usuario",
            description = "Modifica los datos y el rol de un usuario. Si la contraseña viene vacía, se conserva la actual. "
                    + "Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id"),
            @ApiResponse(responseCode = "409", description = "El correo ya pertenece a otro usuario")
    })
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Eliminar un usuario",
            description = "Elimina un usuario. No se puede eliminar la propia cuenta ni un usuario que tenga boletas. "
                    + "Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
            @ApiResponse(responseCode = "400", description = "Se intentó eliminar la propia cuenta"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id"),
            @ApiResponse(responseCode = "409", description = "El usuario tiene boletas asociadas")
    })
    public void eliminar(@PathVariable Long id, Authentication auth) {
        service.eliminar(id, auth.getName());
    }
}