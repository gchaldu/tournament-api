package com.devtalles.tournament.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TeamRequest(
	@NotBlank(message = "El nombre no debe estar vacío")
	@Size(max = MAX_NAME_LENGTH, message = "El nombre no debe superar los 100 caracteres")
	String name
) {

	static final int MAX_NAME_LENGTH = 100;
}
