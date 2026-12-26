package com.devtalles.tournament.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = IntegerInRangeValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface IntegerInRange {

	String message() default "El valor debe ser un número entero dentro del rango permitido";

	String requiredMessage() default "El valor es obligatorio";

	String integerMessage() default "El valor debe ser un número entero";

	String rangeMessage() default "El valor debe estar dentro del rango permitido";

	int min();

	int max();

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
