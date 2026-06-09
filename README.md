# NBA 2024-25 Season Database

A portable Java + SQL project that stores and queries every **2024-25 NBA regular-season game** (1,230 games). Built for the class design specifications: games table, team win/loss table, and 10 query features.

## Requirements

- **Java 17+**
- **Maven 3.8+** (or use the included Maven Wrapper if added)

## Quick Start

```bash
# 1. Unzip the project and open a terminal in this folder

# 2. Build
mvn clean package

# 3. Run (interactive menu)
java -jar target/nba-season-database-1.0.0.jar
```

On first run, the app creates `nba.db` (SQLite) from `sql/schema.sql` and loads `data/games.csv`.

## Project Structure

```
ForBert/
├── data/games.csv          # 1,230 regular-season games (verified)
├── sql/schema.sql          # SQL table definitions
├── src/main/java/com/nba/  # Java application code
├── pom.xml                 # Maven build file
└── README.md
```

## Database Schema

### `Games`
| Column | Type | Notes |
|--------|------|-------|
| home_team | TEXT | NOT NULL |
| away_team | TEXT | NOT NULL |
| final_score_home | INTEGER | NOT NULL |
| final_score_away | INTEGER | NOT NULL |
| date | TEXT | DD/MM/YYYY |
| game_id | INTEGER | PRIMARY KEY (1–1230) |

### `Teams`
| Column | Type | Notes |
|--------|------|-------|
| team | TEXT | NOT NULL |
| game_id | INTEGER | FOREIGN KEY → Games |
| win_loss | INTEGER | 0 = loss, 1 = win |
| team_game_id | INTEGER | PRIMARY KEY |

## Menu Features (Design Specs 1–10)

1. List all regular-season games (chronological)
2. Team win-loss record
3. List all 30 NBA teams
4. Find game by team and/or date
5. Team with most wins (Oklahoma City Thunder, 68-14)
6. Full game details by game ID
7. Team record up to a given date
8. All games on a specific date
9. 2025 playoff teams (16 qualifiers)
10. Conference standings (champion marked with **(W)**)

## Verified Data Points

- Season: **2024-25** (Oct 22, 2024 – Apr 13, 2025)
- First game: Boston Celtics 132, New York Knicks 109 (22/10/2024)
- Best record: Oklahoma City Thunder (68-14)
- Champion: Oklahoma City Thunder

Game data sourced from [llimllib/nba_data](https://github.com/llimllib/nba_data) (stats.nba.com dumps).

## Run on GitHub

1. Create a new repository and upload this folder (or push via Git).
2. Clone on any machine with Java and Maven.
3. Run `mvn clean package && java -jar target/nba-season-database-1.0.0.jar`.

To share via zip: compress the entire `ForBert` folder (exclude `target/` and `nba.db` to keep the zip small; they are regenerated on build/run).

## Reset Database

Delete `nba.db` and run the app again to reload from `data/games.csv`.
