package com.devtalles.tournament.tournament.service;

import com.devtalles.tournament.tournament.api.TournamentApi;
import com.devtalles.tournament.tournament.dto.TournamentRequest;
import com.devtalles.tournament.tournament.dto.TournamentResponse;
import com.devtalles.tournament.tournament.exception.TournamentNotFoundException;
import com.devtalles.tournament.tournament.mapper.TournamentMapper;
import com.devtalles.tournament.tournament.model.Tournament;
import com.devtalles.tournament.tournament.repository.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TournamentService implements TournamentApi {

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

	@Transactional(readOnly = true)
	public List<TournamentResponse> listTournaments() {
		return tournamentRepository.findAllByOrderByIdAsc().stream()
			.map(tournamentMapper::toResponse)
			.toList();
	}

	@Transactional(readOnly = true)
	public TournamentResponse findTournament(Long id) {
		return tournamentRepository.findById(id)
			.map(tournamentMapper::toResponse)
			.orElseThrow(() -> new TournamentNotFoundException(id));
	}

	@Override
	@Transactional(readOnly = true)
	public void validateTournamentExists(Long id) {
		if (!tournamentRepository.existsById(id)) {
			throw new TournamentNotFoundException(id);
		}
	}
}
