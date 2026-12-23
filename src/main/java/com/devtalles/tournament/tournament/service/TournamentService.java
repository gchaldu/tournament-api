package com.devtalles.tournament.tournament.service;

import com.devtalles.tournament.tournament.dto.TournamentRequest;
import com.devtalles.tournament.tournament.dto.TournamentResponse;
import com.devtalles.tournament.tournament.mapper.TournamentMapper;
import com.devtalles.tournament.tournament.model.Tournament;
import com.devtalles.tournament.tournament.repository.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TournamentService {

	private final TournamentRepository tournamentRepository;
	private final TournamentMapper tournamentMapper;

	public TournamentService(TournamentRepository tournamentRepository, TournamentMapper tournamentMapper) {
		this.tournamentRepository = tournamentRepository;
		this.tournamentMapper = tournamentMapper;
	}

	@Transactional
	public TournamentResponse createTournament(TournamentRequest request) {
		Tournament tournament = tournamentMapper.toEntity(request);
		return tournamentMapper.toResponse(tournamentRepository.save(tournament));
	}
}
