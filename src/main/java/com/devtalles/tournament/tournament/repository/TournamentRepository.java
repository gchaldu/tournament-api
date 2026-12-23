package com.devtalles.tournament.tournament.repository;

import com.devtalles.tournament.tournament.model.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {

	List<Tournament> findAllByOrderByIdAsc();
}
