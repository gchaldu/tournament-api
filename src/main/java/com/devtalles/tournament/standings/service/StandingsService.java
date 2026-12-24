package com.devtalles.tournament.standings.service;

import com.devtalles.tournament.standings.dto.StandingResponse;
import com.devtalles.tournament.standings.mapper.StandingsMapper;
import com.devtalles.tournament.standings.model.Standing;
import com.devtalles.tournament.team.api.TeamQueryApi;
import com.devtalles.tournament.tournament.api.TournamentApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class StandingsService {

	private final TournamentApi tournamentApi;
	private final TeamQueryApi teamQueryApi;
	private final StandingsMapper standingsMapper;

	public StandingsService(
		TournamentApi tournamentApi,
		TeamQueryApi teamQueryApi,
		StandingsMapper standingsMapper
	) {
		this.tournamentApi = tournamentApi;
		this.teamQueryApi = teamQueryApi;
		this.standingsMapper = standingsMapper;
	}

	@Transactional(readOnly = true)
	public List<StandingResponse> getStandings(Long tournamentId) {
		tournamentApi.validateTournamentExists(tournamentId);
		return teamQueryApi.listTeamSummaries(tournamentId).stream()
			.map(team -> new Standing(team.id(), team.name()))
			.sorted(Comparator.comparing(Standing::getTeamId))
			.map(standingsMapper::toResponse)
			.toList();
	}
}
