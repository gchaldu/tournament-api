package com.devtalles.tournament.player.repository;

import com.devtalles.tournament.player.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {

	boolean existsByTeamIdAndShirtNumber(Long teamId, Integer shirtNumber);

	List<Player> findAllByTeamIdOrderByShirtNumberAsc(Long teamId);
}
