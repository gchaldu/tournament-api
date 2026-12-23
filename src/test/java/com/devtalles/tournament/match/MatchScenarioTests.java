package com.devtalles.tournament.match;

import com.devtalles.tournament.TestcontainersConfiguration;
import com.devtalles.tournament.match.dto.MatchRequest;
import com.devtalles.tournament.match.repository.MatchRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Sql("/db/clean.sql")
class MatchScenarioTests {

	private static final String TOURNAMENTS_URL = "/api/v1/tournaments";
	private static final LocalDate MATCH_DATE = LocalDate.now().minusDays(1);

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private MatchRepository matchRepository;

	@Test
	@DisplayName("E1: Registrar un partido válido en un torneo responde 201")
	void registeringValidMatchReturns201() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		MatchRequest request = new MatchRequest(homeTeamId, awayTeamId, 2, 1, MATCH_DATE);

		registerMatch(tournamentId, request)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.tournamentId").value(tournamentId.intValue()))
			.andExpect(jsonPath("$.homeTeamId").value(homeTeamId.intValue()))
			.andExpect(jsonPath("$.awayTeamId").value(awayTeamId.intValue()))
			.andExpect(jsonPath("$.homeGoals").value(2))
			.andExpect(jsonPath("$.awayGoals").value(1))
			.andExpect(jsonPath("$.date").value(MATCH_DATE.toString()));

		assertThat(matchRepository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("E4: Rechazar un alta en un torneo inexistente responde 404")
	void registeringMatchInNonExistentTournamentReturns404() throws Exception {
		MatchRequest request = new MatchRequest(1L, 2L, 0, 0, MATCH_DATE);

		registerMatch(99L, request)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));

		assertThat(matchRepository.count()).isZero();
	}

	@Test
	@DisplayName("E5: Rechazar un equipo de otro torneo responde 404")
	void registeringMatchWithTeamFromAnotherTournamentReturns404() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long homeTeamId = createTeam(secondTournamentId, "Equipo Verde");
		Long awayTeamId = createTeam(firstTournamentId, "Equipo Rojo");
		MatchRequest request = new MatchRequest(homeTeamId, awayTeamId, 1, 1, MATCH_DATE);

		registerMatch(firstTournamentId, request)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"No existe el equipo con id " + homeTeamId + " en el torneo con id " + firstTournamentId
			));

		assertThat(matchRepository.count()).isZero();
	}

	@Test
	@DisplayName("E6: Rechazar un partido de un equipo contra sí mismo responde 400")
	void registeringMatchWithSameHomeAndAwayTeamReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo Rojo");
		MatchRequest request = new MatchRequest(teamId, teamId, 1, 0, MATCH_DATE);

		registerMatch(tournamentId, request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors.teamSelectionValid").value(
				"Los equipos local y visitante deben ser distintos"
			));

		assertThat(matchRepository.count()).isZero();
	}

	@Test
	@DisplayName("E7: Rechazar goles negativos responde 400")
	void registeringMatchWithNegativeHomeGoalsReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		MatchRequest request = new MatchRequest(homeTeamId, awayTeamId, -1, 0, MATCH_DATE);

		registerMatch(tournamentId, request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors.homeGoals").value(
				"Los goles del equipo local no pueden ser negativos"
			));

		assertThat(matchRepository.count()).isZero();
	}

	@Test
	@DisplayName("E8: Rechazar una fecha futura responde 400")
	void registeringMatchWithFutureDateReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		LocalDate futureDate = LocalDate.now().plusDays(1);
		MatchRequest request = new MatchRequest(homeTeamId, awayTeamId, 1, 0, futureDate);

		registerMatch(tournamentId, request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors.date").value("La fecha no puede ser futura"));

		assertThat(matchRepository.count()).isZero();
	}

	@Test
	@DisplayName("E9: Rechazar un partido repetido responde 409")
	void registeringDuplicateMatchReturns409() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		MatchRequest request = new MatchRequest(homeTeamId, awayTeamId, 2, 1, MATCH_DATE);
		registerMatch(tournamentId, request).andExpect(status().isCreated());
		MatchRequest duplicateRequest = new MatchRequest(homeTeamId, awayTeamId, 0, 0, MATCH_DATE);

		registerMatch(tournamentId, duplicateRequest)
			.andExpect(status().isConflict())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"El torneo con id " + tournamentId
					+ " ya tiene registrado el partido entre el equipo " + homeTeamId
					+ " y el equipo " + awayTeamId
					+ " en la fecha " + MATCH_DATE
			));

		assertThat(matchRepository.count()).isEqualTo(1);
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
