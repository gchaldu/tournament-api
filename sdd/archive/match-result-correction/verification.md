---
id: match-result-correction
---

# Corrección del resultado de un partido

## Trazabilidad

| Requisito | Escenario | Test | Resultado |
| --- | --- | --- | --- |
| R3 | E11 | MatchScenarioTests.correctingRegisteredMatchResultReturns200WithCompleteMatch | Pasa |
| R4 | E12 | MatchScenarioTests.correctingMatchResultWithoutGoalsReturns400AndKeepsOriginalResult | Pasa |
| R4 | E13 | MatchScenarioTests.correctingMatchResultWithNegativeGoalsReturns400AndKeepsOriginalResult | Pasa |
| R4 | E14 | MatchScenarioTests.correctingMatchResultWithNonIntegerGoalsReturns400AndKeepsOriginalResult | Pasa |
| R5 | E15 | MatchScenarioTests.correctingMatchResultInNonExistentTournamentReturns404 | Pasa |
| R6 | E16 | MatchScenarioTests.correctingNonExistentMatchResultReturns404 | Pasa |
| R6 | E17 | MatchScenarioTests.correctingMatchResultFromAnotherTournamentReturns404AndKeepsOriginalResult | Pasa |
| R7 | E18 | MatchScenarioTests.correctingMatchResultTwiceReturns200AndKeepsOnlyLatestResult | Pasa |
| R8 | E19 | StandingsScenarioTests.correctingMatchResultReturns200AndRecalculatesStandings | Pasa |

## Veredicto

Cumple la spec.
