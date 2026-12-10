
package hu.egyetem.rushhour.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private Board board;
    private Player playerOne;
    private Player playerTwo;
    private Game game;

    @BeforeEach
    void setUp() {
        board = new Board(6);
        board.addVehicle(new Vehicle('A', 2, true, 2, 0));

        playerOne = new Player("Játékos 1", PlayerType.HUMAN);
        playerTwo = new Player("Játékos 2", PlayerType.COMPUTER);

        game = new Game(board, playerOne, playerTwo);
    }

    @Test
    void shouldStartWithFirstPlayer() {
        assertEquals(playerOne, game.getCurrentPlayer());
    }

    @Test
    void shouldSwitchPlayerAfterSuccessfulMove() {
        assertTrue(game.makeMove('A', 1));

        assertEquals(playerTwo, game.getCurrentPlayer());
    }

    @Test
    void shouldNotSwitchPlayerAfterInvalidMove() {
        assertFalse(game.makeMove('Z', 1));

        assertEquals(playerOne, game.getCurrentPlayer());
    }

    @Test
    void shouldCountSuccessfulMoves() {
        game.makeMove('A', 1);
        game.makeMove('A', -1);

        assertEquals(2, game.getMoveCount());
    }

    @Test
    void shouldFinishGameWithWinner() {
        game.finishGame(playerOne);

        assertTrue(game.isFinished());
        assertEquals(playerOne, game.getWinner());
        assertEquals(1, playerOne.getWins());
    }

    @Test
    void shouldRejectPlayerWhoIsNotParticipating() {
        Player outsider = new Player("Másik", PlayerType.HUMAN);

        assertThrows(
                IllegalArgumentException.class,
                () -> game.finishGame(outsider));
    }

    @Test
    void shouldNotAllowMovesAfterGameFinished() {
        game.finishGame(playerOne);

        assertFalse(game.makeMove('A', 1));
        assertEquals(0, game.getMoveCount());
    }

    @Test
    void shouldRejectSamePlayerTwice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(board, playerOne, playerOne));
    }

    @Test
    void shouldWinAutomaticallyWhenTargetReachesExit() {
        Board targetBoard = new Board(6);
        targetBoard.addVehicle(new Vehicle('A', 2, true, 2, 2));
        targetBoard.setTargetVehicle('A');

        Game targetGame = new Game(
                targetBoard, playerOne, playerTwo);

        assertTrue(targetGame.makeMove('A', 2));
        assertTrue(targetGame.isFinished());
        assertEquals(playerOne, targetGame.getWinner());
        assertEquals(1, playerOne.getWins());
    }

    @Test
    void shouldWinAutomaticallyWhenComputerTargetReachesExit() {
        Board targetBoard = new Board(6);
        targetBoard.addVehicle(new Vehicle('B', 2, true, 3, 1));
        targetBoard.setTargetVehicle(PlayerType.COMPUTER, 'B');

        Game targetGame = new Game(
                targetBoard, playerTwo, playerOne);

        assertTrue(targetGame.makeMove('B', -1));
        assertTrue(targetGame.isFinished());
        assertEquals(playerTwo, targetGame.getWinner());
        assertEquals(1, playerTwo.getWins());
    }
}
