package com.devtalles.tournament.match.exception;

import com.devtalles.tournament.match.model.Match;
import com.devtalles.tournament.shared.error.BusinessRuleException;

public class MatchAlreadyRegisteredException extends BusinessRuleException {

	public MatchAlreadyRegisteredException(Match match) {
		super("El torneo con id " + match.getTournamentId()
			+ " ya tiene registrado el partido entre el equipo " + match.getHomeTeamId()
			+ " y el equipo " + match.getAwayTeamId()
			+ " en la fecha " + match.getDate());
	}
}
