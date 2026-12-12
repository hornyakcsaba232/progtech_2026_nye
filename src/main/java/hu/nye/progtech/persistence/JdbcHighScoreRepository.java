package hu.nye.progtech.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class JdbcHighScoreRepository implements HighScoreRepository {
    private final String jdbcUrl;

    public JdbcHighScoreRepository(final String jdbcUrl) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "jdbcUrl must not be null");
    }

    @Override
    public void initializeSchema() {
        final String sql = """
                CREATE TABLE IF NOT EXISTS high_scores (
                    player_name VARCHAR(100) PRIMARY KEY,
                    wins INT NOT NULL DEFAULT 0
                )
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (final SQLException ex) {
            throw new IllegalStateException("Failed to initialize high_scores schema", ex);
        }
    }

    @Override
    public void recordWin(final String playerName) {
        final String trimmed = playerName == null || playerName.isBlank() ? "Player" : playerName.trim();
        final String selectSql = "SELECT wins FROM high_scores WHERE player_name = ?";
        final String insertSql = "INSERT INTO high_scores (player_name, wins) VALUES (?, 1)";
        final String updateSql = "UPDATE high_scores SET wins = wins + 1 WHERE player_name = ?";

        try (Connection conn = DriverManager.getConnection(jdbcUrl)) {
            boolean exists;
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, trimmed);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    exists = rs.next();
                }
            }

            if (exists) {
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setString(1, trimmed);
                    updateStmt.executeUpdate();
                }
            } else {
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, trimmed);
                    insertStmt.executeUpdate();
                }
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Failed to record win for " + trimmed, ex);
        }
    }

    @Override
    public List<HighScoreEntry> findAllOrderedByWinsDesc() {
        final String sql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        final List<HighScoreEntry> result = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(new HighScoreEntry(rs.getString("player_name"), rs.getInt("wins")));
            }
        } catch (final SQLException ex) {
            throw new IllegalStateException("Failed to load high scores", ex);
        }
        return result;
    }
}
