package hu.egyetem.rushhour.persistence;

import java.io.DataOutputStream;
import java.nio.file.Files;
import hu.egyetem.rushhour.model.Board;
import hu.egyetem.rushhour.model.Game;
import hu.egyetem.rushhour.model.Player;
import hu.egyetem.rushhour.model.PlayerType;
import hu.egyetem.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameFileTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndLoadGame() throws IOException {
        Board board = new Board(6);
        board.addVehicle(new Vehicle('A', 2, true, 2, 0));
        board.addVehicle(new Vehicle('B', 2, false, 0, 3));
        board.setTargetVehicle('A');

        Player first = new Player("Anna", PlayerType.HUMAN);
        Player second = new Player("Bela", PlayerType.COMPUTER);
        first.restoreWins(3);
        second.restoreWins(2);

        Game original = new Game(board, first, second);
        assertTrue(original.makeMove('B', 1));

        Path file = tempDir.resolve("game.save");
        GameFile.save(original, file);

        Game loaded = GameFile.load(file);

        assertEquals(6, loaded.getBoard().getSize());
        assertEquals(2, loaded.getBoard().getVehicles().size());
        assertEquals('A',
                loaded.getBoard().getTargetVehicleId().orElseThrow());

        assertEquals("Anna", loaded.getFirstPlayer().getName());
        assertEquals(PlayerType.HUMAN,
                loaded.getFirstPlayer().getType());
        assertEquals(3, loaded.getFirstPlayer().getWins());

        assertEquals("Bela", loaded.getSecondPlayer().getName());
        assertEquals(PlayerType.COMPUTER,
                loaded.getSecondPlayer().getType());
        assertEquals(2, loaded.getSecondPlayer().getWins());

        assertEquals(1, loaded.getMoveCount());
        assertFalse(loaded.isFinished());
        assertNull(loaded.getWinner());
        assertEquals("Bela", loaded.getCurrentPlayer().getName());
    }

    @Test
    void shouldSaveAndLoadFinishedGame() throws IOException {
        Board board = new Board(6);
        board.addVehicle(new Vehicle('A', 2, true, 2, 3));        board.setTargetVehicle('A');

        Player first = new Player("Anna", PlayerType.HUMAN);
        Player second = new Player("Bela", PlayerType.COMPUTER);

        Game original = new Game(board, first, second);
        assertFalse(original.makeMove('A', 0));
        assertTrue(original.makeMove('A', 1));

        Path file = tempDir.resolve("finished-game.save");
        GameFile.save(original, file);

        Game loaded = GameFile.load(file);

        assertTrue(loaded.isFinished());
        assertNotNull(loaded.getWinner());
        assertEquals("Anna", loaded.getWinner().getName());
        assertEquals(1, loaded.getFirstPlayer().getWins());
    }
    @Test
    void shouldRejectEmptyFile() throws IOException {
        Path file = tempDir.resolve("empty.save");
        Files.createFile(file);

        assertThrows(IOException.class, () -> GameFile.load(file));
    }
    @Test
    void shouldRejectUnsupportedVersion() throws IOException {
        Path file = tempDir.resolve("wrong-version.save");

        try (DataOutputStream output = new DataOutputStream(
                Files.newOutputStream(file))) {
            output.writeInt(99);
        }

        assertThrows(IOException.class, () -> GameFile.load(file));
    }
    @Test
    void shouldRejectMissingFile() {
        Path file = tempDir.resolve("missing.save");

        assertThrows(IOException.class, () -> GameFile.load(file));
    }
}