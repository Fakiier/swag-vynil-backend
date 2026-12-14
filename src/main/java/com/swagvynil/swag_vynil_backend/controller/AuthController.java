package com.swagvynil.swag_vynil_backend.controller;

import com.swagvynil.swag_vynil_backend.dto.AuthResponse;
import com.swagvynil.swag_vynil_backend.dto.LoginRequest;
import com.swagvynil.swag_vynil_backend.dto.RegisterRequest;
import com.swagvynil.swag_vynil_backend.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.Authentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión, renovación y cierre de sesión")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Registrar un cliente",
            description = "Crea una cuenta nueva con rol CLIENTE y entrega un token JWT para entrar de inmediato. "
                    + "El RUN se valida con módulo 11 y la contraseña debe tener entre 4 y 72 caracteres. "
                    + "Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cuenta creada; devuelve el token y los datos del usuario"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos (RUN, correo o contraseña)"),
            @ApiResponse(responseCode = "409", description = "El correo o el RUN ya están registrados")
    })
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesión",
            description = "Valida el correo y la contraseña (guardada cifrada con BCrypt) y entrega un token JWT "
                    + "con el correo y el rol del usuario, válido por 1 hora. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credenciales correctas; devuelve el token y los datos del usuario"),
            @ApiResponse(responseCode = "400", description = "Falta el correo o la contraseña"),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Renovar el token de sesión",
            description = "Entrega un token nuevo a quien tenga uno vigente y deja revocado el token anterior. "
                    + "Lo usa el frontend para mantener la sesión mientras la persona usa el sistema. "
                    + "Requiere sesión iniciada (cualquier rol).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token renovado"),
            @ApiResponse(responseCode = "401", description = "Token ausente, vencido, revocado o de un usuario que ya no existe")
    })
    public AuthResponse refresh(Authentication authentication,
                                @RequestHeader("Authorization") String authorization) {
        return authService.renovar(authentication.getName(), authorization.substring(7));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Cerrar sesión",
            description = "Revoca el token actual: desde ese momento el servidor lo rechaza aunque no haya vencido. "
                    + "Requiere sesión iniciada (cualquier rol).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Sesión cerrada; el token quedó revocado"),
            @ApiResponse(responseCode = "401", description = "Token ausente, vencido o ya revocado")
    })
    public void logout(@RequestHeader("Authorization") String authorization) {
        authService.cerrarSesion(authorization.substring(7));
    }

}