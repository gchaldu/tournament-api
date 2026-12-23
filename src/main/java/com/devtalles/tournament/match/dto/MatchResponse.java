package com.devtalles.tournament.match.dto;

import java.time.LocalDate;

public record MatchResponse(
	Long id,
	Long tournamentId,
	Long homeTeamId,
	Long awayTeamId,
	Integer homeGoals,
	Integer awayGoals,
	LocalDate date
) {
}
