package com.devtalles.tournament.tournament.dto;

import java.time.LocalDate;

public record TournamentResponse(
	Long id,
	String name,
	LocalDate startDate,
	LocalDate endDate
) {
}
