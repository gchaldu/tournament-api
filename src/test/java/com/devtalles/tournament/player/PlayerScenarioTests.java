package com.devtalles.tournament.player;

import com.devtalles.tournament.TestcontainersConfiguration;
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

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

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
class PlayerScenarioTests {

	private static final String TOURNAMENTS_URL = "/api/v1/tournaments";
	private static final String INVALID_REQUEST_DETAIL = "La solicitud contiene datos inválidos";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private DataSource dataSource;

	@Test
	@DisplayName("E1: Registrar un jugador válido en un equipo responde 201")
	void registeringValidPlayerReturns201() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");

		registerPlayer(tournamentId, teamId, playerJson("Juan Pérez", 10))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("Juan Pérez"))
			.andExpect(jsonPath("$.shirtNumber").value(10))
			.andExpect(jsonPath("$.teamId").value(1));

		assertThat(countPlayers()).isEqualTo(1);
	}

	@Test
	@DisplayName("E2: Rechazar un alta con nombre de solo espacios y número fuera de rango responde 400")
	void registeringPlayerWithBlankNameAndShirtNumberOutOfRangeReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");

		registerPlayer(tournamentId, teamId, playerJson("   ", 0))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(INVALID_REQUEST_DETAIL))
			.andExpect(jsonPath("$.errors.name").value("El nombre no debe estar vacío"))
			.andExpect(jsonPath("$.errors.shirtNumber").value(
				"El número de camiseta debe estar entre 1 y 99"
			));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E3: Rechazar un alta sin nombre ni número responde 400")
	void registeringPlayerWithoutNameAndShirtNumberReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");

		registerPlayer(tournamentId, teamId, "{}")
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(INVALID_REQUEST_DETAIL))
			.andExpect(jsonPath("$.errors.name").value("El nombre no debe estar vacío"))
			.andExpect(jsonPath("$.errors.shirtNumber").value(
				"El número de camiseta es obligatorio"
			));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E4: Rechazar un nombre de más de 100 caracteres responde 400")
	void registeringPlayerWithNameLongerThan100CharactersReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");

		registerPlayer(tournamentId, teamId, playerJson("a".repeat(101), 10))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(INVALID_REQUEST_DETAIL))
			.andExpect(jsonPath("$.errors.name").value(
				"El nombre no debe superar los 100 caracteres"
			));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E5: Rechazar un número de camiseta que no es entero responde 400")
	void registeringPlayerWithNonIntegerShirtNumberReturns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");

		registerPlayer(tournamentId, teamId, playerJson("Juan Pérez", 10.5))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(INVALID_REQUEST_DETAIL))
			.andExpect(jsonPath("$.errors.shirtNumber").value(
				"El número de camiseta debe ser un número entero"
			));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E6: Rechazar un número de camiseta mayor que 99 responde 400")
	void registeringPlayerWithShirtNumberGreaterThan99Returns400() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");

		registerPlayer(tournamentId, teamId, playerJson("Juan Pérez", 100))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(INVALID_REQUEST_DETAIL))
			.andExpect(jsonPath("$.errors.shirtNumber").value(
				"El número de camiseta debe estar entre 1 y 99"
			));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E7: Registrar dos jugadores con el mismo nombre en un equipo responde 201")
	void registeringTwoPlayersWithSameNameInTeamReturns201() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");
		registerPlayer(tournamentId, teamId, playerJson("Juan Pérez", 10));

		registerPlayer(tournamentId, teamId, playerJson("Juan Pérez", 11))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2))
			.andExpect(jsonPath("$.name").value("Juan Pérez"))
			.andExpect(jsonPath("$.shirtNumber").value(11))
			.andExpect(jsonPath("$.teamId").value(1));

		assertThat(countPlayers()).isEqualTo(2);
	}

	@Test
	@DisplayName("E8: Rechazar un número de camiseta repetido en el mismo equipo responde 409")
	void registeringRepeatedShirtNumberInSameTeamReturns409() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");
		registerPlayer(tournamentId, teamId, playerJson("Juan Pérez", 10));

		registerPlayer(tournamentId, teamId, playerJson("Luis Gómez", 10))
			.andExpect(status().isConflict())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"El equipo con id 1 ya tiene un jugador con el número 10"
			));

		assertThat(countPlayers()).isEqualTo(1);
	}

	@Test
	@DisplayName("E9: Registrar el mismo número de camiseta en otro equipo responde 201")
	void registeringSameShirtNumberInAnotherTeamReturns201() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "Equipo A");
		Long teamBId = createTeam(tournamentId, "Equipo B");
		registerPlayer(tournamentId, teamAId, playerJson("Juan Pérez", 10));

		registerPlayer(tournamentId, teamBId, playerJson("Luis Gómez", 10))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2))
			.andExpect(jsonPath("$.name").value("Luis Gómez"))
			.andExpect(jsonPath("$.shirtNumber").value(10))
			.andExpect(jsonPath("$.teamId").value(2));

		assertThat(countPlayers()).isEqualTo(2);
	}

	@Test
	@DisplayName("E10: Listar los jugadores de un equipo ordenados por número de camiseta responde 200")
	void listingPlayersByTeamReturns200OrderedByShirtNumberAndFilteredByTeam() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamAId = createTeam(tournamentId, "Equipo A");
		Long teamBId = createTeam(tournamentId, "Equipo B");
		registerPlayer(tournamentId, teamAId, playerJson("Ana", 11))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));
		registerPlayer(tournamentId, teamAId, playerJson("Beto", 2))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(2));
		registerPlayer(tournamentId, teamAId, playerJson("Carla", 9))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(3));
		registerPlayer(tournamentId, teamBId, playerJson("Diego", 5))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(4));

		listPlayers(tournamentId, teamAId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(3))
			.andExpect(jsonPath("$[0].id").value(2))
			.andExpect(jsonPath("$[0].name").value("Beto"))
			.andExpect(jsonPath("$[0].shirtNumber").value(2))
			.andExpect(jsonPath("$[0].teamId").value(1))
			.andExpect(jsonPath("$[1].id").value(3))
			.andExpect(jsonPath("$[1].name").value("Carla"))
			.andExpect(jsonPath("$[1].shirtNumber").value(9))
			.andExpect(jsonPath("$[1].teamId").value(1))
			.andExpect(jsonPath("$[2].id").value(1))
			.andExpect(jsonPath("$[2].name").value("Ana"))
			.andExpect(jsonPath("$[2].shirtNumber").value(11))
			.andExpect(jsonPath("$[2].teamId").value(1))
			.andExpect(jsonPath("$[?(@.id == 4)]").isEmpty());
	}

	@Test
	@DisplayName("E11: Listar los jugadores de un equipo sin registros responde 200 con una lista vacía")
	void listingPlayersOfTeamWithoutPlayersReturns200AndEmptyList() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");
		Long teamId = createTeam(tournamentId, "Equipo A");

		listPlayers(tournamentId, teamId)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	@DisplayName("E12: Rechazar el alta en un torneo inexistente responde 404")
	void registeringPlayerInNonExistentTournamentReturns404() throws Exception {
		registerPlayer(99L, 1L, playerJson("Juan Pérez", 10))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E13: Rechazar el listado de un torneo inexistente responde 404")
	void listingPlayersInNonExistentTournamentReturns404() throws Exception {
		listPlayers(99L, 1L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No existe el torneo con id 99"));
	}

	@Test
	@DisplayName("E14: Rechazar el alta en un equipo inexistente responde 404")
	void registeringPlayerInNonExistentTeamReturns404() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		registerPlayer(tournamentId, 99L, playerJson("Juan Pérez", 10))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"No existe el equipo con id 99 en el torneo con id 1"
			));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E15: Rechazar el alta en un equipo de otro torneo responde 404")
	void registeringPlayerInTeamFromAnotherTournamentReturns404() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long teamAId = createTeam(secondTournamentId, "Equipo A");

		registerPlayer(firstTournamentId, teamAId, playerJson("Juan Pérez", 10))
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"No existe el equipo con id 1 en el torneo con id 1"
			));

		assertThat(countPlayers()).isZero();
	}

	@Test
	@DisplayName("E16: Rechazar el listado de un equipo inexistente responde 404")
	void listingPlayersOfNonExistentTeamReturns404() throws Exception {
		Long tournamentId = createTournament("Copa Apertura");

		listPlayers(tournamentId, 99L)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"No existe el equipo con id 99 en el torneo con id 1"
			));
	}

	@Test
	@DisplayName("E17: Rechazar el listado de un equipo de otro torneo responde 404")
	void listingPlayersOfTeamFromAnotherTournamentReturns404() throws Exception {
		Long firstTournamentId = createTournament("Copa Apertura");
		Long secondTournamentId = createTournament("Copa Clausura");
		Long teamAId = createTeam(secondTournamentId, "Equipo A");

		listPlayers(firstTournamentId, teamAId)
			.andExpect(status().isNotFound())
			.andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value(
				"No existe el equipo con id 1 en el torneo con id 1"
			));
	}

	private ResultActions listPlayers(Long tournamentId, Long teamId) throws Exception {
		return mockMvc.perform(get(
			TOURNAMENTS_URL + "/" + tournamentId + "/teams/" + teamId + "/players"
		));
	}

	private ResultActions registerPlayer(Long tournamentId, Long teamId, String requestBody) throws Exception {
		return mockMvc.perform(post(
				TOURNAMENTS_URL + "/" + tournamentId + "/teams/" + teamId + "/players")
			.contentType(MediaType.APPLICATION_JSON)
			.content(requestBody));
	}

	private String playerJson(String name, Number shirtNumber) throws Exception {
		return objectMapper.writeValueAsString(
			Map.of("name", name, "shirtNumber", shirtNumber)
		);
	}

	private int countPlayers() throws SQLException {
		try (Connection connection = dataSource.getConnection();
			 PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM player");
			 ResultSet resultSet = statement.executeQuery()) {
			resultSet.next();
			return resultSet.getInt(1);
		}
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
}
