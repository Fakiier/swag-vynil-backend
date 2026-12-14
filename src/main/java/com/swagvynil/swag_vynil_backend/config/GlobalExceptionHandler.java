package com.swagvynil.swag_vynil_backend.config;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Nombres de campo del JSON -> nombre legible en español
    private static final Map<String, String> ETIQUETAS = Map.ofEntries(
            Map.entry("run", "RUN"), Map.entry("nombre", "Nombre"), Map.entry("apellidos", "Apellidos"),
            Map.entry("correo", "Correo"), Map.entry("contrasena", "Contraseña"), Map.entry("region", "Región"),
            Map.entry("comuna", "Comuna"), Map.entry("direccion", "Dirección"),
            Map.entry("fechaNacimiento", "Fecha de nacimiento"), Map.entry("rol", "Rol"),
            Map.entry("descripcion", "Descripción"), Map.entry("precio", "Precio"), Map.entry("imagen", "Imagen"),
            Map.entry("descuento", "Descuento"), Map.entry("stock", "Stock"),
            Map.entry("stockCritico", "Stock crítico"), Map.entry("categoriaId", "Categoría"),
            Map.entry("calle", "Calle"), Map.entry("items", "Productos"),
            Map.entry("productoId", "Producto"), Map.entry("cantidad", "Cantidad"));

    private static String etiqueta(String campo) {
        String simple = campo.substring(campo.lastIndexOf('.') + 1);
        return ETIQUETAS.getOrDefault(simple, simple);
    }

    private static ResponseEntity<Map<String, Object>> respuesta(int codigo, String mensaje) {
        return ResponseEntity.status(codigo).body(Map.of("status", codigo, "message", mensaje));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarEstado(ResponseStatusException ex) {
        int codigo = ex.getStatusCode().value();
        String mensaje = ex.getReason() != null ? ex.getReason() : "Error en la solicitud";
        return ResponseEntity.status(codigo).body(Map.of("status", codigo, "message", mensaje));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map((FieldError e) -> etiqueta(e.getField()) + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return respuesta(400, detalle);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarCuerpoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(
                Map.of("status", 400, "message", "El cuerpo de la solicitud no es válido o está incompleto"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> manejarTipoInvalido(MethodArgumentTypeMismatchException ex) {
        return respuesta(400, "El valor del parámetro '" + ex.getName() + "' no es válido");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> manejarMetodoNoPermitido(HttpRequestMethodNotSupportedException ex) {
        return respuesta(405, "El método HTTP no está permitido para esta ruta");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> manejarRutaInexistente(NoResourceFoundException ex) {
        return respuesta(404, "El recurso solicitado no existe");
    }

}