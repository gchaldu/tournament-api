package com.devtalles.tournament.tournament.mapper;

import com.devtalles.tournament.tournament.dto.TournamentRequest;
import com.devtalles.tournament.tournament.dto.TournamentResponse;
import com.devtalles.tournament.tournament.model.Tournament;
import org.springframework.stereotype.Component;

@Component
public class TournamentMapper {

	public Tournament toEntity(TournamentRequest request) {
		Tournament tournament = new Tournament();
		tournament.setName(request.name());
		tournament.setStartDate(request.startDate());
		tournament.setEndDate(request.endDate());
		return tournament;
	}

	public TournamentResponse toResponse(Tournament tournament) {
		return new TournamentResponse(
			tournament.getId(),
			tournament.getName(),
			tournament.getStartDate(),
			tournament.getEndDate()
		);
	}
}
