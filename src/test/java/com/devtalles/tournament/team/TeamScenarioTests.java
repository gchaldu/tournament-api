package com.devtalles.tournament.team;

import com.devtalles.tournament.TestcontainersConfiguration;
import com.devtalles.tournament.team.dto.TeamRequest;
import com.devtalles.tournament.team.repository.TeamRepository;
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
class TeamScenarioTests {

	private static final String TOURNAMENTS_URL = "/api/v1/tournaments";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TeamRepository teamRepository;

	@Test
	@DisplayName("E1: Registrar un equipo válido en un torneo responde 201")
	void registeringValidTeamReturns201() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		TeamRequest request = new TeamRequest("Equipo Rojo");

		registerTeam(tournamentId, request)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.name").value("Equipo Rojo"))
			.andExpect(jsonPath("$.tournamentId").value(tournamentId.intValue()));

		assertThat(teamRepository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("E4: Rechazar un alta sin nombre responde 400")
	void registeringTeamWithoutNameReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		TeamRequest request = new TeamRequest("   ");

		registerTeam(tournamentId, request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors.name").exists());

		assertThat(teamRepository.count()).isZero();
	}

	@Test
	@DisplayName("E5: Rechazar un nombre repetido en el mismo torneo responde 409")
	void registeringTeamWithDuplicateNameInSameTournamentReturns409() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		TeamRequest request = new TeamRequest("Equipo Rojo");
		registerTeam(tournamentId, request).andExpect(status().isCreated());

		registerTeam(tournamentId, request)
			.andExpect(status().isConflict())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"El torneo con id " + tournamentId + " ya tiene un equipo con el nombre Equipo Rojo"
			));

		assertThat(teamRepository.count()).isEqualTo(1);
	}

	@Test
	@DisplayName("E6: Rechazar un alta en un torneo inexistente responde 404")
	void registeringTeamInNonExistentTournamentReturns404() throws Exception {
		Long tournamentId = 99L;
		TeamRequest request = new TeamRequest("Equipo Rojo");

		registerTeam(tournamentId, request)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));

		assertThat(teamRepository.count()).isZero();
	}

	@Test
	@DisplayName("E8: Registrar el mismo nombre en otro torneo responde 201")
	void registeringSameTeamNameInAnotherTournamentReturns201() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		TeamRequest request = new TeamRequest("Equipo Rojo");
		registerTeam(firstTournamentId, request).andExpect(status().isCreated());

		registerTeam(secondTournamentId, request)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.name").value("Equipo Rojo"))
			.andExpect(jsonPath("$.tournamentId").value(secondTournamentId.intValue()));

		assertThat(teamRepository.count()).isEqualTo(2);
	}

	@Test
	@DisplayName("E2: Listar los equipos de un torneo responde 200 ordenados por id")
	void listingRegisteredTeamsReturns200FilteredByTournamentAndOrderedById() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		registerTeam(firstTournamentId, new TeamRequest("Equipo Rojo")).andExpect(status().isCreated());
		registerTeam(secondTournamentId, new TeamRequest("Equipo Verde")).andExpect(status().isCreated());
		registerTeam(firstTournamentId, new TeamRequest("Equipo Azul")).andExpect(status().isCreated());

		listTeams(firstTournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].name").value("Equipo Rojo"))
			.andExpect(jsonPath("$[0].tournamentId").value(firstTournamentId.intValue()))
			.andExpect(jsonPath("$[1].id").value(3))
			.andExpect(jsonPath("$[1].name").value("Equipo Azul"))
			.andExpect(jsonPath("$[1].tournamentId").value(firstTournamentId.intValue()));
	}

	@Test
	@DisplayName("E3: Listar los equipos de un torneo sin registros responde 200 con una lista vacía")
	void listingTeamsWithoutRegistrationsReturns200AndEmptyList() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		listTeams(tournamentId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@DisplayName("E7: Listar los equipos de un torneo inexistente responde 404")
	void listingTeamsInNonExistentTournamentReturns404() throws Exception {
		listTeams(99L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	private ResultActions listTeams(Long tournamentId) throws Exception {
		return mockMvc.perform(get(TOURNAMENTS_URL + "/" + tournamentId + "/teams"));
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

	private ResultActions registerTeam(Long tournamentId, TeamRequest request) throws Exception {
		return mockMvc.perform(post(TOURNAMENTS_URL + "/" + tournamentId + "/teams")
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request)));
	}
}
