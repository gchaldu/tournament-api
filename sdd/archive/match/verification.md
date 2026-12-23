---
id: match
---

# Registro y consulta de partidos jugados de un torneo

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1 | E1 | MatchScenarioTests.registeringValidMatchReturns201 | Pasa |
| R2 | E2 | MatchScenarioTests.listingRegisteredMatchesReturns200FilteredByTournamentAndOrderedByDateAndId | Pasa |
| R2 | E3 | MatchScenarioTests.listingMatchesWithoutRegistrationsReturns200AndEmptyList | Pasa |
| R1 | E4 | MatchScenarioTests.registeringMatchInNonExistentTournamentReturns404 | Pasa |
| R1 | E5 | MatchScenarioTests.registeringMatchWithTeamFromAnotherTournamentReturns404 | Pasa |
| R1 | E6 | MatchScenarioTests.registeringMatchWithSameHomeAndAwayTeamReturns400 | Pasa |
| R1 | E7 | MatchScenarioTests.registeringMatchWithNegativeHomeGoalsReturns400 | Pasa |
| R1 | E8 | MatchScenarioTests.registeringMatchWithFutureDateReturns400 | Pasa |
| R1 | E9 | MatchScenarioTests.registeringDuplicateMatchReturns409 | Pasa |
| R2 | E10 | MatchScenarioTests.listingMatchesInNonExistentTournamentReturns404 | Pasa |

## Veredicto

Cumple la spec.
