package com.devtalles.tournament.match.repository;

import com.devtalles.tournament.match.model.Match;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

	List<Match> findAllByTournamentIdOrderByDateAscIdAsc(Long tournamentId);

	default boolean existsDuplicate(Match match) {
		ExampleMatcher matcher = ExampleMatcher.matching()
			.withIgnorePaths("id", "homeGoals", "awayGoals");
		return exists(Example.of(match, matcher));
	}
}
