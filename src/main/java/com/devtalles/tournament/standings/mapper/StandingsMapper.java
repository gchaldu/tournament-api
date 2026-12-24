package com.devtalles.tournament.standings.mapper;

import com.devtalles.tournament.standings.dto.StandingResponse;
import com.devtalles.tournament.standings.model.Standing;
import org.springframework.stereotype.Component;

@Component
public class StandingsMapper {

	public StandingResponse toResponse(Standing standing) {
		return new StandingResponse(
			standing.getTeamId(),
			standing.getTeamName(),
			standing.getMatchesPlayed(),
			standing.getWins(),
			standing.getDraws(),
			standing.getLosses(),
			standing.getGoalsFor(),
			standing.getGoalsAgainst(),
			standing.getGoalDifference(),
			standing.getPoints()
		);
	}
}
