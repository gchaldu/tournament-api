package com.devtalles.tournament.tournament.controller;

import com.devtalles.tournament.tournament.dto.TournamentRequest;
import com.devtalles.tournament.tournament.dto.TournamentResponse;
import com.devtalles.tournament.tournament.service.TournamentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tournaments")
public class TournamentController {

	private final TournamentService tournamentService;

	public TournamentController(TournamentService tournamentService) {
		this.tournamentService = tournamentService;
	}

	@PostMapping
	public ResponseEntity<TournamentResponse> createTournament(@Valid @RequestBody TournamentRequest request) {
		TournamentResponse response = tournamentService.createTournament(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<List<TournamentResponse>> listTournaments() {
		return ResponseEntity.ok(tournamentService.listTournaments());
	}

	@GetMapping("/{id}")
	public ResponseEntity<TournamentResponse> findTournament(@PathVariable Long id) {
		return ResponseEntity.ok(tournamentService.findTournament(id));
	}
}
