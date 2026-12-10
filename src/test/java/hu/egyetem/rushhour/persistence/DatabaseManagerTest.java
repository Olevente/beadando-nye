
package hu.egyetem.rushhour.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @TempDir
    Path temporaryDirectory;

    private DatabaseManager databaseManager;
    private Path databasePath;

    @BeforeEach
    void setUp() throws Exception {
        databasePath = temporaryDirectory.resolve("test.db");
        databaseManager = new DatabaseManager(databasePath);
    }

    @Test
    void shouldCreateDatabase() {
        assertTrue(databasePath.toFile().exists());
    }

    @Test
    void shouldCreatePlayersTable() throws Exception {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:sqlite:" + databasePath.toAbsolutePath());
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT name FROM sqlite_master "
                             + "WHERE type='table' AND name='players'")) {
            assertTrue(resultSet.next());
        }
    }

    @Test
    void shouldRecordFirstWin() throws Exception {
        databaseManager.recordWin("Anna");

        Map<String, Integer> leaderboard =
                databaseManager.getLeaderboard();

        assertEquals(1, leaderboard.get("Anna"));
    }

    @Test
    void shouldIncreaseExistingPlayerWins() throws Exception {
        databaseManager.recordWin("Anna");
        databaseManager.recordWin("Anna");

        assertEquals(
                2,
                databaseManager.getLeaderboard().get("Anna"));
    }

    @Test
    void shouldStoreMultiplePlayers() throws Exception {
        databaseManager.recordWin("Anna");
        databaseManager.recordWin("Béla");

        assertEquals(2, databaseManager.getLeaderboard().size());
    }

    @Test
    void shouldSortLeaderboardByWins() throws Exception {
        databaseManager.recordWin("Anna");
        databaseManager.recordWin("Béla");
        databaseManager.recordWin("Béla");

        List<String> names = new ArrayList<>(
                databaseManager.getLeaderboard().keySet());

        assertEquals(List.of("Béla", "Anna"), names);
    }

    @Test
    void shouldSortEqualWinsAlphabetically() throws Exception {
        databaseManager.recordWin("Zoltán");
        databaseManager.recordWin("Anna");

        List<String> names = new ArrayList<>(
                databaseManager.getLeaderboard().keySet());

        assertEquals(List.of("Anna", "Zoltán"), names);
    }

    @Test
    void shouldRejectNullPlayerName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> databaseManager.recordWin(null));
    }

    @Test
    void shouldRejectBlankPlayerName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> databaseManager.recordWin("   "));
    }

    @Test
    void shouldTrimPlayerName() throws Exception {
        databaseManager.recordWin(" Anna ");

        assertTrue(
                databaseManager.getLeaderboard().containsKey("Anna"));
    }

    @Test
    void shouldReturnEmptyLeaderboardInitially() throws Exception {
        assertTrue(databaseManager.getLeaderboard().isEmpty());
    }

    @Test
    void shouldNotAllowLeaderboardModification() throws Exception {
        databaseManager.recordWin("Anna");

        Map<String, Integer> leaderboard =
                databaseManager.getLeaderboard();

        assertThrows(
                UnsupportedOperationException.class,
                () -> leaderboard.put("Béla", 5));
    }
}
