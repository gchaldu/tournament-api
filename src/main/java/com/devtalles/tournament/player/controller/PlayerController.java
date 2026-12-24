package com.devtalles.tournament.player.controller;

import com.devtalles.tournament.player.dto.PlayerRequest;
import com.devtalles.tournament.player.dto.PlayerResponse;
import com.devtalles.tournament.player.service.PlayerService;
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
@RequestMapping("/api/v1/tournaments/{tournamentId}/teams/{teamId}/players")
public class PlayerController {

	private final PlayerService playerService;

	public PlayerController(PlayerService playerService) {
		this.playerService = playerService;
	}

	@PostMapping
	public ResponseEntity<PlayerResponse> createPlayer(
		@PathVariable Long tournamentId,
		@PathVariable Long teamId,
		@Valid @RequestBody PlayerRequest request
	) {
		PlayerResponse response = playerService.createPlayer(tournamentId, teamId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<List<PlayerResponse>> listPlayers(
		@PathVariable Long tournamentId,
		@PathVariable Long teamId
	) {
		return ResponseEntity.ok(playerService.listPlayers(tournamentId, teamId));
	}
}
