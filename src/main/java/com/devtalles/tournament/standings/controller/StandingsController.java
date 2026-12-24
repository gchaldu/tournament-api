package com.devtalles.tournament.standings.controller;

import com.devtalles.tournament.standings.dto.StandingResponse;
import com.devtalles.tournament.standings.service.StandingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tournaments/{tournamentId}/standings")
public class StandingsController {

	private final StandingsService standingsService;

	public StandingsController(StandingsService standingsService) {
		this.standingsService = standingsService;
	}

	@GetMapping
	public ResponseEntity<List<StandingResponse>> getStandings(@PathVariable Long tournamentId) {
		return ResponseEntity.ok(standingsService.getStandings(tournamentId));
	}
}
