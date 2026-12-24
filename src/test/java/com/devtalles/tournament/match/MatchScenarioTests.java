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

	@Test
	@DisplayName("E11: Corregir el resultado de un partido registrado responde 200")
	void correctingRegisteredMatchResultReturns200WithCompleteMatch() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		LocalDate matchDate = LocalDate.of(2026, 7, 10);
		registerMatch(tournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 0, matchDate))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));

		correctMatchResult(tournamentId, 1L, "{\"homeGoals\": 0, \"awayGoals\": 0}")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.tournamentId").value(1))
			.andExpect(jsonPath("$.homeTeamId").value(1))
			.andExpect(jsonPath("$.awayTeamId").value(2))
			.andExpect(jsonPath("$.homeGoals").value(0))
			.andExpect(jsonPath("$.awayGoals").value(0))
			.andExpect(jsonPath("$.date").value("2026-07-10"));
	}

	@Test
	@DisplayName("E12: Rechazar una corrección sin los dos valores de goles responde 400")
	void correctingMatchResultWithoutGoalsReturns400AndKeepsOriginalResult() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		registerMatch(tournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 0, MATCH_DATE))
			.andExpect(status().isCreated());

		correctMatchResult(tournamentId, 1L, "{}")
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("La solicitud contiene datos inválidos"))
			.andExpect(jsonPath("$.errors.homeGoals").value("Los goles del equipo local son obligatorios"))
			.andExpect(jsonPath("$.errors.awayGoals").value("Los goles del equipo visitante son obligatorios"));

		expectOnlyListedMatchResult(tournamentId, 1L, 2, 0);
	}

	@Test
	@DisplayName("E13: Rechazar una corrección con goles negativos responde 400")
	void correctingMatchResultWithNegativeGoalsReturns400AndKeepsOriginalResult() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		registerMatch(tournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 0, MATCH_DATE))
			.andExpect(status().isCreated());

		correctMatchResult(tournamentId, 1L, "{\"homeGoals\": -1, \"awayGoals\": -2}")
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("La solicitud contiene datos inválidos"))
			.andExpect(jsonPath("$.errors.homeGoals").value("Los goles del equipo local no pueden ser negativos"))
			.andExpect(jsonPath("$.errors.awayGoals").value("Los goles del equipo visitante no pueden ser negativos"));

		expectOnlyListedMatchResult(tournamentId, 1L, 2, 0);
	}

	@Test
	@DisplayName("E14: Rechazar una corrección con goles que no son enteros responde 400")
	void correctingMatchResultWithNonIntegerGoalsReturns400AndKeepsOriginalResult() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		registerMatch(tournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 0, MATCH_DATE))
			.andExpect(status().isCreated());

		correctMatchResult(tournamentId, 1L, "{\"homeGoals\": 1.5, \"awayGoals\": \"dos\"}")
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("La solicitud contiene datos inválidos"))
			.andExpect(jsonPath("$.errors.homeGoals").value("Los goles del equipo local deben ser un número entero"))
			.andExpect(jsonPath("$.errors.awayGoals").value("Los goles del equipo visitante deben ser un número entero"));

		expectOnlyListedMatchResult(tournamentId, 1L, 2, 0);
	}

	@Test
	@DisplayName("E15: Rechazar una corrección en un torneo inexistente responde 404")
	void correctingMatchResultInNonExistentTournamentReturns404() throws Exception {
		correctMatchResult(99L, 1L, "{\"homeGoals\": 1, \"awayGoals\": 1}")
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	@Test
	@DisplayName("E16: Rechazar una corrección de un partido inexistente responde 404")
	void correctingNonExistentMatchResultReturns404() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		correctMatchResult(tournamentId, 99L, "{\"homeGoals\": 1, \"awayGoals\": 1}")
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el partido con id 99 en el torneo con id 1"));
	}

	@Test
	@DisplayName("E17: Rechazar una corrección de un partido de otro torneo responde 404")
	void correctingMatchResultFromAnotherTournamentReturns404AndKeepsOriginalResult() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long homeTeamId = createTeam(secondTournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(secondTournamentId, "Equipo Azul");
		registerMatch(secondTournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 0, MATCH_DATE))
			.andExpect(status().isCreated());

		correctMatchResult(firstTournamentId, 1L, "{\"homeGoals\": 1, \"awayGoals\": 1}")
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el partido con id 1 en el torneo con id 1"));

		expectOnlyListedMatchResult(secondTournamentId, 1L, 2, 0);
	}

	@Test
	@DisplayName("E18: Corregir varias veces el resultado de un mismo partido conserva solo la última corrección")
	void correctingMatchResultTwiceReturns200AndKeepsOnlyLatestResult() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		registerMatch(tournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 0, MATCH_DATE))
			.andExpect(status().isCreated());
		correctMatchResult(tournamentId, 1L, "{\"homeGoals\": 1, \"awayGoals\": 1}")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.homeGoals").value(1))
			.andExpect(jsonPath("$.awayGoals").value(1));

		correctMatchResult(tournamentId, 1L, "{\"homeGoals\": 3, \"awayGoals\": 2}")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.homeGoals").value(3))
			.andExpect(jsonPath("$.awayGoals").value(2));

		expectOnlyListedMatchResult(tournamentId, 1L, 3, 2);
	}

	@Test
	@DisplayName("E20: Listar los partidos de un equipo como local y visitante responde 200")
	void listingTeamMatchesReturns200WithHomeAndAwayMatchesOnly() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long teamAId = createTeam(firstTournamentId, "A");
		Long teamBId = createTeam(firstTournamentId, "B");
		Long teamCId = createTeam(firstTournamentId, "C");
		createTeam(firstTournamentId, "D");
		Long teamEId = createTeam(secondTournamentId, "E");
		Long teamFId = createTeam(secondTournamentId, "F");
		registerMatch(firstTournamentId, new MatchRequest(
			teamAId, teamBId, 2, 1, LocalDate.of(2026, 7, 10)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));
		registerMatch(firstTournamentId, new MatchRequest(
			teamCId, teamAId, 0, 3, LocalDate.of(2026, 7, 11)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2));
		registerMatch(firstTournamentId, new MatchRequest(
			teamBId, teamCId, 1, 1, LocalDate.of(2026, 7, 12)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(3));
		registerMatch(secondTournamentId, new MatchRequest(
			teamEId, teamFId, 1, 0, LocalDate.of(2026, 7, 10)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(4));

		listTeamMatches(firstTournamentId, teamAId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].tournamentId").value(1))
			.andExpect(jsonPath("$[0].homeTeamId").value(1))
			.andExpect(jsonPath("$[0].awayTeamId").value(2))
			.andExpect(jsonPath("$[0].homeGoals").value(2))
			.andExpect(jsonPath("$[0].awayGoals").value(1))
			.andExpect(jsonPath("$[0].date").value("2026-07-10"))
			.andExpect(jsonPath("$[1].id").value(2))
			.andExpect(jsonPath("$[1].tournamentId").value(1))
			.andExpect(jsonPath("$[1].homeTeamId").value(3))
			.andExpect(jsonPath("$[1].awayTeamId").value(1))
			.andExpect(jsonPath("$[1].homeGoals").value(0))
			.andExpect(jsonPath("$[1].awayGoals").value(3))
			.andExpect(jsonPath("$[1].date").value("2026-07-11"))
			.andExpect(jsonPath("$[?(@.id == 3)]").isEmpty())
			.andExpect(jsonPath("$[?(@.id == 4)]").isEmpty());
	}

	@Test
	@DisplayName("E21: Ordenar los partidos del equipo por fecha e id responde 200")
	void listingTeamMatchesReturns200OrderedByDateAndId() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamCId = createTeam(tournamentId, "C");
		registerMatch(tournamentId, new MatchRequest(
			teamCId, teamAId, 1, 0, LocalDate.of(2026, 7, 12)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));
		registerMatch(tournamentId, new MatchRequest(
			teamBId, teamAId, 0, 2, LocalDate.of(2026, 7, 10)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2));
		registerMatch(tournamentId, new MatchRequest(
			teamAId, teamCId, 1, 1, LocalDate.of(2026, 7, 10)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(3));

		listTeamMatches(tournamentId, teamAId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(3))
			.andExpect(jsonPath("$[0].id").value(2))
			.andExpect(jsonPath("$[1].id").value(3))
			.andExpect(jsonPath("$[2].id").value(1));
	}

	@Test
	@DisplayName("E22: Listar los partidos de un equipo que todavía no jugó responde 200 con una lista vacía")
	void listingMatchesForTeamWithoutMatchesReturns200AndEmptyList() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamCId = createTeam(tournamentId, "C");
		registerMatch(tournamentId, new MatchRequest(
			teamBId, teamCId, 1, 1, LocalDate.of(2026, 7, 10)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));

		listTeamMatches(tournamentId, teamAId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@DisplayName("E23: Rechazar la consulta en un torneo inexistente responde 404")
	void listingTeamMatchesInNonExistentTournamentReturns404() throws Exception {
		listTeamMatches(99L, 1L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	@Test
	@DisplayName("E24: Rechazar la consulta de un equipo inexistente responde 404")
	void listingMatchesForNonExistentTeamReturns404() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		listTeamMatches(tournamentId, 99L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el equipo con id 99 en el torneo con id 1"));
	}

	@Test
	@DisplayName("E25: Rechazar la consulta de un equipo de otro torneo responde 404")
	void listingMatchesForTeamFromAnotherTournamentReturns404() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long teamAId = createTeam(secondTournamentId, "A");

		listTeamMatches(firstTournamentId, teamAId)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el equipo con id 1 en el torneo con id 1"));
	}

	@Test
	@DisplayName("E26: Eliminar un partido registrado responde 204 sin contenido")
	void deletingRegisteredMatchReturns204WithoutContent() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		registerMatch(tournamentId, new MatchRequest(
			homeTeamId, awayTeamId, 2, 1, LocalDate.of(2026, 7, 10)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));

		deleteMatch(tournamentId, 1L)
			.andExpect(status().isNoContent())
			.andExpect(content().string(""));
	}

	@Test
	@DisplayName("E27: El partido eliminado deja de aparecer en el listado del torneo")
	void deletingMatchRemovesItFromTournamentMatchList() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "A");
		Long teamBId = createTeam(tournamentId, "B");
		Long teamCId = createTeam(tournamentId, "C");
		registerMatch(tournamentId, new MatchRequest(teamAId, teamBId, 2, 1, LocalDate.of(2026, 7, 10)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));
		registerMatch(tournamentId, new MatchRequest(teamAId, teamCId, 1, 0, LocalDate.of(2026, 7, 11)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2));

		deleteMatch(tournamentId, 1L)
			.andExpect(status().isNoContent())
			.andExpect(content().string(""));

		listMatches(tournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(2))
			.andExpect(jsonPath("$[0].tournamentId").value(1))
			.andExpect(jsonPath("$[0].homeTeamId").value(1))
			.andExpect(jsonPath("$[0].awayTeamId").value(3))
			.andExpect(jsonPath("$[0].homeGoals").value(1))
			.andExpect(jsonPath("$[0].awayGoals").value(0))
			.andExpect(jsonPath("$[0].date").value("2026-07-11"))
			.andExpect(jsonPath("$[?(@.id == 1)]").isEmpty());
	}

	@Test
	@DisplayName("E28: Volver a registrar un partido con los mismos equipos y la misma fecha después de eliminarlo")
	void registeringSameTeamsAndDateAfterDeletionReturns201WithNewMatch() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long homeTeamId = createTeam(tournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(tournamentId, "Equipo Azul");
		LocalDate matchDate = LocalDate.of(2026, 7, 10);
		registerMatch(tournamentId, new MatchRequest(homeTeamId, awayTeamId, 2, 1, matchDate))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));

		deleteMatch(tournamentId, 1L)
			.andExpect(status().isNoContent())
			.andExpect(content().string(""));

		registerMatch(tournamentId, new MatchRequest(homeTeamId, awayTeamId, 1, 1, matchDate))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2))
			.andExpect(jsonPath("$.tournamentId").value(1))
			.andExpect(jsonPath("$.homeTeamId").value(1))
			.andExpect(jsonPath("$.awayTeamId").value(2))
			.andExpect(jsonPath("$.homeGoals").value(1))
			.andExpect(jsonPath("$.awayGoals").value(1))
			.andExpect(jsonPath("$.date").value("2026-07-10"));

		listMatches(tournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(2))
			.andExpect(jsonPath("$[0].homeGoals").value(1))
			.andExpect(jsonPath("$[0].awayGoals").value(1));
	}

	@Test
	@DisplayName("E30: Rechazar la eliminación en un torneo inexistente responde 404")
	void deletingMatchInNonExistentTournamentReturns404() throws Exception {
		deleteMatch(99L, 1L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	@Test
	@DisplayName("E31: Rechazar la eliminación de un partido inexistente responde 404")
	void deletingNonExistentMatchReturns404() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		deleteMatch(tournamentId, 99L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"No existe el partido con id 99 en el torneo con id " + tournamentId
			));
	}

	@Test
	@DisplayName("E32: Rechazar la eliminación de un partido de otro torneo responde 404")
	void deletingMatchFromAnotherTournamentReturns404AndKeepsMatch() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long homeTeamId = createTeam(secondTournamentId, "Equipo Rojo");
		Long awayTeamId = createTeam(secondTournamentId, "Equipo Azul");
		registerMatch(secondTournamentId, new MatchRequest(
			homeTeamId, awayTeamId, 2, 1, LocalDate.of(2026, 7, 10)
		))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));

		deleteMatch(firstTournamentId, 1L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"No existe el partido con id 1 en el torneo con id " + firstTournamentId
			));

		listMatches(secondTournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].tournamentId").value(secondTournamentId.intValue()))
			.andExpect(jsonPath("$[0].homeTeamId").value(homeTeamId.intValue()))
			.andExpect(jsonPath("$[0].awayTeamId").value(awayTeamId.intValue()))
			.andExpect(jsonPath("$[0].homeGoals").value(2))
			.andExpect(jsonPath("$[0].awayGoals").value(1))
			.andExpect(jsonPath("$[0].date").value("2026-07-10"));
	}

	private ResultActions listMatches(Long tournamentId) throws Exception {
		return mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/matches"));
	}

	private ResultActions listTeamMatches(Long tournamentId, Long teamId) throws Exception {
		return mockMvc.perform(get(
			TOURNAMENTS_URL + "/" + tournamentId + "/teams/" + teamId + "/matches"
		));
	}

	private ResultActions correctMatchResult(Long tournamentId, Long matchId, String requestBody) throws Exception {
		return mockMvc.perform(patch(TOURNAMENTS_URL + "/" + tournamentId + "/matches/" + matchId)
			.contentType(MediaType.APPLICATION_JSON)
			.content(requestBody));
	}

	private ResultActions deleteMatch(Long tournamentId, Long matchId) throws Exception {
		return mockMvc.perform(delete(TOURNAMENTS_URL + "/" + tournamentId + "/matches/" + matchId));
	}

	private void expectOnlyListedMatchResult(
		Long tournamentId,
		Long matchId,
		int homeGoals,
		int awayGoals
	) throws Exception {
		listMatches(tournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(matchId.intValue()))
			.andExpect(jsonPath("$[0].tournamentId").value(tournamentId.intValue()))
			.andExpect(jsonPath("$[0].homeGoals").value(homeGoals))
			.andExpect(jsonPath("$[0].awayGoals").value(awayGoals));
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
