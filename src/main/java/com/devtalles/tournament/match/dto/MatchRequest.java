package com.devtalles.tournament.match.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record MatchRequest(
	@NotNull(message = "El equipo local es obligatorio")
	Long homeTeamId,
	@NotNull(message = "El equipo visitante es obligatorio")
	Long awayTeamId,
	@NotNull(message = "Los goles del equipo local son obligatorios")
	@PositiveOrZero(message = "Los goles del equipo local no pueden ser negativos")
	Integer homeGoals,
	@NotNull(message = "Los goles del equipo visitante son obligatorios")
	@PositiveOrZero(message = "Los goles del equipo visitante no pueden ser negativos")
	Integer awayGoals,
	@NotNull(message = "La fecha es obligatoria")
	@PastOrPresent(message = "La fecha no puede ser futura")
	LocalDate date
) {

	@AssertTrue(message = "Los equipos local y visitante deben ser distintos")
	public boolean isTeamSelectionValid() {
		return homeTeamId == null || awayTeamId == null || !homeTeamId.equals(awayTeamId);
	}
}
