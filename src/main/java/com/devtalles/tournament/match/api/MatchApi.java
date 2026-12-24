package com.devtalles.tournament.match.api;

import java.util.List;

public interface MatchApi {

	List<MatchSummary> listMatchSummaries(Long tournamentId);
}
