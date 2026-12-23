package com.devtalles.tournament.team.repository;

import com.devtalles.tournament.team.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {

	boolean existsByTournamentIdAndName(Long tournamentId, String name);

	List<Team> findAllByTournamentIdOrderByIdAsc(Long tournamentId);
}
