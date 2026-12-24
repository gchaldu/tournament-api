package com.devtalles.tournament.match.controller;

import com.devtalles.tournament.match.dto.MatchResponse;
import com.devtalles.tournament.match.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tournaments/{tournamentId}/teams")
public class TeamMatchController {

	private final MatchService matchService;

	public TeamMatchController(MatchService matchService) {
		this.matchService = matchService;
	}

	@GetMapping("/{teamId}/matches")
	public ResponseEntity<List<MatchResponse>> listTeamMatches(
		@PathVariable Long tournamentId,
		@PathVariable Long teamId
	) {
		return ResponseEntity.ok(matchService.listTeamMatches(tournamentId, teamId));
	}
}
