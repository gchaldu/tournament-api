package com.devtalles.tournament.team.dto;

public record TeamResponse(
	Long id,
	String name,
	Long tournamentId
) {
}
