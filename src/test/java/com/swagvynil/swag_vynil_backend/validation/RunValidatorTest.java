package com.swagvynil.swag_vynil_backend.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunValidatorTest {

    @Test
    @DisplayName("RUN con dígito verificador correcto, con y sin puntos ni guión")
    void aceptaRunCorrecto() {
        assertTrue(RunValidator.esValido("221231236"));
        assertTrue(RunValidator.esValido("22123123-6"));
        assertTrue(RunValidator.esValido("22.123.123-6"));
        assertTrue(RunValidator.esValido("7777777-6"));
    }

    @Test
    @DisplayName("RUN cuyo dígito verificador es K (en mayúscula o minúscula) o 0")
    void aceptaKyCero() {
        assertTrue(RunValidator.esValido("10000013-K"));
        assertTrue(RunValidator.esValido("10000013-k"));
        assertTrue(RunValidator.esValido("10000004-0"));
    }

    @Test
    @DisplayName("RUN con dígito verificador incorrecto")
    void rechazaDigitoIncorrecto() {
        assertFalse(RunValidator.esValido("221231239"));
        assertFalse(RunValidator.esValido("12345678-9"));
    }

    @Test
    @DisplayName("RUN con formato inválido, vacío o nulo")
    void rechazaFormatoInvalido() {
        assertFalse(RunValidator.esValido("abc"));
        assertFalse(RunValidator.esValido("123456"));
        assertFalse(RunValidator.esValido("123456789012"));
        assertFalse(RunValidator.esValido(""));
        assertFalse(RunValidator.esValido(null));
    }
}