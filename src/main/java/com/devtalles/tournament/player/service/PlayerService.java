package com.devtalles.tournament.player.service;

import com.devtalles.tournament.player.dto.PlayerRequest;
import com.devtalles.tournament.player.dto.PlayerResponse;
import com.devtalles.tournament.player.exception.PlayerShirtNumberAlreadyExistsException;
import com.devtalles.tournament.player.mapper.PlayerMapper;
import com.devtalles.tournament.player.model.Player;
import com.devtalles.tournament.player.repository.PlayerRepository;
import com.devtalles.tournament.team.api.TeamApi;
import com.devtalles.tournament.tournament.api.TournamentApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlayerService {

	private final PlayerRepository playerRepository;
	private final PlayerMapper playerMapper;
	private final TournamentApi tournamentApi;
	private final TeamApi teamApi;

	public PlayerService(
		PlayerRepository playerRepository,
		PlayerMapper playerMapper,
		TournamentApi tournamentApi,
		TeamApi teamApi
	) {
		this.playerRepository = playerRepository;
		this.playerMapper = playerMapper;
		this.tournamentApi = tournamentApi;
		this.teamApi = teamApi;
	}

	@Transactional
	public PlayerResponse createPlayer(Long tournamentId, Long teamId, PlayerRequest request) {
		tournamentApi.validateTournamentExists(tournamentId);
		teamApi.validateTeamExistsInTournament(teamId, tournamentId);
		Player player = playerMapper.toEntity(request, teamId);
		validateShirtNumberIsAvailable(teamId, player.getShirtNumber());
		return playerMapper.toResponse(playerRepository.save(player));
	}

	@Transactional(readOnly = true)
	public List<PlayerResponse> listPlayers(Long tournamentId, Long teamId) {
		tournamentApi.validateTournamentExists(tournamentId);
		teamApi.validateTeamExistsInTournament(teamId, tournamentId);
		return playerRepository.findAllByTeamIdOrderByShirtNumberAsc(teamId).stream()
			.map(playerMapper::toResponse)
			.toList();
	}

	private void validateShirtNumberIsAvailable(Long teamId, Integer shirtNumber) {
		if (playerRepository.existsByTeamIdAndShirtNumber(teamId, shirtNumber)) {
			throw new PlayerShirtNumberAlreadyExistsException(teamId, shirtNumber);
		}
	}
}
