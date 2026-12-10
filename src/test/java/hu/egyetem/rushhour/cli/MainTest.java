
package hu.egyetem.rushhour.cli;

import hu.egyetem.rushhour.model.Player;
import hu.egyetem.rushhour.model.PlayerType;
import hu.egyetem.rushhour.persistence.DatabaseManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @TempDir
    Path temporaryDirectory;

    private InputStream originalInput;
    private PrintStream originalOutput;
    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        originalInput = System.in;
        originalOutput = System.out;
        output = new ByteArrayOutputStream();
    }

    @AfterEach
    void tearDown() throws Exception {
        System.setIn(originalInput);
        System.setOut(originalOutput);
        Files.deleteIfExists(Path.of("rush-hour.save"));
    }

    @Test
    void shouldExitWhenUserSelectsExit() {
        String result = runMain("4\n");

        assertTrue(result.contains("Viszlát!"));
    }

    @Test
    void shouldHandleInvalidMenuChoice() {
        String result = runMain("9\n4\n");

        assertTrue(result.contains("Érvénytelen választás!"));
        assertTrue(result.contains("Viszlát!"));
    }

    @Test
    void shouldDisplayLeaderboard() {
        String result = runMain("3\n4\n");

        assertTrue(result.contains("TOPLISTA"));
        assertTrue(result.contains("Viszlát!"));
    }

    @Test
    void shouldHandleLoadGameOption() {
        String result = runMain("2\n4\n");

        assertTrue(result.contains(
                "Nem sikerült betölteni a játékot:"));
    }

    @Test
    void shouldStartNewGame() {
        String result = runMain(
                "1\nAnna\n3\n4\n");

        assertTrue(result.contains(
                "A kezdőpálya betöltve."));
        assertTrue(result.contains("JÁTÉKTÁBLA"));
        assertTrue(result.contains("Aktuális játékos: Anna"));
    }

    @Test
    void shouldReturnToMenuDuringGame() {
        String result = runMain(
                "1\nAnna\n3\n4\n");

        assertTrue(result.contains("=== RUSH HOUR ==="));
        assertTrue(result.contains("Viszlát!"));
    }

    @Test
    void shouldRejectInvalidVehicleIdentifier() {
        String result = runMain(
                "1\nAnna\n1\nXX\n3\n4\n");

        assertTrue(result.contains(
                "Érvénytelen járműazonosító!"));
    }

    @Test
    void shouldRejectInvalidDistance() {
        String result = runMain(
                "1\nAnna\n1\nZ\nabc\n3\n4\n");

        assertTrue(result.contains(
                "Adj meg egy egész számot!"));
    }

    @Test
    void shouldRejectMoveOfMissingVehicle() {
        String result = runMain(
                "1\nAnna\n1\nZ\n1\n3\n4\n");

        assertTrue(result.contains("Érvénytelen lépés!"));
    }

    @Test
    void shouldSaveGameSuccessfully() {
        String result = runMain(
                "1\nAnna\n2\n3\n4\n");

        assertTrue(result.contains(
                "Játék sikeresen elmentve!"));
    }

    @Test
    void shouldLoadSavedGameSuccessfully() {
        runMain("1\nAnna\n2\n3\n4\n");

        output.reset();

        String result = runMain("2\n3\n4\n");

        assertTrue(result.contains(
                "Játék sikeresen betöltve!"));
    }


    @Test
    void shouldSaveWinnerSuccessfully() throws Exception {
        Path databasePath =
                temporaryDirectory.resolve("winner-test.db");

        Player winner = new Player("Anna", PlayerType.HUMAN);

        System.setOut(new PrintStream(
                output, true, StandardCharsets.UTF_8));

        Main.saveWinner(winner, databasePath);

        DatabaseManager databaseManager =
                new DatabaseManager(databasePath);

        assertEquals(
                1,
                databaseManager.getLeaderboard().get("Anna"));

        assertTrue(output.toString(StandardCharsets.UTF_8)
                .contains("sikeresen elmentve"));
    }


    @Test
    void shouldHandleWinnerSaveDatabaseError() {
        Path invalidDatabasePath =
                temporaryDirectory.resolve("missing")
                        .resolve("winner.db");

        Player winner = new Player("Anna", PlayerType.HUMAN);

        PrintStream testOutput = new PrintStream(
                output, true, StandardCharsets.UTF_8);

        System.setOut(testOutput);

        Main.saveWinner(winner, invalidDatabasePath);

        assertTrue(output.toString(StandardCharsets.UTF_8)
                .contains("Nem sikerült elmenteni a győzelmet"));
    }

    private String runMain(final String input) {
        ByteArrayInputStream inputStream =
                new ByteArrayInputStream(
                        input.getBytes(StandardCharsets.UTF_8));

        System.setIn(inputStream);
        System.setOut(new PrintStream(
                output, true, StandardCharsets.UTF_8));

        Main.main(new String[0]);

        return output.toString(StandardCharsets.UTF_8);
    }
}
