package com.devtalles.tournament.standings;

import com.devtalles.tournament.TestcontainersConfiguration;
import com.devtalles.tournament.team.dto.TeamRequest;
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
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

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

	private void createTeam(Long tournamentId, String name) throws Exception {
		TeamRequest request = new TeamRequest(name);
		mockMvc.perform(post(TOURNAMENTS_URL + "/" + tournamentId + "/teams")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated());
	}
}
