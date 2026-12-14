package com.swagvynil.swag_vynil_backend.controller;

import com.swagvynil.swag_vynil_backend.dto.ProductoRequest;
import com.swagvynil.swag_vynil_backend.dto.ProductoResponse;
import com.swagvynil.swag_vynil_backend.service.ProductoService;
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
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "CRUD de productos (lectura pública, escritura solo Administrador)")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(
            summary = "Listar productos",
            description = "Devuelve el catálogo completo. Con el parámetro opcional categoria (nombre, sin distinguir "
                    + "mayúsculas) devuelve solo los productos de esa categoría. Cada producto trae el precio final "
                    + "con descuento y el precio original. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos (vacía si la categoría no existe o no tiene productos)")
    })
    public List<ProductoResponse> listar(@RequestParam(required = false) String categoria) {
        return service.listar(categoria);
    }

    @GetMapping("/ofertas")
    @Operation(
            summary = "Listar productos en oferta",
            description = "Devuelve solo los productos con descuento mayor a 0%. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de productos con descuento")
    })
    public List<ProductoResponse> ofertas() {
        return service.ofertas();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener un producto por id",
            description = "Devuelve el detalle de un producto: nombre, descripción, precios, descuento, stock, "
                    + "stock crítico y categoría. Endpoint público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "400", description = "El id no es un número válido"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
    })
    public ProductoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Crear un producto",
            description = "Crea un producto dentro de una categoría existente. El nombre no puede repetirse (se "
                    + "compara sin distinguir mayúsculas). El descuento va de 0 a 100. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o la categoría no existe"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese nombre")
    })
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Actualizar un producto",
            description = "Modifica todos los datos de un producto. Puede conservar su propio nombre, pero no usar el "
                    + "de otro producto. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o la categoría no existe"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese id"),
            @ApiResponse(responseCode = "409", description = "Ya existe otro producto con ese nombre")
    })
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "Eliminar un producto",
            description = "Elimina un producto. No se puede eliminar si ya aparece en alguna boleta. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese id"),
            @ApiResponse(responseCode = "409", description = "El producto está en boletas y no se puede eliminar")
    })
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}