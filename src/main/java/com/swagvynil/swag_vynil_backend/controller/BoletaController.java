package com.swagvynil.swag_vynil_backend.controller;

import com.swagvynil.swag_vynil_backend.dto.BoletaRequest;
import com.swagvynil.swag_vynil_backend.dto.BoletaResponse;
import com.swagvynil.swag_vynil_backend.dto.ReporteResponse;
import com.swagvynil.swag_vynil_backend.service.BoletaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Compras: crear boleta, listar y consultar")
@SecurityRequirement(name = "bearerAuth")
public class BoletaController {

    private final BoletaService service;

    public BoletaController(BoletaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear una boleta (realizar una compra)",
            description = "Registra la compra del usuario con sesión iniciada. El servidor calcula precios y total con "
                    + "los valores actuales del catálogo (ignora cualquier precio enviado), valida el stock de cada "
                    + "producto y lo descuenta, todo en una sola transacción. Si pagoRechazado es true, la boleta "
                    + "queda en estado FALLIDA y no descuenta stock; si no, queda COMPLETADA. Cualquier rol con sesión.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Boleta creada (COMPLETADA o FALLIDA)"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o algún producto no existe"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente en algún producto; no se crea la boleta")
    })
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest request, Authentication auth) {
        return service.crear(auth.getName(), request);
    }

    @GetMapping
    @Operation(
            summary = "Listar todas las boletas",
            description = "Devuelve las boletas de todos los clientes, de la más reciente a la más antigua. "
                    + "Solo Administrador y Vendedor.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de boletas"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador ni Vendedor")
    })
    public List<BoletaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/mis-boletas")
    @Operation(
            summary = "Listar mis boletas",
            description = "Devuelve las compras del usuario con sesión iniciada, de la más reciente a la más antigua. "
                    + "Cualquier rol con sesión.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de boletas del usuario (vacía si no ha comprado)"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido")
    })
    public List<BoletaResponse> mias(Authentication auth) {
        return service.mias(auth.getName());
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(
            summary = "Listar las boletas de un usuario",
            description = "Devuelve el historial de compras de un usuario cualquiera. Solo Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial de boletas del usuario"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador")
    })
    public List<BoletaResponse> porUsuario(@PathVariable Long usuarioId) {
        return service.porUsuario(usuarioId);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener una boleta por id",
            description = "Devuelve el detalle de una boleta: cliente, dirección de entrega, productos, cantidades, "
                    + "total, método de pago y estado. Administrador y Vendedor pueden ver cualquiera; un Cliente "
                    + "solo las suyas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Boleta encontrada"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "Un cliente intentó ver una boleta de otra persona"),
            @ApiResponse(responseCode = "404", description = "No existe una boleta con ese id")
    })
    public BoletaResponse obtener(@PathVariable Long id, Authentication auth) {
        boolean esPersonal = auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMINISTRADOR") || a.getAuthority().equals("ROLE_VENDEDOR"));
        return service.obtener(id, auth.getName(), esPersonal);
    }

    @GetMapping("/reportes")
    @Operation(
            summary = "Obtener los reportes de ventas",
            description = "Devuelve los indicadores de ventas calculados a partir de las boletas, como ventas totales, "
                    + "órdenes completadas y ticket promedio. La API lo permite a Administrador y Vendedor, y la "
                    + "pantalla del frontend se muestra solo al Administrador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Indicadores de ventas"),
            @ApiResponse(responseCode = "401", description = "Sin sesión o token inválido"),
            @ApiResponse(responseCode = "403", description = "El rol no es Administrador ni Vendedor")
    })
    public ReporteResponse reportes(Authentication auth) {

        boolean autorizado = auth.getAuthorities().stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMINISTRADOR")
                                || a.getAuthority().equals("ROLE_VENDEDOR")
                );

        if (!autorizado) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permisos para consultar los reportes"
            );
        }

        return service.generarReporte();
    }

}