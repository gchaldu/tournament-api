---
id: team-matches
---

# Consulta de los partidos de un equipo

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R9 | E20 | MatchScenarioTests.listingTeamMatchesReturns200WithHomeAndAwayMatchesOnly | Pasa |
| R10 | E21 | MatchScenarioTests.listingTeamMatchesReturns200OrderedByDateAndId | Pasa |
| R11 | E22 | MatchScenarioTests.listingMatchesForTeamWithoutMatchesReturns200AndEmptyList | Pasa |
| R12 | E23 | MatchScenarioTests.listingTeamMatchesInNonExistentTournamentReturns404 | Pasa |
| R12 | E24 | MatchScenarioTests.listingMatchesForNonExistentTeamReturns404 | Pasa |
| R12 | E25 | MatchScenarioTests.listingMatchesForTeamFromAnotherTournamentReturns404 | Pasa |

## Veredicto

Cumple la spec.
