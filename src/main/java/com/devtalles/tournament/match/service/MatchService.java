package com.devtalles.tournament.match.service;

import com.devtalles.tournament.match.api.MatchApi;
import com.devtalles.tournament.match.api.MatchSummary;
import com.devtalles.tournament.match.dto.MatchRequest;
import com.devtalles.tournament.match.dto.MatchResponse;
import com.devtalles.tournament.match.dto.MatchResultCorrectionRequest;
import com.devtalles.tournament.match.exception.MatchAlreadyRegisteredException;
import com.devtalles.tournament.match.exception.MatchNotFoundException;
import com.devtalles.tournament.match.mapper.MatchMapper;
import com.devtalles.tournament.match.model.Match;
import com.devtalles.tournament.match.repository.MatchRepository;
import com.devtalles.tournament.team.api.TeamApi;
import com.devtalles.tournament.tournament.api.TournamentApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MatchService implements MatchApi {

	private final MatchRepository matchRepository;
	private final MatchMapper matchMapper;
	private final TournamentApi tournamentApi;
	private final TeamApi teamApi;

	public MatchService(
		MatchRepository matchRepository,
		MatchMapper matchMapper,
		TournamentApi tournamentApi,
		TeamApi teamApi
	) {
		this.matchRepository = matchRepository;
		this.matchMapper = matchMapper;
		this.tournamentApi = tournamentApi;
		this.teamApi = teamApi;
	}

	@Transactional
	public MatchResponse createMatch(Long tournamentId, MatchRequest request) {
		tournamentApi.validateTournamentExists(tournamentId);
		teamApi.validateTeamExistsInTournament(request.homeTeamId(), tournamentId);
		teamApi.validateTeamExistsInTournament(request.awayTeamId(), tournamentId);
		Match match = matchMapper.toEntity(request, tournamentId);
		validateMatchIsNotRegistered(match);
		return matchMapper.toResponse(matchRepository.save(match));
	}

	@Transactional
	public MatchResponse correctMatchResult(
		Long tournamentId,
		Long matchId,
		MatchResultCorrectionRequest request
	) {
		tournamentApi.validateTournamentExists(tournamentId);
		Match match = matchRepository.findByIdAndTournamentId(matchId, tournamentId)
			.orElseThrow(() -> new MatchNotFoundException(matchId, tournamentId));
		matchMapper.updateResult(match, request);
		return matchMapper.toResponse(match);
	}

	@Transactional
	public void deleteMatch(Long tournamentId, Long matchId) {
		tournamentApi.validateTournamentExists(tournamentId);
		Match match = matchRepository.findByIdAndTournamentId(matchId, tournamentId)
			.orElseThrow(() -> new MatchNotFoundException(matchId, tournamentId));
		matchRepository.delete(match);
	}

	@Transactional(readOnly = true)
	public List<MatchResponse> listMatches(Long tournamentId) {
		tournamentApi.validateTournamentExists(tournamentId);
		return matchRepository.findAllByTournamentIdOrderByDateAscIdAsc(tournamentId).stream()
			.map(matchMapper::toResponse)
			.toList();
	}

	@Transactional(readOnly = true)
	public List<MatchResponse> listTeamMatches(Long tournamentId, Long teamId) {
		tournamentApi.validateTournamentExists(tournamentId);
		teamApi.validateTeamExistsInTournament(teamId, tournamentId);
		return matchRepository.findAllByTournamentIdAndTeamIdOrderByDateAscIdAsc(tournamentId, teamId).stream()
			.map(matchMapper::toResponse)
			.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MatchSummary> listMatchSummaries(Long tournamentId) {
		return matchRepository.findAllByTournamentIdOrderByDateAscIdAsc(tournamentId).stream()
			.map(matchMapper::toSummary)
			.toList();
	}

	private void validateMatchIsNotRegistered(Match match) {
		if (matchRepository.existsDuplicate(match)) {
			throw new MatchAlreadyRegisteredException(match);
		}
	}
}
