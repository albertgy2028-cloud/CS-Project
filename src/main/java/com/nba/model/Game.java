package com.nba.model;

public class Game {
    private final String homeTeam;
    private final String awayTeam;
    private final int finalScoreHome;
    private final int finalScoreAway;
    private final String date;
    private final int gameId;

    public Game(String homeTeam, String awayTeam, int finalScoreHome, int finalScoreAway, String date, int gameId) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.finalScoreHome = finalScoreHome;
        this.finalScoreAway = finalScoreAway;
        this.date = date;
        this.gameId = gameId;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public int getFinalScoreHome() {
        return finalScoreHome;
    }

    public int getFinalScoreAway() {
        return finalScoreAway;
    }

    public String getDate() {
        return date;
    }

    public int getGameId() {
        return gameId;
    }

    public String getWinner() {
        return finalScoreHome > finalScoreAway ? homeTeam : awayTeam;
    }

    public String getLoser() {
        return finalScoreHome > finalScoreAway ? awayTeam : homeTeam;
    }

    @Override
    public String toString() {
        return String.format(
                "Game #%04d | %s vs %s | %d-%d | %s",
                gameId, homeTeam, awayTeam, finalScoreHome, finalScoreAway, date
        );
    }
}
