---
id: team
---

# Registro y consulta de equipos de un torneo

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | TeamScenarioTests.registeringValidTeamReturns201 | Pasa |
| R2 | E2 | TeamScenarioTests.listingRegisteredTeamsReturns200FilteredByTournamentAndOrderedById | Pasa |
| R2 | E3 | TeamScenarioTests.listingTeamsWithoutRegistrationsReturns200AndEmptyList | Pasa |
| R1 | E4 | TeamScenarioTests.registeringTeamWithoutNameReturns400 | Pasa |
| R1 | E5 | TeamScenarioTests.registeringTeamWithDuplicateNameInSameTournamentReturns409 | Pasa |
| R1 | E6 | TeamScenarioTests.registeringTeamInNonExistentTournamentReturns404 | Pasa |
| R2 | E7 | TeamScenarioTests.listingTeamsInNonExistentTournamentReturns404 | Pasa |
| R1 | E8 | TeamScenarioTests.registeringSameTeamNameInAnotherTournamentReturns201 | Pasa |

## Veredicto

Cumple la spec.
