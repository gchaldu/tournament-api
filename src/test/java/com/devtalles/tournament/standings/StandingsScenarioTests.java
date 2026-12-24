package com.devtalles.tournament.standings;

import com.devtalles.tournament.TestcontainersConfiguration;
import com.devtalles.tournament.match.dto.MatchRequest;
import com.devtalles.tournament.team.dto.TeamRequest;
import com.devtalles.tournament.team.dto.TeamResponse;
import com.devtalles.tournament.tournament.dto.TournamentRequest;
import com.devtalles.tournament.tournament.dto.TournamentResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Sql("/db/clean.sql")
class StandingsScenarioTests {

	private static final String TOURNAMENTS_URL = "/api/v1/tournaments";
	private static final LocalDate MATCH_DATE = LocalDate.now().minusDays(1);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	@DisplayName("E1: Calcular estadísticas y puntos por victorias, empates y derrotas")
	void listingStandingsWithWinsDrawsAndLossesReturns200WithStatisticsAndOrderedRows() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamCId = createTeam(tournamentId, "C");
		Long teamDId = createTeam(tournamentId, "D");
		registerMatch(tournamentId, new MatchRequest(teamAId, teamBId, 2, 0, MATCH_DATE))
			.andExpect(status().isCreated());
		registerMatch(tournamentId, new MatchRequest(teamCId, teamDId, 1, 1, MATCH_DATE))
			.andExpect(status().isCreated());

