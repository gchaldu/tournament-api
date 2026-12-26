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
		if (!JsonIntegerValidation.validateRequired(value, context, requiredMessage)
				|| !JsonIntegerValidation.validateInteger(value, context, integerMessage)) {
			return false;
		}
		if (!JsonIntegerValidation.validateIntConversion(value, context, rangeMessage)) {
			return false;
		}
		int number = value.intValue();
		if (number < min || number > max) {
			return JsonIntegerValidation.rejectWithMessage(context, rangeMessage);
		}
		return true;
	}
}
