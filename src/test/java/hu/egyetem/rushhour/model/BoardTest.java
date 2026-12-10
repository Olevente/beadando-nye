
package hu.egyetem.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void shouldAddAndFindVehicle() {
        Board board = new Board(6);
        Vehicle vehicle = new Vehicle('A', 2, true, 2, 0);

        board.addVehicle(vehicle);

        assertTrue(board.getVehicle('A').isPresent());
        assertEquals(1, board.getVehicles().size());
    }

    @Test
    void shouldRejectVehicleOutsideBoard() {
        Board board = new Board(6);
        Vehicle vehicle = new Vehicle('A', 2, true, 2, 5);

        assertThrows(
                IllegalArgumentException.class,
                () -> board.addVehicle(vehicle));
    }

    @Test
    void shouldRejectOverlappingVehicles() {
        Board board = new Board(6);
        board.addVehicle(new Vehicle('A', 2, true, 2, 0));

        assertThrows(
                IllegalArgumentException.class,
                () -> board.addVehicle(
                        new Vehicle('B', 2, false, 1, 1)));
    }

    @Test
    void shouldMoveVehicleWhenPathIsClear() {
        Board board = new Board(6);
        board.addVehicle(new Vehicle('A', 2, true, 2, 0));

        assertTrue(board.moveVehicle('A', 2));
        assertEquals(2, board.getVehicle('A').orElseThrow().getColumn());
    }

    @Test
    void shouldRejectMoveIntoAnotherVehicle() {
        Board board = new Board(6);
        board.addVehicle(new Vehicle('A', 2, true, 2, 0));
        board.addVehicle(new Vehicle('B', 2, false, 1, 3));

        assertFalse(board.moveVehicle('A', 2));
        assertEquals(0, board.getVehicle('A').orElseThrow().getColumn());
    }

    @Test
    void shouldRejectUnknownVehicle() {
        Board board = new Board(6);

        assertFalse(board.moveVehicle('Z', 1));
    }

    @Test
    void shouldNotJumpOverAnotherVehicle() {
        Board board = new Board(6);

        board.addVehicle(new Vehicle('A', 2, true, 2, 0));
        board.addVehicle(new Vehicle('B', 2, false, 1, 2));

        assertFalse(board.moveVehicle('A', 3));

        assertEquals(
                0,
                board.getVehicle('A').orElseThrow().getColumn());
    }

    @Test
    void shouldMoveVerticalVehicle() {
        Board board = new Board(6);

        board.addVehicle(new Vehicle('A', 2, false, 0, 0));

        assertTrue(board.moveVehicle('A', 2));

        assertEquals(
                2,
                board.getVehicle('A').orElseThrow().getRow());
    }

    @Test
    void shouldSetTargetVehicle() {
        Board board = new Board(6);
        Vehicle target = new Vehicle('A', 2, true, 2, 0);
        board.addVehicle(target);

        board.setTargetVehicle('A');

        assertFalse(board.isTargetAtExit());
    }

    @Test
    void shouldDetectTargetAtExit() {
        Board board = new Board(6);
        Vehicle target = new Vehicle('A', 2, true, 2, 4);
        board.addVehicle(target);
        board.setTargetVehicle('A');

        assertTrue(board.isTargetAtExit());
    }

    @Test
    void shouldCreateRectangularBoard() {
        Board board = new Board(6, 12);

        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
        assertEquals(6, board.getSize());
    }

    @Test
    void shouldRejectInvalidBoardDimensions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(0, 12));

        assertThrows(
                IllegalArgumentException.class,
                () -> new Board(6, 0));
    }

    @Test
    void shouldAllowVehicleAtRightEdgeOfRectangularBoard() {
        Board board = new Board(6, 12);

        board.addVehicle(new Vehicle('A', 2, true, 2, 10));

        assertEquals(
                10,
                board.getVehicle('A').orElseThrow().getColumn());
    }

    @Test
    void shouldRejectVehicleOutsideRectangularBoard() {
        Board board = new Board(6, 12);

        assertThrows(
                IllegalArgumentException.class,
                () -> board.addVehicle(
                        new Vehicle('A', 2, true, 2, 11)));
    }

    @Test
    void shouldRejectVerticalVehicleOutsideRectangularBoard() {
        Board board = new Board(6, 12);

        assertThrows(
                IllegalArgumentException.class,
                () -> board.addVehicle(
                        new Vehicle('A', 2, false, 5, 3)));
    }

    @Test
    void shouldMoveVehicleOnRectangularBoard() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', 2, true, 2, 0));

        assertTrue(board.moveVehicle('A', 10));

        assertEquals(
                10,
                board.getVehicle('A').orElseThrow().getColumn());
    }
}
