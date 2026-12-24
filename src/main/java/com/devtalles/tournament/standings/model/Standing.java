package com.devtalles.tournament.standings.model;

public class Standing {

	private static final int POINTS_PER_WIN = 3;
	private static final int POINTS_PER_DRAW = 1;

	private final Long teamId;
	private final String teamName;
	private int matchesPlayed;
	private int wins;
	private int draws;
	private int losses;
	private int goalsFor;
	private int goalsAgainst;

	public Standing(Long teamId, String teamName) {
		this.teamId = teamId;
		this.teamName = teamName;
	}

	public Long getTeamId() {
		return teamId;
	}

	public String getTeamName() {
		return teamName;
	}

	public int getMatchesPlayed() {
		return matchesPlayed;
	}

	public int getWins() {
		return wins;
	}

	public int getDraws() {
		return draws;
	}

	public int getLosses() {
		return losses;
	}

	public int getGoalsFor() {
		return goalsFor;
	}

	public int getGoalsAgainst() {
		return goalsAgainst;
	}

	public void recordMatch(int goalsFor, int goalsAgainst) {
		matchesPlayed++;
		this.goalsFor += goalsFor;
		this.goalsAgainst += goalsAgainst;
		if (goalsFor > goalsAgainst) {
			wins++;
		} else if (goalsFor == goalsAgainst) {
			draws++;
		} else {
			losses++;
		}
	}

	public int getGoalDifference() {
		return goalsFor - goalsAgainst;
	}

	public int getPoints() {
		return wins * POINTS_PER_WIN + draws * POINTS_PER_DRAW;
	}
}
