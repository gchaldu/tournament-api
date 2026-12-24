package com.devtalles.tournament.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import tools.jackson.databind.JsonNode;

public class IntegerInRangeValidator implements ConstraintValidator<IntegerInRange, JsonNode> {

	private String requiredMessage;
	private String integerMessage;
	private String rangeMessage;
	private int min;
	private int max;

	@Override
	public void initialize(IntegerInRange constraintAnnotation) {
		requiredMessage = constraintAnnotation.requiredMessage();
		integerMessage = constraintAnnotation.integerMessage();
		rangeMessage = constraintAnnotation.rangeMessage();
		min = constraintAnnotation.min();
		max = constraintAnnotation.max();
	}

	@Override
	public boolean isValid(JsonNode value, ConstraintValidatorContext context) {
		if (value == null || value.isNull()) {
			return rejectWithMessage(context, requiredMessage);
		}
		if (!value.isIntegralNumber()) {
			return rejectWithMessage(context, integerMessage);
		}
		if (!value.canConvertToInt()) {
			return rejectWithMessage(context, rangeMessage);
		}
		int number = value.intValue();
		if (number < min || number > max) {
			return rejectWithMessage(context, rangeMessage);
		}
		return true;
	}

	private boolean rejectWithMessage(ConstraintValidatorContext context, String message) {
		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
		return false;
	}
}
