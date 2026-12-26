---
id: player
---

# Registro y consulta de jugadores de un equipo

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | PlayerScenarioTests.registeringValidPlayerReturns201 | Pasa |
| R2 | E2 | PlayerScenarioTests.registeringPlayerWithBlankNameAndShirtNumberOutOfRangeReturns400 | Pasa |
| R2 | E3 | PlayerScenarioTests.registeringPlayerWithoutNameAndShirtNumberReturns400 | Pasa |
| R2 | E4 | PlayerScenarioTests.registeringPlayerWithNameLongerThan100CharactersReturns400 | Pasa |
| R2 | E5 | PlayerScenarioTests.registeringPlayerWithNonIntegerShirtNumberReturns400 | Pasa |
| R2 | E6 | PlayerScenarioTests.registeringPlayerWithShirtNumberGreaterThan99Returns400 | Pasa |
| R1, R3 | E7 | PlayerScenarioTests.registeringTwoPlayersWithSameNameInTeamReturns201 | Pasa |
| R3 | E8 | PlayerScenarioTests.registeringRepeatedShirtNumberInSameTeamReturns409 | Pasa |
| R3 | E9 | PlayerScenarioTests.registeringSameShirtNumberInAnotherTeamReturns201 | Pasa |
| R4 | E10 | PlayerScenarioTests.listingPlayersByTeamReturns200OrderedByShirtNumberAndFilteredByTeam | Pasa |
| R4 | E11 | PlayerScenarioTests.listingPlayersOfTeamWithoutPlayersReturns200AndEmptyList | Pasa |
| R5 | E12 | PlayerScenarioTests.registeringPlayerInNonExistentTournamentReturns404 | Pasa |
| R5 | E13 | PlayerScenarioTests.listingPlayersInNonExistentTournamentReturns404 | Pasa |
| R6 | E14 | PlayerScenarioTests.registeringPlayerInNonExistentTeamReturns404 | Pasa |
| R6 | E15 | PlayerScenarioTests.registeringPlayerInTeamFromAnotherTournamentReturns404 | Pasa |
| R6 | E16 | PlayerScenarioTests.listingPlayersOfNonExistentTeamReturns404 | Pasa |
| R6 | E17 | PlayerScenarioTests.listingPlayersOfTeamFromAnotherTournamentReturns404 | Pasa |

## Veredicto

Cumple la spec.
