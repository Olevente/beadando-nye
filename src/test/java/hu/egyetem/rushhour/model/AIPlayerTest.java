
package hu.egyetem.rushhour.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AIPlayerTest {

    private Board board;
    private Player human;
    private Player computer;
    private Game game;
    private AIPlayer aiPlayer;

    @BeforeEach
    void setUp() {
        board = new Board(6, 12);

        board.addVehicle(new Vehicle('A', 2, true, 2, 5));
        board.addVehicle(new Vehicle('B', 2, true, 4, 3));

        board.setTargetVehicle(PlayerType.HUMAN, 'A');
        board.setTargetVehicle(PlayerType.COMPUTER, 'B');

        human = new Player("Játékos", PlayerType.HUMAN);
        computer = new Player("Számítógép", PlayerType.COMPUTER);

        game = new Game(board, human, computer);
        aiPlayer = new AIPlayer();
    }

    @Test
    void shouldNotMoveDuringHumanTurn() {
        assertFalse(aiPlayer.makeMove(game));
        assertEquals(human, game.getCurrentPlayer());
    }

    @Test
    void shouldMoveDuringComputerTurn() {
        assertTrue(game.makeMove('A', 1));

        assertTrue(aiPlayer.makeMove(game));
        assertEquals(human, game.getCurrentPlayer());
    }

    @Test
    void shouldNotMoveWhenGameIsFinished() {
        game.finishGame(human);

        assertFalse(aiPlayer.makeMove(game));
    }

    @Test
    void shouldNotMoveWhenGameIsNull() {
        assertFalse(aiPlayer.makeMove(null));
    }

    @Test
    void shouldIncreaseMoveCountAfterAiMove() {
        assertTrue(game.makeMove('A', 1));
        int previousMoveCount = game.getMoveCount();

        assertTrue(aiPlayer.makeMove(game));
        assertEquals(previousMoveCount + 1, game.getMoveCount());
    }
}
