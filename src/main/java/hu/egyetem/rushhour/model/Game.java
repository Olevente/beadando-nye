
package hu.egyetem.rushhour.model;

/** A játék menetét kezeli. */
public final class Game {

    /** */
    private final Board board;
    /** */
    private final Player firstPlayer;
    /** */
    private final Player secondPlayer;
    /** */
    private Player currentPlayer;
    /** */
    private Player winner;
    /** */
    private int moveCount;
    /** */
    private boolean finished;

    /**
     * @param gameBoard játéktábla
     * @param playerOne első játékos
     * @param playerTwo második játékos
     */
    public Game(final Board gameBoard, final Player playerOne,
                final Player playerTwo) {
        if (gameBoard == null || playerOne == null || playerTwo == null) {
            throw new IllegalArgumentException("Null paraméter.");
        }
        if (playerOne == playerTwo) {
            throw new IllegalArgumentException("Azonos játékosok.");
        }

        this.board = gameBoard;
        this.firstPlayer = playerOne;
        this.secondPlayer = playerTwo;
        this.currentPlayer = playerOne;
        this.moveCount = 0;
        this.finished = false;
    }

    /** @return játéktábla */
    public Board getBoard() {
        return board;
    }

    /** @return aktuális játékos */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /** @return győztes */
    public Player getWinner() {
        return winner;
    }

    /** @return lépések száma */
    public int getMoveCount() {
        return moveCount;
    }

    /** @return befejeződött-e a játék */
    public boolean isFinished() {
        return finished;
    }

    /**
     * @param vehicleId a jármű azonosítója
     * @param distance a mozgatás távolsága
     * @return true, ha a lépés sikeres
     */
    public boolean makeMove(final char vehicleId, final int distance) {
        if (finished || !board.moveVehicle(vehicleId, distance)) {
            return false;
        }

        moveCount++;

        if (board.isTargetAtExit()) {
            board.removeTargetVehicle();
            finishGame(currentPlayer);
        } else {
            switchPlayer();
        }

        return true;
    }
    /**
     * @param winningPlayer győztes játékos
     */
    public void finishGame(final Player winningPlayer) {
        if (finished) {
            throw new IllegalStateException("A játék már véget ért.");
        }
        if (winningPlayer != firstPlayer
                && winningPlayer != secondPlayer) {
            throw new IllegalArgumentException("Nem résztvevő játékos.");
        }

        winner = winningPlayer;
        winner.recordWin();
        finished = true;
    }

    private void switchPlayer() {
        currentPlayer = currentPlayer == firstPlayer
                ? secondPlayer : firstPlayer;
    }
}

