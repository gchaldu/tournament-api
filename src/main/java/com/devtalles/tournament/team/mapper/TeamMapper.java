package com.devtalles.tournament.team.mapper;

import com.devtalles.tournament.team.api.TeamSummary;
import com.devtalles.tournament.team.dto.TeamRequest;
import com.devtalles.tournament.team.dto.TeamResponse;
import com.devtalles.tournament.team.model.Team;
import org.springframework.stereotype.Component;

@Component
public class TeamMapper {

	public Team toEntity(TeamRequest request, Long tournamentId) {
		Team team = new Team();
		team.setName(request.name());
		team.setTournamentId(tournamentId);
		return team;
	}

	public TeamResponse toResponse(Team team) {
		return new TeamResponse(
			team.getId(),
			team.getName(),
			team.getTournamentId()
		);
	}

	public TeamSummary toSummary(Team team) {
		return new TeamSummary(team.getId(), team.getName());
	}
}
