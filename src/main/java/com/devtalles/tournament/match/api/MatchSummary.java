package com.devtalles.tournament.match.api;

public record MatchSummary(
	Long homeTeamId,
	Long awayTeamId,
	Integer homeGoals,
	Integer awayGoals
) {
}
