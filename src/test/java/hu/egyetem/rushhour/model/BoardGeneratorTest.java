
package hu.egyetem.rushhour.model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BoardGeneratorTest {

    @Test
    void shouldGenerateSixByTwelveBoard() {
        Board board = new BoardGenerator().generate();

        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
    }

    @Test
    void shouldGenerateBothTargetVehicles() {
        Board board = new BoardGenerator().generate();

        assertTrue(board.getTargetVehicleId(PlayerType.HUMAN)
                .isPresent());
        assertTrue(board.getTargetVehicleId(PlayerType.COMPUTER)
                .isPresent());
    }

    @Test
    void shouldGenerateHorizontalTargetVehicles() {
        Board board = new BoardGenerator().generate();

        Vehicle humanTarget = board.getVehicle(
                board.getTargetVehicleId(PlayerType.HUMAN)
                        .orElseThrow()).orElseThrow();

        Vehicle computerTarget = board.getVehicle(
                board.getTargetVehicleId(PlayerType.COMPUTER)
                        .orElseThrow()).orElseThrow();

        assertTrue(humanTarget.isHorizontal());
        assertTrue(computerTarget.isHorizontal());
    }

    @Test
    void shouldGenerateUniqueVehicleIds() {
        Board board = new BoardGenerator().generate();
        Set<Character> vehicleIds = new HashSet<>();

        for (Vehicle vehicle : board.getVehicles()) {
            assertTrue(vehicleIds.add(vehicle.getId()));
        }
    }

    @Test
    void shouldGenerateVehiclesInsideBoard() {
        Board board = new BoardGenerator().generate();

        for (Vehicle vehicle : board.getVehicles()) {
            assertTrue(vehicle.getRow() >= 0);
            assertTrue(vehicle.getColumn() >= 0);

            if (vehicle.isHorizontal()) {
                assertTrue(
                        vehicle.getColumn() + vehicle.getLength()
                                <= board.getColumns());
                assertTrue(vehicle.getRow() < board.getRows());
            } else {
                assertTrue(
                        vehicle.getRow() + vehicle.getLength()
                                <= board.getRows());
                assertTrue(vehicle.getColumn() < board.getColumns());
            }
        }
    }

    @Test
    void shouldGenerateMultipleValidBoards() {
        BoardGenerator generator = new BoardGenerator();

        for (int i = 0; i < 50; i++) {
            Board board = generator.generate();

            assertEquals(6, board.getRows());
            assertEquals(12, board.getColumns());
            assertTrue(board.getTargetVehicleId(PlayerType.HUMAN)
                    .isPresent());
            assertTrue(board.getTargetVehicleId(PlayerType.COMPUTER)
                    .isPresent());
        }
    }
}
