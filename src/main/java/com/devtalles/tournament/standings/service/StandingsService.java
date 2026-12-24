package com.devtalles.tournament.standings.service;

import com.devtalles.tournament.match.api.MatchApi;
import com.devtalles.tournament.match.api.MatchSummary;
import com.devtalles.tournament.standings.dto.StandingResponse;
import com.devtalles.tournament.standings.mapper.StandingsMapper;
import com.devtalles.tournament.standings.model.Standing;
import com.devtalles.tournament.team.api.TeamQueryApi;
import com.devtalles.tournament.tournament.api.TournamentApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StandingsService {

	private static final Comparator<Standing> STANDING_ORDER = Comparator
		.comparing(Standing::getPoints, Comparator.reverseOrder())
		.thenComparing(Standing::getGoalDifference, Comparator.reverseOrder())
		.thenComparing(Standing::getGoalsFor, Comparator.reverseOrder())
		.thenComparing(Standing::getTeamId);

	private final TournamentApi tournamentApi;
	private final TeamQueryApi teamQueryApi;
	private final MatchApi matchApi;
	private final StandingsMapper standingsMapper;

	public StandingsService(
		TournamentApi tournamentApi,
		TeamQueryApi teamQueryApi,
		MatchApi matchApi,
		StandingsMapper standingsMapper
	) {
		this.tournamentApi = tournamentApi;
		this.teamQueryApi = teamQueryApi;
		this.matchApi = matchApi;
		this.standingsMapper = standingsMapper;
	}

	@Transactional(readOnly = true)
	public List<StandingResponse> getStandings(Long tournamentId) {
		tournamentApi.validateTournamentExists(tournamentId);
		Map<Long, Standing> standingsByTeamId = teamQueryApi.listTeamSummaries(tournamentId).stream()
			.map(team -> new Standing(team.id(), team.name()))
			.collect(Collectors.toMap(Standing::getTeamId, standing -> standing));
		matchApi.listMatchSummaries(tournamentId)
			.forEach(match -> recordMatch(standingsByTeamId, match));
		return standingsByTeamId.values().stream()
			.sorted(STANDING_ORDER)
			.map(standingsMapper::toResponse)
			.toList();
	}

	private void recordMatch(Map<Long, Standing> standingsByTeamId, MatchSummary match) {
		standingsByTeamId.get(match.homeTeamId()).recordMatch(match.homeGoals(), match.awayGoals());
		standingsByTeamId.get(match.awayTeamId()).recordMatch(match.awayGoals(), match.homeGoals());
	}
}
