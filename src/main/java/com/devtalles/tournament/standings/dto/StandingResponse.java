package com.devtalles.tournament.standings.dto;

public record StandingResponse(
	Long teamId,
	String teamName,
	Integer matchesPlayed,
	Integer wins,
	Integer draws,
	Integer losses,
	Integer goalsFor,
	Integer goalsAgainst,
	Integer goalDifference,
	Integer points
) {
}