		ResultActions response = mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(4));

		expectStandingRow(response, 0, 1L, "A", 1, 1, 0, 0, 2, 0, 2, 3);
		expectStandingRow(response, 1, 3L, "C", 1, 0, 1, 0, 1, 1, 0, 1);
		expectStandingRow(response, 2, 4L, "D", 1, 0, 1, 0, 1, 1, 0, 1);
		expectStandingRow(response, 3, 2L, "B", 1, 0, 0, 1, 0, 2, -2, 0);
	}

	@Test
	@DisplayName("E2: Desempatar por diferencia de gol")
	void listingStandingsWithEqualPointsAndGoalsForReturns200OrderedByGoalDifference() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamCId = createTeam(tournamentId, "C");
		Long teamDId = createTeam(tournamentId, "D");
		registerMatch(tournamentId, new MatchRequest(teamAId, teamCId, 2, 1, MATCH_DATE))
			.andExpect(status().isCreated());
		registerMatch(tournamentId, new MatchRequest(teamBId, teamDId, 2, 0, MATCH_DATE))
			.andExpect(status().isCreated());

		ResultActions response = mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(4));

		expectStandingRow(response, 0, teamBId, "B", 1, 1, 0, 0, 2, 0, 2, 3);
		expectStandingRow(response, 1, teamAId, "A", 1, 1, 0, 0, 2, 1, 1, 3);
		expectStandingRow(response, 2, teamCId, "C", 1, 0, 0, 1, 1, 2, -1, 0);
		expectStandingRow(response, 3, teamDId, "D", 1, 0, 0, 1, 0, 2, -2, 0);
	}

	@Test
	@DisplayName("E3: Desempatar por goles a favor")
	void listingStandingsWithEqualPointsAndGoalDifferenceReturns200OrderedByGoalsFor() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamCId = createTeam(tournamentId, "C");
		Long teamDId = createTeam(tournamentId, "D");
		registerMatch(tournamentId, new MatchRequest(teamAId, teamCId, 3, 2, MATCH_DATE))
			.andExpect(status().isCreated());
		registerMatch(tournamentId, new MatchRequest(teamBId, teamDId, 2, 1, MATCH_DATE))
			.andExpect(status().isCreated());

		ResultActions response = mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(4));

		expectStandingRow(response, 0, teamAId, "A", 1, 1, 0, 0, 3, 2, 1, 3);
		expectStandingRow(response, 1, teamBId, "B", 1, 1, 0, 0, 2, 1, 1, 3);
		expectStandingRow(response, 2, teamCId, "C", 1, 0, 0, 1, 2, 3, -1, 0);
		expectStandingRow(response, 3, teamDId, "D", 1, 0, 0, 1, 1, 2, -1, 0);
	}

	@Test
	@DisplayName("E4: Calcular la tabla solo con los equipos y partidos del torneo consultado")
	void listingStandingsForOneOfTwoTournamentsReturns200WithOnlyItsTeamsAndMatches() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long teamAId = createTeam(firstTournamentId, "A");
		Long teamBId = createTeam(firstTournamentId, "B");
		Long teamCId = createTeam(secondTournamentId, "C");
		Long teamDId = createTeam(secondTournamentId, "D");
		registerMatch(firstTournamentId, new MatchRequest(teamAId, teamBId, 1, 0, MATCH_DATE))
			.andExpect(status().isCreated());
		registerMatch(secondTournamentId, new MatchRequest(teamCId, teamDId, 0, 4, MATCH_DATE))
			.andExpect(status().isCreated());

		ResultActions response = mockMvc.perform(get(TOURNAMENTS_URL + "/" + firstTournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(2));

		expectStandingRow(response, 0, teamAId, "A", 1, 1, 0, 0, 1, 0, 1, 3);
		expectStandingRow(response, 1, teamBId, "B", 1, 0, 0, 1, 0, 1, -1, 0);
	}

	@Test
	@DisplayName("E5: Consultar la tabla de un torneo inexistente")
	void listingStandingsForNonExistentTournamentReturns404() throws Exception {
		mockMvc.perform(get(TOURNAMENTS_URL + "/99/standings"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	@Test
	@DisplayName("E6: Incluir equipos que todavía no jugaron")
	void listingStandingsWithTeamsWithoutMatchesReturns200OrderedByIdWithZeroStatistics() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		createTeam(tournamentId, "A");
		createTeam(tournamentId, "B");
		createTeam(tournamentId, "C");

		mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(3))
			.andExpect(jsonPath("$[0].teamId").value(1))
			.andExpect(jsonPath("$[0].teamName").value("A"))
			.andExpect(jsonPath("$[0].matchesPlayed").value(0))
			.andExpect(jsonPath("$[0].wins").value(0))
			.andExpect(jsonPath("$[0].draws").value(0))
			.andExpect(jsonPath("$[0].losses").value(0))
			.andExpect(jsonPath("$[0].goalsFor").value(0))
			.andExpect(jsonPath("$[0].goalsAgainst").value(0))
			.andExpect(jsonPath("$[0].goalDifference").value(0))
			.andExpect(jsonPath("$[0].points").value(0))
			.andExpect(jsonPath("$[0].position").doesNotExist())
			.andExpect(jsonPath("$[1].teamId").value(2))
			.andExpect(jsonPath("$[1].teamName").value("B"))
			.andExpect(jsonPath("$[1].matchesPlayed").value(0))
			.andExpect(jsonPath("$[1].wins").value(0))
			.andExpect(jsonPath("$[1].draws").value(0))
			.andExpect(jsonPath("$[1].losses").value(0))
			.andExpect(jsonPath("$[1].goalsFor").value(0))
			.andExpect(jsonPath("$[1].goalsAgainst").value(0))
			.andExpect(jsonPath("$[1].goalDifference").value(0))
			.andExpect(jsonPath("$[1].points").value(0))
			.andExpect(jsonPath("$[1].position").doesNotExist())
			.andExpect(jsonPath("$[2].teamId").value(3))
			.andExpect(jsonPath("$[2].teamName").value("C"))
			.andExpect(jsonPath("$[2].matchesPlayed").value(0))
			.andExpect(jsonPath("$[2].wins").value(0))
			.andExpect(jsonPath("$[2].draws").value(0))
			.andExpect(jsonPath("$[2].losses").value(0))
			.andExpect(jsonPath("$[2].goalsFor").value(0))
			.andExpect(jsonPath("$[2].goalsAgainst").value(0))
			.andExpect(jsonPath("$[2].goalDifference").value(0))
			.andExpect(jsonPath("$[2].points").value(0))
			.andExpect(jsonPath("$[2].position").doesNotExist());
	}

	@Test
	@DisplayName("E7: Consultar la tabla de un torneo sin equipos")
	void listingStandingsForTournamentWithoutTeamsReturns200AndEmptyList() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@DisplayName("E19: Recalcular los puntos con el resultado corregido")
	void correctingMatchResultReturns200AndRecalculatesStandings() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamCId = createTeam(tournamentId, "C");
		registerMatch(tournamentId, new MatchRequest(teamAId, teamBId, 1, 0, MATCH_DATE))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));
		registerMatch(tournamentId, new MatchRequest(teamAId, teamCId, 2, 1, MATCH_DATE))
			.andExpect(status().isCreated());

		mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].teamId").value(teamAId.intValue()))
			.andExpect(jsonPath("$[0].matchesPlayed").value(2))
			.andExpect(jsonPath("$[0].wins").value(2))
			.andExpect(jsonPath("$[0].points").value(6));

		mockMvc.perform(patch(TOURNAMENTS_URL + "/" + tournamentId + "/matches/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"homeGoals\": 1, \"awayGoals\": 1}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.homeGoals").value(1))
			.andExpect(jsonPath("$.awayGoals").value(1));

		ResultActions response = mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(3));

		expectStandingRow(response, 0, teamAId, "A", 2, 1, 1, 0, 3, 2, 1, 4);
		expectStandingRow(response, 1, teamBId, "B", 1, 0, 1, 0, 1, 1, 0, 1);
		expectStandingRow(response, 2, teamCId, "C", 1, 0, 0, 1, 1, 2, -1, 0);
	}

	@Test
	@DisplayName("E29: La tabla de posiciones deja de contar el partido eliminado")
	void deletingMatchReturns204AndRecalculatesStandingsWithoutIt() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamCId = createTeam(tournamentId, "C");
		registerMatch(tournamentId, new MatchRequest(teamAId, teamBId, 1, 0, MATCH_DATE))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));
		registerMatch(tournamentId, new MatchRequest(teamAId, teamCId, 2, 1, MATCH_DATE))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2));

		mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].teamId").value(teamAId.intValue()))
			.andExpect(jsonPath("$[0].matchesPlayed").value(2))
			.andExpect(jsonPath("$[0].wins").value(2))
			.andExpect(jsonPath("$[0].points").value(6));

		mockMvc.perform(delete(TOURNAMENTS_URL + "/" + tournamentId + "/matches/1"))
			.andExpect(status().isNoContent())
			.andExpect(content().string(""));

		ResultActions response = mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/standings"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(3));

		expectStandingRow(response, 0, teamAId, "A", 1, 1, 0, 0, 2, 1, 1, 3);
		expectStandingRow(response, 1, teamBId, "B", 0, 0, 0, 0, 0, 0, 0, 0);
		expectStandingRow(response, 2, teamCId, "C", 1, 0, 0, 1, 1, 2, -1, 0);
	}

	private static void expectStandingRow(
		ResultActions response,
		int index,
		Long teamId,
		String teamName,
		int matchesPlayed,
		int wins,
		int draws,
		int losses,
		int goalsFor,
		int goalsAgainst,
		int goalDifference,
		int points
	) throws Exception {
		String row = "$[" + index + "]";
		response.andExpect(jsonPath(row + ".teamId").value(teamId.intValue()))
			.andExpect(jsonPath(row + ".teamName").value(teamName))
			.andExpect(jsonPath(row + ".matchesPlayed").value(matchesPlayed))
			.andExpect(jsonPath(row + ".wins").value(wins))
			.andExpect(jsonPath(row + ".draws").value(draws))
			.andExpect(jsonPath(row + ".losses").value(losses))
			.andExpect(jsonPath(row + ".goalsFor").value(goalsFor))
			.andExpect(jsonPath(row + ".goalsAgainst").value(goalsAgainst))
			.andExpect(jsonPath(row + ".goalDifference").value(goalDifference))
			.andExpect(jsonPath(row + ".points").value(points))
			.andExpect(jsonPath(row + ".position").doesNotExist());
	}

	private Long createTournament(String name) throws Exception {
		TournamentRequest request = new TournamentRequest(
			name,
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 7, 20)
		);
		String response = mockMvc.perform(post(TOURNAMENTS_URL)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getContentAsString();

		return objectMapper.readValue(response, TournamentResponse.class).id();
	}

	private Long createTeam(Long tournamentId, String name) throws Exception {
		TeamRequest request = new TeamRequest(name);
		String response = mockMvc.perform(post(TOURNAMENTS_URL + "/" + tournamentId + "/teams")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getContentAsString();

		return objectMapper.readValue(response, TeamResponse.class).id();
	}

	private ResultActions registerMatch(Long tournamentId, MatchRequest request) throws Exception {
		return mockMvc.perform(post(TOURNAMENTS_URL + "/" + tournamentId + "/matches")
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request)));
	}
}
