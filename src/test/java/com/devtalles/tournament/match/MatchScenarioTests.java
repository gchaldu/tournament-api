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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
	@DisplayName("E2: Listar los partidos de un torneo responde 200 filtrados y ordenados por fecha e id")
	void listingRegisteredMatchesReturns200FilteredByTournamentAndOrderedByDateAndId() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long homeTeamId = createTeam(firstTournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(firstTournamentId, "Equipo Azul");
		Long otherHomeTeamId = createTeam(secondTournamentId, "Equipo Verde");
		Long otherAwayTeamId = createTeam(secondTournamentId, "Equipo Amarillo");
		LocalDate olderMatchDate = MATCH_DATE.minusDays(2);
		registerMatch(firstTournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 1, MATCH_DATE))
			.andExpect(status().isCreated());
		registerMatch(secondTournamentId, new MatchRequest(otherHomeTeamId, otherAwayTeamId, 1, 0, olderMatchDate))
			.andExpect(status().isCreated());
		registerMatch(firstTournamentId, new MatchRequest(homeTeamId, awayTeamId, 0, 0, olderMatchDate))
			.andExpect(status().isCreated());
		registerMatch(firstTournamentId, new MatchRequest(awayTeamId, homeTeamId, 3, 2, olderMatchDate))
			.andExpect(status().isCreated());

		listMatches(firstTournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(3))
			.andExpect(jsonPath("$[0].id").value(3))
			.andExpect(jsonPath("$[0].tournamentId").value(firstTournamentId.intValue()))
			.andExpect(jsonPath("$[0].homeTeamId").value(homeTeamId.intValue()))
			.andExpect(jsonPath("$[0].awayTeamId").value(awayTeamId.intValue()))
			.andExpect(jsonPath("$[0].homeGoals").value(0))
			.andExpect(jsonPath("$[0].awayGoals").value(0))
			.andExpect(jsonPath("$[0].date").value(olderMatchDate.toString()))
			.andExpect(jsonPath("$[1].id").value(4))
			.andExpect(jsonPath("$[1].tournamentId").value(firstTournamentId.intValue()))
			.andExpect(jsonPath("$[1].homeTeamId").value(awayTeamId.intValue()))
			.andExpect(jsonPath("$[1].awayTeamId").value(homeTeamId.intValue()))
			.andExpect(jsonPath("$[1].homeGoals").value(3))
			.andExpect(jsonPath("$[1].awayGoals").value(2))
			.andExpect(jsonPath("$[1].date").value(olderMatchDate.toString()))
			.andExpect(jsonPath("$[2].id").value(1))
			.andExpect(jsonPath("$[2].tournamentId").value(firstTournamentId.intValue()))
			.andExpect(jsonPath("$[2].homeTeamId").value(homeTeamId.intValue()))
			.andExpect(jsonPath("$[2].awayTeamId").value(awayTeamId.intValue()))
			.andExpect(jsonPath("$[2].homeGoals").value(2))
			.andExpect(jsonPath("$[2].awayGoals").value(1))
			.andExpect(jsonPath("$[2].date").value(MATCH_DATE.toString()));
	}

	@Test
	@DisplayName("E3: Listar los partidos de un torneo sin registros responde 200 con una lista vacía")
	void listingMatchesWithoutRegistrationsReturns200AndEmptyList() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		listMatches(tournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(0));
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

	@Test
	@DisplayName("E10: Listar los partidos de un torneo inexistente responde 404")
	void listingMatchesInNonExistentTournamentReturns404() throws Exception {
		listMatches(99L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	private ResultActions listMatches(Long tournamentId) throws Exception {
		return mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/matches"));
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
