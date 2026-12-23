package com.devtalles.tournament.team.controller;

import com.devtalles.tournament.team.dto.TeamRequest;
import com.devtalles.tournament.team.dto.TeamResponse;
import com.devtalles.tournament.team.service.TeamService;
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
@RequestMapping("/api/v1/tournaments/{tournamentId}/teams")
public class TeamController {

	private final TeamService teamService;

	public TeamController(TeamService teamService) {
		this.teamService = teamService;
	}

	@PostMapping
	public ResponseEntity<TeamResponse> createTeam(
		@PathVariable Long tournamentId,
		@Valid @RequestBody TeamRequest request
	) {
		TeamResponse response = teamService.createTeam(tournamentId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<List<TeamResponse>> listTeams(@PathVariable Long tournamentId) {
		return ResponseEntity.ok(teamService.listTeams(tournamentId));
	}
}
