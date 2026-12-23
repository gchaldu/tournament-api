package com.devtalles.tournament.team.exception;

import com.devtalles.tournament.shared.error.NotFoundException;

public class TeamNotFoundException extends NotFoundException {

	public TeamNotFoundException(Long teamId, Long tournamentId) {
		super("No existe el equipo con id " + teamId + " en el torneo con id " + tournamentId);
	}
}
