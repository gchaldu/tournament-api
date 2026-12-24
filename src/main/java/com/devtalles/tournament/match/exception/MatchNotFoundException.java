package com.devtalles.tournament.match.exception;

import com.devtalles.tournament.shared.error.NotFoundException;

public class MatchNotFoundException extends NotFoundException {

	public MatchNotFoundException(Long matchId, Long tournamentId) {
		super("No existe el partido con id " + matchId + " en el torneo con id " + tournamentId);
	}
}
