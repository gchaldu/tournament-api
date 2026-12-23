package com.devtalles.tournament.match.service;

import com.devtalles.tournament.match.dto.MatchRequest;
import com.devtalles.tournament.match.dto.MatchResponse;
import com.devtalles.tournament.match.exception.MatchAlreadyRegisteredException;
import com.devtalles.tournament.match.mapper.MatchMapper;
import com.devtalles.tournament.match.model.Match;
import com.devtalles.tournament.match.repository.MatchRepository;
import com.devtalles.tournament.team.api.TeamApi;
import com.devtalles.tournament.tournament.api.TournamentApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchService {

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

	private void validateMatchIsNotRegistered(Match match) {
		if (matchRepository.existsDuplicate(match)) {
			throw new MatchAlreadyRegisteredException(match);
		}
	}
}
