package com.nba.model;

public class TeamRecord {
    private final String team;
    private final int wins;
    private final int losses;

    public TeamRecord(String team, int wins, int losses) {
        this.team = team;
        this.wins = wins;
        this.losses = losses;
    }

    public String getTeam() {
        return team;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    @Override
    public String toString() {
        return String.format("%s: %d W, %d L", team, wins, losses);
    }
}
