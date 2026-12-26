package com.devtalles.tournament.player.exception;

import com.devtalles.tournament.shared.error.BusinessRuleException;

public class PlayerShirtNumberAlreadyExistsException extends BusinessRuleException {

	public PlayerShirtNumberAlreadyExistsException(Long teamId, Integer shirtNumber) {
		super("El equipo con id " + teamId + " ya tiene un jugador con el número " + shirtNumber);
	}
}
