package com.devtalles.tournament.tournament.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TournamentRequest(
	@NotBlank(message = "El nombre no debe estar vacío")
	@Size(max = MAX_NAME_LENGTH, message = "El nombre no debe superar los 100 caracteres")
	String name,
	@NotNull(message = "La fecha de inicio es obligatoria")
	LocalDate startDate,
	@NotNull(message = "La fecha de fin es obligatoria")
	LocalDate endDate
) {

	static final int MAX_NAME_LENGTH = 100;

	@AssertTrue(message = "La fecha de fin no puede ser anterior a la fecha de inicio")
	public boolean isEndDateValid() {
		return startDate == null || endDate == null || !endDate.isBefore(startDate);
	}
}
