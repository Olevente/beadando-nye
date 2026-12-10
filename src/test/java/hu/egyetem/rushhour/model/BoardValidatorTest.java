
package hu.egyetem.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardValidatorTest {

    @Test
    void shouldAcceptBoardWithClearExitLanes() {
        Board board = createBoard();

        assertTrue(BoardValidator.isPlayable(board));
    }

    @Test
    void shouldRejectNullBoard() {
        assertFalse(BoardValidator.isPlayable(null));
    }

    @Test
    void shouldRejectBoardWithoutHumanTarget() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('B', 2, true, 4, 1));
        board.setTargetVehicle(PlayerType.COMPUTER, 'B');

        assertFalse(BoardValidator.isPlayable(board));
    }

    @Test
    void shouldRejectBoardWithoutComputerTarget() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', 2, true, 2, 9));
        board.setTargetVehicle(PlayerType.HUMAN, 'A');

        assertFalse(BoardValidator.isPlayable(board));
    }

    @Test
    void shouldRejectBlockedHumanExit() {
        Board board = createBoard();
        board.addVehicle(new Vehicle('C', 3, false, 0, 11));

        assertFalse(BoardValidator.isPlayable(board));
    }

    @Test
    void shouldRejectBlockedComputerExit() {
        Board board = createBoard();
        board.addVehicle(new Vehicle('C', 3, false, 3, 0));

        assertFalse(BoardValidator.isPlayable(board));
    }

    @Test
    void shouldRejectVerticalTargetVehicle() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle('A', 2, false, 0, 9));
        board.addVehicle(new Vehicle('B', 2, true, 4, 1));
        board.setTargetVehicle(PlayerType.COMPUTER, 'B');

        assertFalse(BoardValidator.isPlayable(board));
    }

    private Board createBoard() {
        Board board = new Board(6, 12);

        board.addVehicle(new Vehicle('A', 2, true, 2, 9));
        board.addVehicle(new Vehicle('B', 2, true, 4, 1));

        board.setTargetVehicle(PlayerType.HUMAN, 'A');
        board.setTargetVehicle(PlayerType.COMPUTER, 'B');

        return board;
    }
}
