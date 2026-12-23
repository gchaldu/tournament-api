package com.devtalles.tournament.team.exception;

import com.devtalles.tournament.shared.error.BusinessRuleException;

public class TeamNameAlreadyExistsException extends BusinessRuleException {

	public TeamNameAlreadyExistsException(Long tournamentId, String name) {
		super("El torneo con id " + tournamentId + " ya tiene un equipo con el nombre " + name);
	}
}
