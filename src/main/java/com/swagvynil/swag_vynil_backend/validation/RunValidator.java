package com.swagvynil.swag_vynil_backend.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RunValidator implements ConstraintValidator<RunValido, String> {

    // Acepta el RUN con o sin puntos y guión, con 7 u 8 dígitos y verificador 0-9 o K
    public static boolean esValido(String valor) {
        if (valor == null) return false;

        String run = valor.replace(".", "").replace("-", "").toUpperCase();
        if (!run.matches("\\d{7,8}[0-9K]")) return false;

        String cuerpo = run.substring(0, run.length() - 1);
        char digito = run.charAt(run.length() - 1);

        // Se multiplica cada dígito, de derecha a izquierda, por 2,3,4,5,6,7,2,3...
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }

        int resto = 11 - (suma % 11);
        char esperado = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        return digito == esperado;
    }

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        // Si viene vacío, de eso se encarga @NotBlank
        if (valor == null || valor.isBlank()) return true;
        return esValido(valor);
    }
}