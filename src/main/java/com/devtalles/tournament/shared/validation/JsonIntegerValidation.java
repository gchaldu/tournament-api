package com.devtalles.tournament.shared.validation;

import jakarta.validation.ConstraintValidatorContext;
import tools.jackson.databind.JsonNode;

final class JsonIntegerValidation {

	private JsonIntegerValidation() {
	}

	static boolean validateRequired(
			JsonNode value,
			ConstraintValidatorContext context,
			String requiredMessage) {
		if (value == null || value.isNull()) {
			return rejectWithMessage(context, requiredMessage);
		}
		return true;
	}

	static boolean validateInteger(
			JsonNode value,
			ConstraintValidatorContext context,
			String integerMessage) {
		if (!value.isIntegralNumber()) {
			return rejectWithMessage(context, integerMessage);
		}
		return true;
	}

	static boolean validateIntConversion(
			JsonNode value,
			ConstraintValidatorContext context,
			String message) {
		if (!value.canConvertToInt()) {
			return rejectWithMessage(context, message);
		}
		return true;
	}

	static boolean rejectWithMessage(ConstraintValidatorContext context, String message) {
		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
		return false;
	}
}
