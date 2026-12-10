
package hu.egyetem.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A számítógép által irányított játékos lépéseit kezeli.
 */
public final class AIPlayer {

    /** Véletlenszerű lépésválasztás. */
    private final Random random;

    /** Létrehoz egy véletlen lépéseket választó ellenfelet. */
    public AIPlayer() {
        this(new Random());
    }

    AIPlayer(final Random randomSource) {
        if (randomSource == null) {
            throw new IllegalArgumentException(
                    "A véletlengenerátor nem lehet null.");
        }
        this.random = randomSource;
    }

    /**
     * Megpróbál végrehajtani egy érvényes számítógépes lépést.
     *
     * @param game az aktuális játék
     * @return igaz, ha sikerült lépni
     */
    public boolean makeMove(final Game game) {
        if (game == null || game.isFinished()
                || game.getCurrentPlayer().getType()
                != PlayerType.COMPUTER) {
            return false;
        }

        Board board = game.getBoard();
        List<Move> moves = new ArrayList<>();
        for (Vehicle vehicle : board.getVehicles()) {
            for (int distance = -Math.max(board.getRows(), board.getColumns());
                 distance <= Math.max(board.getRows(), board.getColumns());
                 distance++) {
                if (distance != 0
                        && board.canMoveVehicle(
                        vehicle.getId(), distance)) {
                    moves.add(new Move(vehicle.getId(), distance));
                }
            }
        }
        if (moves.isEmpty()) {
            return false;
        }
        Collections.shuffle(moves, random);
        Move selected = moves.get(0);
        return game.makeMove(selected.vehicleId(), selected.distance());
    }

    private record Move(char vehicleId, int distance) { }
}
