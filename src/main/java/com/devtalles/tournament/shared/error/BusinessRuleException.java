package com.devtalles.tournament.shared.error;

public abstract class BusinessRuleException extends RuntimeException {

	protected BusinessRuleException(String message) {
		super(message);
	}
}
