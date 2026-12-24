package com.devtalles.tournament.match.controller;

import com.devtalles.tournament.match.dto.MatchRequest;
import com.devtalles.tournament.match.dto.MatchResponse;
import com.devtalles.tournament.match.dto.MatchResultCorrectionRequest;
import com.devtalles.tournament.match.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tournaments/{tournamentId}/matches")
public class MatchController {

	private final MatchService matchService;

	public MatchController(MatchService matchService) {
		this.matchService = matchService;
	}

	@PostMapping
	public ResponseEntity<MatchResponse> createMatch(
		@PathVariable Long tournamentId,
		@Valid @RequestBody MatchRequest request
	) {
		MatchResponse response = matchService.createMatch(tournamentId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PatchMapping("/{matchId}")
	public ResponseEntity<MatchResponse> correctMatchResult(
		@PathVariable Long tournamentId,
		@PathVariable Long matchId,
		@Valid @RequestBody MatchResultCorrectionRequest request
	) {
		MatchResponse response = matchService.correctMatchResult(tournamentId, matchId, request);
		return ResponseEntity.ok(response);
	}

	@DeleteMapping("/{matchId}")
	public ResponseEntity<Void> deleteMatch(
		@PathVariable Long tournamentId,
		@PathVariable Long matchId
	) {
		matchService.deleteMatch(tournamentId, matchId);
		return ResponseEntity.noContent().build();
	}

	@GetMapping
	public ResponseEntity<List<MatchResponse>> listMatches(@PathVariable Long tournamentId) {
		return ResponseEntity.ok(matchService.listMatches(tournamentId));
	}
}
