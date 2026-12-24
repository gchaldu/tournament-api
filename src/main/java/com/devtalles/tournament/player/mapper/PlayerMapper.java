package com.devtalles.tournament.player.mapper;

import com.devtalles.tournament.player.dto.PlayerRequest;
import com.devtalles.tournament.player.dto.PlayerResponse;
import com.devtalles.tournament.player.model.Player;
import org.springframework.stereotype.Component;

@Component
public class PlayerMapper {

	public Player toEntity(PlayerRequest request, Long teamId) {
		Player player = new Player();
		player.setName(request.name());
		player.setShirtNumber(request.shirtNumber().intValue());
		player.setTeamId(teamId);
		return player;
	}

	public PlayerResponse toResponse(Player player) {
		return new PlayerResponse(
			player.getId(),
			player.getName(),
			player.getShirtNumber(),
			player.getTeamId()
		);
	}
}
