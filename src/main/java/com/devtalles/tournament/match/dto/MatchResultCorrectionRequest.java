package com.devtalles.tournament.match.dto;

import com.devtalles.tournament.shared.validation.NonNegativeInteger;
import tools.jackson.databind.JsonNode;

public record MatchResultCorrectionRequest(
	@NonNegativeInteger(
		requiredMessage = "Los goles del equipo local son obligatorios",
		integerMessage = "Los goles del equipo local deben ser un número entero",
		nonNegativeMessage = "Los goles del equipo local no pueden ser negativos"
	)
	JsonNode homeGoals,
	@NonNegativeInteger(
		requiredMessage = "Los goles del equipo visitante son obligatorios",
		integerMessage = "Los goles del equipo visitante deben ser un número entero",
		nonNegativeMessage = "Los goles del equipo visitante no pueden ser negativos"
	)
	JsonNode awayGoals
) {
}
