package com.swagvynil.swag_vynil_backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Valida que un RUN chileno tenga el dígito verificador correcto (módulo 11)
@Documented
@Constraint(validatedBy = RunValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface RunValido {
    String message() default "no es válido (revisa el dígito verificador)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}