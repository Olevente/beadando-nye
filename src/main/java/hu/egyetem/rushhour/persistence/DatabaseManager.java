
package hu.egyetem.rushhour.persistence;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A játékosok eredményeit tároló SQLite-adatbázis kezelése.
 */
public final class DatabaseManager {

    /** Az adatbázis elérési útja. */
    private final Path databasePath;

    /**
     * Létrehozza az adatbázis-kezelőt és előkészíti az adatbázist.
     *
     * @param path az adatbázis fájljának elérési útja
     * @throws SQLException adatbázis-hiba esetén
     */
    public DatabaseManager(final Path path) throws SQLException {
        this.databasePath = Objects.requireNonNull(path);
        initializeDatabase();
    }

    /**
     * Létrehozza a játékosokat tároló táblát, ha még nem létezik.
     *
     * @throws SQLException adatbázis-hiba esetén
     */
    public void initializeDatabase() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS players (
                    name TEXT PRIMARY KEY,
                    wins INTEGER NOT NULL DEFAULT 0
                )
                """;

        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    /**
     * Elmenti egy játékos győzelmét.
     *
     * @param playerName a győztes játékos neve
     * @throws SQLException adatbázis-hiba esetén
     */
    public void recordWin(final String playerName)
            throws SQLException {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException(
                    "A játékos neve nem lehet üres.");
        }

        String sql = """
                INSERT INTO players (name, wins)
                VALUES (?, 1)
                ON CONFLICT(name)
                DO UPDATE SET wins = wins + 1
                """;

        try (Connection connection = openConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {
            statement.setString(1, playerName.trim());
            statement.executeUpdate();
        }
    }

    /**
     * Visszaadja a játékosok toplistáját győzelmek szerint rendezve.
     *
     * @return a játékosnevek és győzelmeik rendezett listája
     * @throws SQLException adatbázis-hiba esetén
     */
    public Map<String, Integer> getLeaderboard()
            throws SQLException {
        Map<String, Integer> leaderboard = new LinkedHashMap<>();

        String sql = """
                SELECT name, wins
                FROM players
                ORDER BY wins DESC, name ASC
                """;

        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                leaderboard.put(
                        resultSet.getString("name"),
                        resultSet.getInt("wins"));
            }
        }

        return Collections.unmodifiableMap(leaderboard);
    }

    /**
     * Megnyit egy kapcsolatot az SQLite-adatbázishoz.
     *
     * @return az adatbázis-kapcsolat
     * @throws SQLException kapcsolódási hiba esetén
     */
    private Connection openConnection() throws SQLException {
        String url = "jdbc:sqlite:"
                + databasePath.toAbsolutePath();
        return DriverManager.getConnection(url);
    }
}
