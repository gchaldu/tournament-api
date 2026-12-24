package com.devtalles.tournament.team.service;

import com.devtalles.tournament.team.api.TeamApi;
import com.devtalles.tournament.team.api.TeamQueryApi;
import com.devtalles.tournament.team.api.TeamSummary;
import com.devtalles.tournament.team.dto.TeamRequest;
import com.devtalles.tournament.team.dto.TeamResponse;
import com.devtalles.tournament.team.exception.TeamNameAlreadyExistsException;
import com.devtalles.tournament.team.exception.TeamNotFoundException;
import com.devtalles.tournament.team.mapper.TeamMapper;
import com.devtalles.tournament.team.model.Team;
import com.devtalles.tournament.team.repository.TeamRepository;
import com.devtalles.tournament.tournament.api.TournamentApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeamService implements TeamApi, TeamQueryApi {

	private final TeamRepository teamRepository;
	private final TeamMapper teamMapper;
	private final TournamentApi tournamentApi;

	public TeamService(TeamRepository teamRepository, TeamMapper teamMapper, TournamentApi tournamentApi) {
		this.teamRepository = teamRepository;
		this.teamMapper = teamMapper;
		this.tournamentApi = tournamentApi;
	}

	@Transactional
	public TeamResponse createTeam(Long tournamentId, TeamRequest request) {
		tournamentApi.validateTournamentExists(tournamentId);
		validateTeamNameIsAvailable(tournamentId, request.name());
		Team team = teamMapper.toEntity(request, tournamentId);
		return teamMapper.toResponse(teamRepository.save(team));
	}

	@Transactional(readOnly = true)
	public List<TeamResponse> listTeams(Long tournamentId) {
		tournamentApi.validateTournamentExists(tournamentId);
		return teamRepository.findAllByTournamentIdOrderByIdAsc(tournamentId).stream()
			.map(teamMapper::toResponse)
			.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<TeamSummary> listTeamSummaries(Long tournamentId) {
		return teamRepository.findAllByTournamentIdOrderByIdAsc(tournamentId).stream()
			.map(teamMapper::toSummary)
			.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public void validateTeamExistsInTournament(Long id, Long tournamentId) {
		if (!teamRepository.existsByIdAndTournamentId(id, tournamentId)) {
			throw new TeamNotFoundException(id, tournamentId);
		}
	}

	private void validateTeamNameIsAvailable(Long tournamentId, String name) {
		if (teamRepository.existsByTournamentIdAndName(tournamentId, name)) {
			throw new TeamNameAlreadyExistsException(tournamentId, name);
		}
	}
}
