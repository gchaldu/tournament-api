---
id: tournament
---

# Registro y consulta de torneos de fútbol

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | TournamentScenarioTests.registeringValidTournamentReturns201 | Pasa |
| R1 | E2 | TournamentScenarioTests.registeringTournamentWithoutNameReturns400 | Pasa |
| R2 | E3 | TournamentScenarioTests.listingRegisteredTournamentsReturns200OrderedById | Pasa |
| R2 | E4 | TournamentScenarioTests.listingTournamentsWithoutRegistrationsReturns200AndEmptyList | Pasa |
| R3 | E5 | TournamentScenarioTests.findingExistingTournamentByIdReturns200 | Pasa |
| R3 | E6 | TournamentScenarioTests.findingNonExistentTournamentByIdReturns404 | Pasa |
| R1 | E7 | TournamentScenarioTests.registeringTournamentWithEndDateBeforeStartDateReturns400 | Pasa |

## Veredicto

Cumple la spec.
