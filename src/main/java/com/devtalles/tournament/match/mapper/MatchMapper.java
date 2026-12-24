package com.devtalles.tournament.match.mapper;

import com.devtalles.tournament.match.api.MatchSummary;
import com.devtalles.tournament.match.dto.MatchRequest;
import com.devtalles.tournament.match.dto.MatchResponse;
import com.devtalles.tournament.match.dto.MatchResultCorrectionRequest;
import com.devtalles.tournament.match.model.Match;
import org.springframework.stereotype.Component;

@Component
public class MatchMapper {

	public Match toEntity(MatchRequest request, Long tournamentId) {
		Match match = new Match();
		match.setTournamentId(tournamentId);
		match.setHomeTeamId(request.homeTeamId());
		match.setAwayTeamId(request.awayTeamId());
		match.setHomeGoals(request.homeGoals());
		match.setAwayGoals(request.awayGoals());
		match.setDate(request.date());
		return match;
	}

	public void updateResult(Match match, MatchResultCorrectionRequest request) {
		match.setHomeGoals(request.homeGoals().intValue());
		match.setAwayGoals(request.awayGoals().intValue());
	}

	public MatchResponse toResponse(Match match) {
		return new MatchResponse(
			match.getId(),
			match.getTournamentId(),
			match.getHomeTeamId(),
			match.getAwayTeamId(),
			match.getHomeGoals(),
			match.getAwayGoals(),
			match.getDate()
		);
	}

	public MatchSummary toSummary(Match match) {
		return new MatchSummary(
			match.getHomeTeamId(),
			match.getAwayTeamId(),
			match.getHomeGoals(),
			match.getAwayGoals()
		);
	}
}
