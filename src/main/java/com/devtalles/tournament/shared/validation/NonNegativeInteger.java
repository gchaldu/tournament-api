package com.devtalles.tournament.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = NonNegativeIntegerValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface NonNegativeInteger {

	String message() default "El valor debe ser un número entero mayor o igual que cero";

	String requiredMessage() default "El valor es obligatorio";

	String integerMessage() default "El valor debe ser un número entero";

	String nonNegativeMessage() default "El valor no puede ser negativo";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
