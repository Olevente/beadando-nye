
package hu.egyetem.rushhour.model;

/** A játék menetét kezeli. */
public final class Game {

    /** A játéktábla. */
    private final Board board;

    /** Az első játékos. */
    private final Player firstPlayer;

    /** A második játékos. */
    private final Player secondPlayer;

    /** Az aktuális játékos. */
    private Player currentPlayer;

    /** A győztes játékos. */
    private Player winner;

    /** A megtett lépések száma. */
    private int moveCount;

    /** Befejeződött-e a játék. */
    private boolean finished;

    /**
     * Létrehoz egy új játékot.
     *
     * @param gameBoard játéktábla
     * @param playerOne első játékos
     * @param playerTwo második játékos
     */
    public Game(
            final Board gameBoard,
            final Player playerOne,
            final Player playerTwo) {

        if (gameBoard == null || playerOne == null
                || playerTwo == null) {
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

    /**
     * Visszaadja a játéktáblát.
     *
     * @return játéktábla
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Visszaadja az első játékost.
     *
     * @return az első játékos
     */
    public Player getFirstPlayer() {
        return firstPlayer;
    }

    /**
     * Visszaadja a második játékost.
     *
     * @return a második játékos
     */
    public Player getSecondPlayer() {
        return secondPlayer;
    }

    /**
     * Visszaadja az aktuális játékost.
     *
     * @return aktuális játékos
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Visszaadja a győztest.
     *
     * @return győztes vagy null, ha még nincs győztes
     */
    public Player getWinner() {
        return winner;
    }

    /**
     * Visszaadja a lépések számát.
     *
     * @return lépések száma
     */
    public int getMoveCount() {
        return moveCount;
    }

    /**
     * Megadja, hogy befejeződött-e a játék.
     *
     * @return igaz, ha a játék befejeződött
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Megpróbálja végrehajtani a játékos lépését.
     *
     * @param vehicleId a jármű azonosítója
     * @param distance a mozgatás távolsága
     * @return igaz, ha a lépés sikeres
     */
    public boolean makeMove(
            final char vehicleId,
            final int distance) {

        if (finished || !board.moveVehicle(vehicleId, distance)) {
            return false;
        }

        moveCount++;

        if (board.isTargetAtExit(currentPlayer.getType())) {
            board.removeTargetVehicle(currentPlayer.getType());
            finishGame(currentPlayer);
        } else {
            switchPlayer();
        }

        return true;
    }

    /**
     * Befejezi a játékot és rögzíti a győztest.
     *
     * @param winningPlayer győztes játékos
     */
    public void finishGame(final Player winningPlayer) {
        if (finished) {
            throw new IllegalStateException(
                    "A játék már véget ért.");
        }

        if (winningPlayer != firstPlayer
                && winningPlayer != secondPlayer) {
            throw new IllegalArgumentException(
                    "Nem résztvevő játékos.");
        }

        winner = winningPlayer;
        winner.recordWin();
        finished = true;
    }

    /**
     * Visszaállítja a játék mentett állapotát.
     *
     * @param savedCurrentPlayer a mentett aktuális játékos
     * @param savedWinner a mentett győztes
     * @param savedMoveCount a mentett lépésszám
     * @param savedFinished a játék befejezettsége
     */
    public void restoreState(
            final Player savedCurrentPlayer,
            final Player savedWinner,
            final int savedMoveCount,
            final boolean savedFinished) {

        if (savedCurrentPlayer != firstPlayer
                && savedCurrentPlayer != secondPlayer) {
            throw new IllegalArgumentException(
                    "Nem résztvevő az aktuális játékos.");
        }

        if (savedWinner != null
                && savedWinner != firstPlayer
                && savedWinner != secondPlayer) {
            throw new IllegalArgumentException(
                    "Nem résztvevő a győztes.");
        }

        if (savedMoveCount < 0
                || savedFinished != (savedWinner != null)) {
            throw new IllegalArgumentException(
                    "Érvénytelen mentett játékállapot.");
        }

        currentPlayer = savedCurrentPlayer;
        winner = savedWinner;
        moveCount = savedMoveCount;
        finished = savedFinished;
    }

    private void switchPlayer() {
        currentPlayer = currentPlayer == firstPlayer
                ? secondPlayer : firstPlayer;
    }
}
