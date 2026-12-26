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
		if (!JsonIntegerValidation.validateRequired(value, context, requiredMessage)
				|| !JsonIntegerValidation.validateInteger(value, context, integerMessage)) {
			return false;
		}
		if (value.bigIntegerValue().signum() < 0) {
			return JsonIntegerValidation.rejectWithMessage(context, nonNegativeMessage);
		}
		return JsonIntegerValidation.validateIntConversion(value, context, integerMessage);
	}
}
