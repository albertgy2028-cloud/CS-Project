package com.nba;

import com.nba.database.DatabaseManager;
import com.nba.model.Game;
import com.nba.model.TeamRecord;
import com.nba.service.NbaQueryService;
import com.nba.util.NbaConstants;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Path DB_PATH = Path.of("nba.db");
    private static final Path SCHEMA_PATH = Path.of("sql", "schema.sql");
    private static final Path CSV_PATH = Path.of("data", "games.csv");

    public static void main(String[] args) {
        System.out.println("NBA " + NbaConstants.SEASON_LABEL + " Season Database");
        System.out.println("Java + SQL (SQLite)\n");

        try (DatabaseManager db = new DatabaseManager(DB_PATH)) {
            db.initialize(SCHEMA_PATH, CSV_PATH);
            NbaQueryService service = new NbaQueryService(db.getConnection());
            runMenu(service);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void runMenu(NbaQueryService service) throws Exception {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> showAllGames(service);
                    case "2" -> showTeamRecord(service, scanner);
                    case "3" -> showAllTeams(service);
                    case "4" -> findGame(service, scanner);
                    case "5" -> showMostWins(service);
                    case "6" -> showGameDetails(service, scanner);
                    case "7" -> showRecordUpToDate(service, scanner);
                    case "8" -> showGamesOnDate(service, scanner);
                    case "9" -> showPlayoffTeams(service);
                    case "10" -> showStandings(service);
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option. Enter 0-10.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }

        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("--- Menu ---");
        System.out.println(" 1. List all regular-season games");
        System.out.println(" 2. Team win-loss record");
        System.out.println(" 3. List all NBA teams");
        System.out.println(" 4. Find game by team and/or date");
        System.out.println(" 5. Team with most wins");
        System.out.println(" 6. Game details by game ID");
        System.out.println(" 7. Team record up to a date");
        System.out.println(" 8. Games on a specific date");
        System.out.println(" 9. Playoff teams");
        System.out.println("10. Conference standings");
        System.out.println(" 0. Exit");
    }

    private static void showAllGames(NbaQueryService service) throws Exception {
        List<Game> games = service.getAllGames();
        System.out.printf("Total games: %d%n%n", games.size());
        if (games.size() != NbaConstants.REGULAR_SEASON_GAMES) {
            System.out.println("Warning: expected " + NbaConstants.REGULAR_SEASON_GAMES + " games.");
        }
        int limit = Math.min(5, games.size());
        for (int i = 0; i < limit; i++) {
            System.out.println(games.get(i));
        }
        if (games.size() > limit) {
            System.out.println("... (" + (games.size() - limit) + " more games)");
        }
    }

    private static void showTeamRecord(NbaQueryService service, Scanner scanner) throws Exception {
        System.out.print("Enter team name: ");
        String team = readTeam(service, scanner);
        System.out.println(service.getTeamRecord(team));
    }

    private static void showAllTeams(NbaQueryService service) throws Exception {
        List<String> teams = service.getAllTeams();
        System.out.printf("Teams (%d):%n", teams.size());
        if (teams.size() != NbaConstants.NBA_TEAM_COUNT) {
            System.out.println("Warning: expected " + NbaConstants.NBA_TEAM_COUNT + " teams.");
        }
        for (String team : teams) {
            System.out.println(" - " + team);
        }
    }

    private static void findGame(NbaQueryService service, Scanner scanner) throws Exception {
        System.out.print("Enter team name (or leave blank): ");
        String teamInput = scanner.nextLine().trim();
        String team = teamInput.isEmpty() ? null : readTeam(service, scanner, teamInput);

        System.out.print("Enter date DD/MM/YYYY (or leave blank): ");
        String date = scanner.nextLine().trim();
        if (date.isEmpty()) {
            date = null;
        }

        List<Game> games = service.findGames(team, date);
        for (Game game : games) {
            System.out.println(game);
        }
    }

    private static void showMostWins(NbaQueryService service) throws Exception {
        TeamRecord record = service.getTeamWithMostWins();
        System.out.println("Most wins: " + record);
        if (!record.getTeam().equals("Oklahoma City Thunder")) {
            System.out.println("Note: For the full 2024-25 regular season, Oklahoma City Thunder had 68 wins.");
        }
    }

    private static void showGameDetails(NbaQueryService service, Scanner scanner) throws Exception {
        System.out.print("Enter game ID (1-1230): ");
        int gameId = Integer.parseInt(scanner.nextLine().trim());
        Game game = service.getGameDetails(gameId);
        System.out.println(game);
        System.out.println("Winner: " + game.getWinner());
        System.out.println("Loser:  " + game.getLoser());
    }

    private static void showRecordUpToDate(NbaQueryService service, Scanner scanner) throws Exception {
        System.out.print("Enter team name: ");
        String team = readTeam(service, scanner);
        System.out.print("Enter end date DD/MM/YYYY: ");
        String date = scanner.nextLine().trim();
        System.out.println(service.getTeamRecordUpToDate(team, date));
    }

    private static void showGamesOnDate(NbaQueryService service, Scanner scanner) throws Exception {
        System.out.print("Enter date DD/MM/YYYY: ");
        String date = scanner.nextLine().trim();
        List<Game> games = service.getGamesOnDate(date);
        System.out.printf("Games on %s (%d):%n", date, games.size());
        for (Game game : games) {
            System.out.println(game);
        }
    }

    private static void showPlayoffTeams(NbaQueryService service) {
        List<String> teams = service.getPlayoffTeams();
        System.out.println("2025 Playoff teams (16):");
        System.out.println("\nEastern Conference:");
        for (String team : NbaConstants.EAST_PLAYOFF_TEAMS) {
            System.out.println(" - " + team);
        }
        System.out.println("\nWestern Conference:");
        for (String team : NbaConstants.WEST_PLAYOFF_TEAMS) {
            System.out.println(" - " + team);
        }
        System.out.println("\nChampion: " + NbaConstants.CHAMPION);
    }

    private static void showStandings(NbaQueryService service) throws Exception {
        System.out.println(service.getConferenceStandings());
    }

    private static String readTeam(NbaQueryService service, Scanner scanner) throws Exception {
        return readTeam(service, scanner, scanner.nextLine().trim());
    }

    private static String readTeam(NbaQueryService service, Scanner scanner, String input) throws Exception {
        Optional<String> resolved = service.resolveTeamName(input);
        if (resolved.isPresent()) {
            return resolved.get();
        }
        throw new IllegalArgumentException(
                "Invalid team name. Check spelling and use full names (e.g. Los Angeles Lakers)."
        );
    }
}
