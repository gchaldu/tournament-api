package com.devtalles.tournament.player.dto;

import com.devtalles.tournament.shared.validation.IntegerInRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.JsonNode;

public record PlayerRequest(
	@NotBlank(message = "El nombre no debe estar vacío")
	@Size(max = MAX_NAME_LENGTH, message = "El nombre no debe superar los 100 caracteres")
	String name,
	@IntegerInRange(
		min = MIN_SHIRT_NUMBER,
		max = MAX_SHIRT_NUMBER,
		requiredMessage = "El número de camiseta es obligatorio",
		integerMessage = "El número de camiseta debe ser un número entero",
		rangeMessage = "El número de camiseta debe estar entre 1 y 99"
	)
	JsonNode shirtNumber
) {

	static final int MAX_NAME_LENGTH = 100;
	static final int MIN_SHIRT_NUMBER = 1;
	static final int MAX_SHIRT_NUMBER = 99;
}
