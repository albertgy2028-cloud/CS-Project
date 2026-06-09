-- NBA 2024-25 Season Database Schema

-- Checks and creaetes a new Game table if not there
CREATE TABLE IF NOT EXISTS Games (
    home_team        TEXT    NOT NULL,
    away_team        TEXT    NOT NULL,
    final_score_home INTEGER NOT NULL,
    final_score_away INTEGER NOT NULL,
    date             TEXT    NOT NULL,
    game_id          INTEGER NOT NULL,
    PRIMARY KEY (game_id)
);

CREATE TABLE IF NOT EXISTS Teams (
    team         TEXT    NOT NULL,
    game_id      INTEGER NOT NULL,
    win_loss     INTEGER NOT NULL CHECK (win_loss IN (0, 1)),
    team_game_id INTEGER NOT NULL,
    PRIMARY KEY (team_game_id),
    FOREIGN KEY (game_id) REFERENCES Games (game_id)
);

CREATE INDEX IF NOT EXISTS idx_games_date ON Games (date);
CREATE INDEX IF NOT EXISTS idx_teams_team ON Teams (team);
CREATE INDEX IF NOT EXISTS idx_teams_game_id ON Teams (game_id);
