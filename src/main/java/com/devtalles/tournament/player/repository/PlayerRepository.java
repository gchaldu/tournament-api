package com.devtalles.tournament.player.repository;

import com.devtalles.tournament.player.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {

	boolean existsByTeamIdAndShirtNumber(Long teamId, Integer shirtNumber);
}
