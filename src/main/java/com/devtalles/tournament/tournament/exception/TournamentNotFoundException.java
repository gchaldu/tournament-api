package com.devtalles.tournament.tournament.exception;

import com.devtalles.tournament.shared.error.NotFoundException;

public class TournamentNotFoundException extends NotFoundException {

	public TournamentNotFoundException(Long id) {
		super("No existe el torneo con id " + id);
	}
}
