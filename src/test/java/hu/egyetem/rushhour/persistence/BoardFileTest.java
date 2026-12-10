
package hu.egyetem.rushhour.persistence;

import hu.egyetem.rushhour.model.Board;
import hu.egyetem.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A BoardFile mentési és betöltési műveleteit teszteli.
 */
public class BoardFileTest {

    /**
     * Ellenőrzi a tábla mentését és visszatöltését.
     *
     * @throws IOException ha a fájlművelet sikertelen
     */
    @Test
    void shouldSaveAndLoadBoard() throws IOException {
        Board original = new Board(6);
        original.addVehicle(new Vehicle('A', 2, true, 2, 1));
        original.addVehicle(new Vehicle('B', 3, false, 0, 3));
        original.setTargetVehicle('A');

        Path path = Files.createTempFile("rush-hour", ".txt");

        try {
            BoardFile boardFile = new BoardFile();
            boardFile.save(original, path);

            Board loaded = boardFile.load(path);

            assertEquals(6, loaded.getSize());
            assertEquals(2, loaded.getVehicles().size());

            Vehicle loadedA = loaded.getVehicle('A').orElseThrow();
            assertEquals(2, loadedA.getLength());
            assertTrue(loadedA.isHorizontal());
            assertEquals(2, loadedA.getRow());
            assertEquals(1, loadedA.getColumn());
            assertEquals('A', loaded.getTargetVehicleId().orElseThrow());
        } finally {
            Files.deleteIfExists(path);
        }
    }

    /**
     * Ellenőrzi, hogy az üres fájl betöltése hibát okoz.
     *
     * @throws IOException ha a fájlművelet sikertelen
     */
    @Test
    void shouldRejectEmptyFile() throws IOException {
        Path path = Files.createTempFile("rush-hour-empty", ".txt");

        try {
            BoardFile boardFile = new BoardFile();

            org.junit.jupiter.api.Assertions.assertThrows(
                    IOException.class,
                    () -> boardFile.load(path)
            );
        } finally {
            Files.deleteIfExists(path);
        }
    }

    /**
     * Ellenőrzi a céljármű nélküli tábla mentését és betöltését.
     *
     * @throws IOException ha a fájlművelet sikertelen
     */
    @Test
    void shouldSaveAndLoadBoardWithoutTarget()
            throws IOException {
        Board original = new Board(6);
        original.addVehicle(new Vehicle('B', 2, true, 1, 1));

        Path path = Files.createTempFile("rush-hour-no-target", ".txt");

        try {
            BoardFile boardFile = new BoardFile();
            boardFile.save(original, path);

            Board loaded = boardFile.load(path);

            assertEquals(6, loaded.getSize());
            assertTrue(loaded.getTargetVehicleId().isEmpty());
            assertEquals(1, loaded.getVehicles().size());
        } finally {
            Files.deleteIfExists(path);
        }
    }


}
