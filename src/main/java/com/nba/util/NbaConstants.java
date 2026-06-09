package com.nba.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NbaConstants {
    public static final int REGULAR_SEASON_GAMES = 1230;
    public static final int NBA_TEAM_COUNT = 30;
    public static final String CHAMPION = "Oklahoma City Thunder";
    public static final String SEASON_LABEL = "2024-25";

    private static final Map<String, String> TEAM_TO_CONFERENCE = new LinkedHashMap<>();

    public static final List<String> EAST_PLAYOFF_TEAMS = List.of(
            "Cleveland Cavaliers",
            "Boston Celtics",
            "New York Knicks",
            "Indiana Pacers",
            "Milwaukee Bucks",
            "Detroit Pistons",
            "Orlando Magic",
            "Miami Heat"
    );

    public static final List<String> WEST_PLAYOFF_TEAMS = List.of(
            "Oklahoma City Thunder",
            "Houston Rockets",
            "Los Angeles Lakers",
            "Denver Nuggets",
            "Los Angeles Clippers",
            "Minnesota Timberwolves",
            "Golden State Warriors",
            "Memphis Grizzlies"
    );

    static {
        String[] east = {
                "Atlanta Hawks", "Boston Celtics", "Brooklyn Nets", "Charlotte Hornets",
                "Chicago Bulls", "Cleveland Cavaliers", "Detroit Pistons", "Indiana Pacers",
                "Miami Heat", "Milwaukee Bucks", "New York Knicks", "Orlando Magic",
                "Philadelphia 76ers", "Toronto Raptors", "Washington Wizards"
        };
        String[] west = {
                "Dallas Mavericks", "Denver Nuggets", "Golden State Warriors", "Houston Rockets",
                "Los Angeles Clippers", "Los Angeles Lakers", "Memphis Grizzlies", "Minnesota Timberwolves",
                "New Orleans Pelicans", "Oklahoma City Thunder", "Phoenix Suns", "Portland Trail Blazers",
                "Sacramento Kings", "San Antonio Spurs", "Utah Jazz"
        };
        for (String team : east) {
            TEAM_TO_CONFERENCE.put(team, "East");
        }
        for (String team : west) {
            TEAM_TO_CONFERENCE.put(team, "West");
        }
    }

    private NbaConstants() {
    }

    public static String getConference(String team) {
        return TEAM_TO_CONFERENCE.get(team);
    }

    public static Set<String> allTeams() {
        return TEAM_TO_CONFERENCE.keySet();
    }

    public static boolean isValidTeam(String team) {
        return TEAM_TO_CONFERENCE.containsKey(team);
    }
}
