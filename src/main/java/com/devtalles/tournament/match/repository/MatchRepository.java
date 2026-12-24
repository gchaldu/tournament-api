package com.devtalles.tournament.match.repository;

import com.devtalles.tournament.match.model.Match;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

	List<Match> findAllByTournamentIdOrderByDateAscIdAsc(Long tournamentId);

	@Query("""
		SELECT m
		FROM Match m
		WHERE m.tournamentId = :tournamentId
		AND (m.homeTeamId = :teamId OR m.awayTeamId = :teamId)
		ORDER BY m.date ASC, m.id ASC
		""")
	List<Match> findAllByTournamentIdAndTeamIdOrderByDateAscIdAsc(
		@Param("tournamentId") Long tournamentId,
		@Param("teamId") Long teamId
	);

	Optional<Match> findByIdAndTournamentId(Long id, Long tournamentId);

	default boolean existsDuplicate(Match match) {
		ExampleMatcher matcher = ExampleMatcher.matching()
			.withIgnorePaths("id", "homeGoals", "awayGoals");
		return exists(Example.of(match, matcher));
	}
}
