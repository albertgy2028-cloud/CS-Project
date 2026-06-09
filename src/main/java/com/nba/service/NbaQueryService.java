package com.nba.service;

import com.nba.model.Game;
import com.nba.model.TeamRecord;
import com.nba.util.DateUtil;
import com.nba.util.NbaConstants;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class NbaQueryService {
    private final Connection connection;

    public NbaQueryService(Connection connection) {
        this.connection = connection;
    }

    /** Spec 1: All regular-season games in chronological order. */
    public List<Game> getAllGames() throws SQLException {
        String sql = """
                SELECT home_team, away_team, final_score_home, final_score_away, date, game_id
                FROM Games
                ORDER BY game_id
                """;
        List<Game> games = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                games.add(mapGame(rs));
            }
        }
        return games;
    }

    /** Spec 2: Win-loss record for a team. */
    public TeamRecord getTeamRecord(String team) throws SQLException {
        validateTeam(team);
        String sql = """
                SELECT
                    SUM(CASE WHEN win_loss = 1 THEN 1 ELSE 0 END) AS wins,
                    SUM(CASE WHEN win_loss = 0 THEN 1 ELSE 0 END) AS losses
                FROM Teams
                WHERE team = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, team);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt("wins") + rs.getInt("losses") > 0) {
                    return new TeamRecord(team, rs.getInt("wins"), rs.getInt("losses"));
                }
            }
        }
        throw new IllegalArgumentException(
                "No win-loss record found. Check that you typed a valid NBA team name with correct spelling."
        );
    }

    /** Spec 3: All 30 NBA teams. */
    public List<String> getAllTeams() throws SQLException {
        String sql = """
                SELECT team FROM (
                    SELECT home_team AS team FROM Games
                    UNION
                    SELECT away_team AS team FROM Games
                )
                ORDER BY team
                """;
        List<String> teams = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                teams.add(rs.getString("team"));
            }
        }
        return teams;
    }

    /** Spec 4: Find games by team and/or date. */
    public List<Game> findGames(String team, String date) throws SQLException {
        if ((team == null || team.isBlank()) && (date == null || date.isBlank())) {
            throw new IllegalArgumentException("Provide a team name, a date (DD/MM/YYYY), or both.");
        }
        StringBuilder sql = new StringBuilder("""
                SELECT home_team, away_team, final_score_home, final_score_away, date, game_id
                FROM Games
                WHERE 1=1
                """);
        List<Object> params = new ArrayList<>();
        if (team != null && !team.isBlank()) {
            sql.append(" AND (home_team = ? OR away_team = ?)");
            params.add(team.trim());
            params.add(team.trim());
        }
        if (date != null && !date.isBlank()) {
            DateUtil.parseDisplayDate(date);
            sql.append(" AND date = ?");
            params.add(date.trim());
        }
        sql.append(" ORDER BY game_id");

        List<Game> games = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    games.add(mapGame(rs));
                }
            }
        }
        if (games.isEmpty()) {
            throw new IllegalArgumentException(
                    "Game not found. Check team spelling and date format (DD/MM/YYYY)."
            );
        }
        return games;
    }

    /** Spec 5: Team with the most wins. */
    public TeamRecord getTeamWithMostWins() throws SQLException {
        String sql = """
                SELECT team,
                       SUM(CASE WHEN win_loss = 1 THEN 1 ELSE 0 END) AS wins,
                       SUM(CASE WHEN win_loss = 0 THEN 1 ELSE 0 END) AS losses
                FROM Teams
                GROUP BY team
                ORDER BY wins DESC, losses ASC, team ASC
                LIMIT 1
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new TeamRecord(rs.getString("team"), rs.getInt("wins"), rs.getInt("losses"));
            }
        }
        throw new IllegalStateException("No team records found in the database.");
    }

    /** Spec 6: Full details for a specific game by game ID. */
    public Game getGameDetails(int gameId) throws SQLException {
        String sql = """
                SELECT home_team, away_team, final_score_home, final_score_away, date, game_id
                FROM Games
                WHERE game_id = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapGame(rs);
                }
            }
        }
        throw new IllegalArgumentException(
                "Game not found. Enter a valid game ID from the 2024-25 regular season (1-1230)."
        );
    }

    /** Spec 7: Team record up to a given date. */
    public TeamRecord getTeamRecordUpToDate(String team, String endDate) throws SQLException {
        validateTeam(team);
        DateUtil.parseDisplayDate(endDate);

        String sql = """
                SELECT
                    SUM(CASE WHEN t.win_loss = 1 THEN 1 ELSE 0 END) AS wins,
                    SUM(CASE WHEN t.win_loss = 0 THEN 1 ELSE 0 END) AS losses
                FROM Teams t
                JOIN Games g ON t.game_id = g.game_id
                WHERE t.team = ?
                  AND substr(g.date, 7, 4) || '-' || substr(g.date, 4, 2) || '-' || substr(g.date, 1, 2)
                      <= ?
                """;
        String isoEnd = toIsoDate(endDate);
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, team);
            ps.setString(2, isoEnd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt("wins") + rs.getInt("losses") > 0) {
                    return new TeamRecord(team, rs.getInt("wins"), rs.getInt("losses"));
                }
            }
        }
        throw new IllegalArgumentException(
                "No games found for that team on or before " + endDate
                        + ". Ensure the date is within the 2024-25 season (22/10/2024–13/04/2025)."
        );
    }

    /** Spec 8: All games on a given date. */
    public List<Game> getGamesOnDate(String date) throws SQLException {
        DateUtil.parseDisplayDate(date);
        String sql = """
                SELECT home_team, away_team, final_score_home, final_score_away, date, game_id
                FROM Games
                WHERE date = ?
                ORDER BY game_id
                """;
        List<Game> games = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, date.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    games.add(mapGame(rs));
                }
            }
        }
        if (games.isEmpty()) {
            throw new IllegalArgumentException(
                    "No games on that date. Check the date format (DD/MM/YYYY, not MM/DD/YYYY)."
            );
        }
        return games;
    }

    /** Spec 9: Playoff qualifiers (top 8 per conference after play-in). */
    public List<String> getPlayoffTeams() {
        List<String> teams = new ArrayList<>();
        teams.addAll(NbaConstants.EAST_PLAYOFF_TEAMS);
        teams.addAll(NbaConstants.WEST_PLAYOFF_TEAMS);
        return teams;
    }

    /** Spec 10: Regular-season conference standings; champion marked with (W). */
    public String getConferenceStandings() throws SQLException {
        String sql = """
                SELECT team,
                       SUM(CASE WHEN win_loss = 1 THEN 1 ELSE 0 END) AS wins,
                       SUM(CASE WHEN win_loss = 0 THEN 1 ELSE 0 END) AS losses
                FROM Teams
                GROUP BY team
                """;
        List<TeamRecord> east = new ArrayList<>();
        List<TeamRecord> west = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String team = rs.getString("team");
                TeamRecord record = new TeamRecord(team, rs.getInt("wins"), rs.getInt("losses"));
                String conference = NbaConstants.getConference(team);
                if ("East".equals(conference)) {
                    east.add(record);
                } else if ("West".equals(conference)) {
                    west.add(record);
                }
            }
        }

        Comparator<TeamRecord> byRecord = Comparator
                .comparingInt(TeamRecord::getWins).reversed()
                .thenComparingInt(TeamRecord::getLosses)
                .thenComparing(TeamRecord::getTeam);

        east.sort(byRecord);
        west.sort(byRecord);

        StringBuilder sb = new StringBuilder();
        sb.append("Eastern Conference".toUpperCase(Locale.ROOT)).append('\n');
        appendStandings(sb, east);
        sb.append('\n');
        sb.append("Western Conference".toUpperCase(Locale.ROOT)).append('\n');
        appendStandings(sb, west);
        return sb.toString();
    }

    public Optional<String> resolveTeamName(String input) throws SQLException {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }
        String trimmed = input.trim();
        if (NbaConstants.isValidTeam(trimmed)) {
            return Optional.of(trimmed);
        }
        for (String team : getAllTeams()) {
            if (team.equalsIgnoreCase(trimmed)) {
                return Optional.of(team);
            }
        }
        return Optional.empty();
    }

    private void appendStandings(StringBuilder sb, List<TeamRecord> records) {
        int rank = 1;
        for (TeamRecord record : records) {
            String marker = record.getTeam().equals(NbaConstants.CHAMPION) ? " (W)" : "";
            sb.append(String.format(
                    "%2d. %-28s %2d-%2d%s%n",
                    rank++, record.getTeam(), record.getWins(), record.getLosses(), marker
            ));
        }
    }

    private Game mapGame(ResultSet rs) throws SQLException {
        return new Game(
                rs.getString("home_team"),
                rs.getString("away_team"),
                rs.getInt("final_score_home"),
                rs.getInt("final_score_away"),
                rs.getString("date"),
                rs.getInt("game_id")
        );
    }

    private void validateTeam(String team) throws SQLException {
        Optional<String> resolved = resolveTeamName(team);
        if (resolved.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid team name. Use full NBA team names (e.g. Oklahoma City Thunder)."
            );
        }
    }

    private String toIsoDate(String displayDate) {
        var date = DateUtil.parseDisplayDate(displayDate);
        return String.format("%04d-%02d-%02d", date.getYear(), date.getMonthValue(), date.getDayOfMonth());
    }
}
