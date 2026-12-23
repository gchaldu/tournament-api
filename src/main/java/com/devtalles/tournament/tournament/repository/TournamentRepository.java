package com.devtalles.tournament.tournament.repository;

import com.devtalles.tournament.tournament.model.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
}
