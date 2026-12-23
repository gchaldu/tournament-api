package com.devtalles.tournament.tournament;

import com.devtalles.tournament.TestcontainersConfiguration;
import com.devtalles.tournament.tournament.dto.TournamentRequest;
import com.devtalles.tournament.tournament.repository.TournamentRepository;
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
class TournamentScenarioTests {

	private static final String TOURNAMENTS_URL = "/api/v1/tournaments";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private TournamentRepository tournamentRepository;

	@Test
	@DisplayName("E1: Registrar un torneo válido responde 201")
	void registeringValidTournamentReturns201() throws Exception {
		TournamentRequest request = new TournamentRequest(
			"Copa Apertura",
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 7, 20)
		);

		registerTournament(request)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.name").value("Copa Apertura"))
			.andExpect(jsonPath("$.startDate").value("2026-07-01"))
			.andExpect(jsonPath("$.endDate").value("2026-07-20"));
	}

	@Test
	@DisplayName("E2: Rechazar un alta sin nombre responde 400")
	void registeringTournamentWithoutNameReturns400() throws Exception {
		TournamentRequest request = new TournamentRequest(
			"   ",
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 7, 20)
		);

		registerTournament(request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors.name").exists());

		assertThat(tournamentRepository.count()).isZero();
	}

	@Test
	@DisplayName("E7: Rechazar un alta con la fecha de fin anterior a la de inicio responde 400")
	void registeringTournamentWithEndDateBeforeStartDateReturns400() throws Exception {
		TournamentRequest request = new TournamentRequest(
			"Copa Apertura",
			LocalDate.of(2026, 7, 20),
			LocalDate.of(2026, 7, 1)
		);

		registerTournament(request)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.errors.endDateValid").exists());

		assertThat(tournamentRepository.count()).isZero();
	}

	@Test
	@DisplayName("E3: Listar torneos registrados responde 200 ordenados por id")
	void listingRegisteredTournamentsReturns200OrderedById() throws Exception {
		TournamentRequest firstRequest = new TournamentRequest(
			"Copa Apertura",
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 7, 20)
		);
		TournamentRequest secondRequest = new TournamentRequest(
			"Copa Clausura",
			LocalDate.of(2026, 8, 1),
			LocalDate.of(2026, 8, 20)
		);
		registerTournament(firstRequest).andExpect(status().isCreated());
		registerTournament(secondRequest).andExpect(status().isCreated());

		mockMvc.perform(get(TOURNAMENTS_URL))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].name").value("Copa Apertura"))
			.andExpect(jsonPath("$[0].startDate").value("2026-07-01"))
			.andExpect(jsonPath("$[0].endDate").value("2026-07-20"))
			.andExpect(jsonPath("$[1].id").value(2))
			.andExpect(jsonPath("$[1].name").value("Copa Clausura"))
			.andExpect(jsonPath("$[1].startDate").value("2026-08-01"))
			.andExpect(jsonPath("$[1].endDate").value("2026-08-20"));
	}

	@Test
	@DisplayName("E4: Listar torneos sin registros responde 200 con una lista vacía")
	void listingTournamentsWithoutRegistrationsReturns200AndEmptyList() throws Exception {
		mockMvc.perform(get(TOURNAMENTS_URL))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@DisplayName("E5: Consultar un torneo existente por id responde 200")
	void findingExistingTournamentByIdReturns200() throws Exception {
		TournamentRequest request = new TournamentRequest(
			"Copa Apertura",
			LocalDate.of(2026, 7, 1),
			LocalDate.of(2026, 7, 20)
		);
		registerTournament(request).andExpect(status().isCreated());

		mockMvc.perform(get(TOURNAMENTS_URL + "/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("Copa Apertura"))
			.andExpect(jsonPath("$.startDate").value("2026-07-01"))
			.andExpect(jsonPath("$.endDate").value("2026-07-20"));
	}

	@Test
	@DisplayName("E6: Consultar un torneo inexistente por id responde 404")
	void findingNonExistentTournamentByIdReturns404() throws Exception {
		mockMvc.perform(get(TOURNAMENTS_URL + "/99"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	private ResultActions registerTournament(TournamentRequest request) throws Exception {
		return mockMvc.perform(post(TOURNAMENTS_URL)
			.contentType(MediaType.APPLICATION_JSON)
			.content(objectMapper.writeValueAsString(request)));
	}
}
