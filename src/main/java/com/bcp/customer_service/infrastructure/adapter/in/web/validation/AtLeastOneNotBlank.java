package com.bcp.customer_service.infrastructure.adapter.in.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validación custom: al menos uno de los campos del objeto debe ser no nulo/vacío.
 * Usado en PatchCustomerContactRequest para asegurar que el PATCH lleva datos reales.
 */
@Documented
@Constraint(validatedBy = AtLeastOneNotBlankValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AtLeastOneNotBlank {

    String message() default "Al menos un campo debe ser proporcionado (email o phone)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

