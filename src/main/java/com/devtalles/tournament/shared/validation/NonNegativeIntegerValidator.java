package com.devtalles.tournament.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import tools.jackson.databind.JsonNode;

public class NonNegativeIntegerValidator implements ConstraintValidator<NonNegativeInteger, JsonNode> {

	private String requiredMessage;
	private String integerMessage;
	private String nonNegativeMessage;

	@Override
	public void initialize(NonNegativeInteger constraintAnnotation) {
		requiredMessage = constraintAnnotation.requiredMessage();
		integerMessage = constraintAnnotation.integerMessage();
		nonNegativeMessage = constraintAnnotation.nonNegativeMessage();
	}

	@Override
	public boolean isValid(JsonNode value, ConstraintValidatorContext context) {
		if (value == null || value.isNull()) {
			return rejectWithMessage(context, requiredMessage);
		}
		if (!value.isIntegralNumber()) {
			return rejectWithMessage(context, integerMessage);
		}
		if (value.bigIntegerValue().signum() < 0) {
			return rejectWithMessage(context, nonNegativeMessage);
		}
		if (!value.canConvertToInt()) {
			return rejectWithMessage(context, integerMessage);
		}
		return true;
	}

	private boolean rejectWithMessage(ConstraintValidatorContext context, String message) {
		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
		return false;
	}
}
