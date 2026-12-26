package com.devtalles.tournament.player.dto;

public record PlayerResponse(
	Long id,
	String name,
	Integer shirtNumber,
	Long teamId
) {
}
