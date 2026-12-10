
package hu.egyetem.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
        return makeMoveWithDetails(game).isPresent();
    }

    /**
     * Végrehajt egy véletlenszerű, érvényes gépi lépést.
     *
     * @param game az aktuális játék
     * @return a végrehajtott lépés adatai, vagy üres érték, ha nem lépett
     */
    public Optional<MoveResult> makeMoveWithDetails(final Game game) {
        if (game == null || game.isFinished()
                || game.getCurrentPlayer().getType()
                != PlayerType.COMPUTER) {
            return Optional.empty();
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
            return Optional.empty();
        }
        Collections.shuffle(moves, random);
        Move selected = moves.get(0);
        Vehicle vehicle = board.getVehicle(selected.vehicleId())
                .orElseThrow();
        if (!game.makeMove(selected.vehicleId(), selected.distance())) {
            return Optional.empty();
        }
        return Optional.of(new MoveResult(
                selected.vehicleId(), selected.distance(),
                vehicle.isHorizontal()));
    }

    /** A gép által végrehajtott lépés adatai. */
    public record MoveResult(
            char vehicleId, int distance, boolean horizontal) { }

    private record Move(char vehicleId, int distance) { }
}
