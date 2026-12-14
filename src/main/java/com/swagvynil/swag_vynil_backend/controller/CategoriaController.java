package com.swagvynil.swag_vynil_backend.controller;

import com.swagvynil.swag_vynil_backend.dto.CategoriaRequest;
import com.swagvynil.swag_vynil_backend.dto.CategoriaResponse;
import com.swagvynil.swag_vynil_backend.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "CRUD de categorías (lectura pública, escritura solo Administrador)")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "Listar categorías",
            description = "Devuelve todas las categorías con la cantidad de productos y la imagen de cada una. "
                    + "Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de categorías")
    })
    public List<CategoriaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener una categoría por id",
            description = "Devuelve el detalle de una categoría. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
            @ApiResponse(responseCode = "400", description = "El id no es un número válido"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
    })
    public CategoriaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Crear una categoría",
            description = "Crea una categoría. El nombre debe tener entre 3 y 50 caracteres y no puede repetirse. "
                    + "Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoría creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public CategoriaResponse crear(@Valid @RequestBody CategoriaRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Actualizar una categoría",
            description = "Modifica el nombre y la descripción de una categoría. El nombre no puede ser el de otra "
                    + "categoría. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public CategoriaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Eliminar una categoría",
            description = "Elimina una categoría. No se puede eliminar si todavía tiene productos asociados. "
                    + "Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id"),
            @ApiResponse(responseCode = "409", description = "La categoría tiene productos asociados")
    })
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}