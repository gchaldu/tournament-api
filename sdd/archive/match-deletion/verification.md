---
id: match-deletion
---

# Eliminación de un partido cargado por error

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R13 | E26 | MatchScenarioTests.deletingRegisteredMatchReturns204WithoutContent | Pasa |
| R14 | E27 | MatchScenarioTests.deletingMatchRemovesItFromTournamentMatchList | Pasa |
| R14 | E28 | MatchScenarioTests.registeringSameTeamsAndDateAfterDeletionReturns201WithNewMatch | Pasa |
| R15 | E29 | StandingsScenarioTests.deletingMatchReturns204AndRecalculatesStandingsWithoutIt | Pasa |
| R16 | E30 | MatchScenarioTests.deletingMatchInNonExistentTournamentReturns404 | Pasa |
| R17 | E31 | MatchScenarioTests.deletingNonExistentMatchReturns404 | Pasa |
| R17 | E32 | MatchScenarioTests.deletingMatchFromAnotherTournamentReturns404AndKeepsMatch | Pasa |

## Veredicto

Cumple la spec.
