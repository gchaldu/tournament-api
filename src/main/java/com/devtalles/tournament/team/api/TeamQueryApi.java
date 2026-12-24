package com.devtalles.tournament.team.api;

import java.util.List;

public interface TeamQueryApi {

	List<TeamSummary> listTeamSummaries(Long tournamentId);
}
