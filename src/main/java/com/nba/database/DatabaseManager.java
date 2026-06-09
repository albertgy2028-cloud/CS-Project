package com.nba.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseManager implements AutoCloseable {
    private final Connection connection;

    public DatabaseManager(Path dbPath) throws SQLException {
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath.toAbsolutePath());
        this.connection.setAutoCommit(false);
    }

    public void initialize(Path schemaPath, Path csvPath) throws SQLException, IOException {
        runSqlScript(schemaPath);
        if (countGames() == 0) {
            loadGamesFromCsv(csvPath);
            populateTeamResults();
            connection.commit();
        } else {
            connection.commit();
        }
    }

    public Connection getConnection() {
        return connection;
    }

    private int countGames() throws SQLException {
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Games")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void runSqlScript(Path schemaPath) throws SQLException, IOException {
        String sql = Files.readString(schemaPath);
        try (Statement stmt = connection.createStatement()) {
            for (String statement : sql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    private void loadGamesFromCsv(Path csvPath) throws SQLException, IOException {
        String insertSql = """
                INSERT INTO Games (home_team, away_team, final_score_home, final_score_away, date, game_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
             PreparedStatement ps = connection.prepareStatement(insertSql)) {
            reader.readLine(); // header
            String line;
            int gameId = 1;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length < 5) {
                    continue;
                }
                ps.setString(1, parts[0]);
                ps.setString(2, parts[1]);
                ps.setInt(3, Integer.parseInt(parts[2]));
                ps.setInt(4, Integer.parseInt(parts[3]));
                ps.setString(5, parts[4]);
                ps.setInt(6, gameId++);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void populateTeamResults() throws SQLException {
        String selectSql = """
                SELECT game_id, home_team, away_team, final_score_home, final_score_away
                FROM Games
                ORDER BY game_id
                """;
        String insertSql = """
                INSERT INTO Teams (team, game_id, win_loss, team_game_id)
                VALUES (?, ?, ?, ?)
                """;
        try (Statement select = connection.createStatement();
             ResultSet rs = select.executeQuery(selectSql);
             PreparedStatement insert = connection.prepareStatement(insertSql)) {
            int teamGameId = 1;
            while (rs.next()) {
                int gameId = rs.getInt("game_id");
                String homeTeam = rs.getString("home_team");
                String awayTeam = rs.getString("away_team");
                int homeScore = rs.getInt("final_score_home");
                int awayScore = rs.getInt("final_score_away");

                int homeWin = homeScore > awayScore ? 1 : 0;
                int awayWin = awayScore > homeScore ? 1 : 0;

                insert.setString(1, homeTeam);
                insert.setInt(2, gameId);
                insert.setInt(3, homeWin);
                insert.setInt(4, teamGameId++);
                insert.addBatch();

                insert.setString(1, awayTeam);
                insert.setInt(2, gameId);
                insert.setInt(3, awayWin);
                insert.setInt(4, teamGameId++);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    public static String readResource(String resourceName) throws IOException {
        try (InputStream in = DatabaseManager.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IOException("Resource not found: " + resourceName);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
