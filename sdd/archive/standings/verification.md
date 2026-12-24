---
id: standings
---

# Tabla de posiciones del torneo

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R1, R2, R3 | E1 | StandingsScenarioTests.listingStandingsWithWinsDrawsAndLossesReturns200WithStatisticsAndOrderedRows | Pasa |
| R3 | E2 | StandingsScenarioTests.listingStandingsWithEqualPointsAndGoalsForReturns200OrderedByGoalDifference | Pasa |
| R3 | E3 | StandingsScenarioTests.listingStandingsWithEqualPointsAndGoalDifferenceReturns200OrderedByGoalsFor | Pasa |
| R1, R2 | E4 | StandingsScenarioTests.listingStandingsForOneOfTwoTournamentsReturns200WithOnlyItsTeamsAndMatches | Pasa |
| R4 | E5 | StandingsScenarioTests.listingStandingsForNonExistentTournamentReturns404 | Pasa |
| R1, R2, R3 | E6 | StandingsScenarioTests.listingStandingsWithTeamsWithoutMatchesReturns200OrderedByIdWithZeroStatistics | Pasa |
| R4 | E7 | StandingsScenarioTests.listingStandingsForTournamentWithoutTeamsReturns200AndEmptyList | Pasa |

## Veredicto

Cumple la spec.
