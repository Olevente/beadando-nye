
package hu.egyetem.rushhour.model;

import java.util.Random;

/**
 * Véletlenszerű Rush Hour játéktáblákat készít.
 */
public final class BoardGenerator {

    /** A tábla sorainak száma. */
    private static final int BOARD_ROWS = 6;

    /** A tábla oszlopainak száma. */
    private static final int BOARD_COLUMNS = 12;

    /** A járművek minimális hossza. */
    private static final int MIN_VEHICLE_LENGTH = 2;

    /** A járművek maximális hossza. */
    private static final int MAX_VEHICLE_LENGTH = 3;

    /** A generált további járművek száma. */
    private static final int EXTRA_VEHICLES = 8;

    /** Egy jármű elhelyezésének maximális próbálkozásai. */
    private static final int MAX_PLACEMENT_ATTEMPTS = 100;

    /** A teljes pályagenerálás maximális próbálkozásai. */
    private static final int MAX_BOARD_ATTEMPTS = 100;

    /** Az emberi céljármű sora. */
    private static final int HUMAN_TARGET_ROW = 1;

    /** A számítógépes céljármű sora. */
    private static final int COMPUTER_TARGET_ROW = 4;

    /** Az emberi céljármű legkisebb kezdőoszlopa. */
    private static final int HUMAN_MIN_COLUMN = 5;

    /** Az emberi céljármű legnagyobb kezdőoszlopa. */
    private static final int HUMAN_MAX_COLUMN = 9;

    /** A számítógépes céljármű legkisebb kezdőoszlopa. */
    private static final int COMPUTER_MIN_COLUMN = 2;

    /** A számítógépes céljármű legnagyobb kezdőoszlopa. */
    private static final int COMPUTER_MAX_COLUMN = 5;

    /** Véletlenszám-generátor. */
    private final Random random = new Random();

    /**
     * Létrehoz egy véletlenszerű, ellenőrzött pályát.
     *
     * @return a létrehozott játéktábla
     */
    public Board generate() {
        for (int attempt = 0;
             attempt < MAX_BOARD_ATTEMPTS;
             attempt++) {
            Board board = createBoard();

            if (BoardValidator.isPlayable(board)) {
                return board;
            }
        }

        throw new IllegalStateException(
                "Nem sikerült megfelelő pályát generálni.");
    }

    private Board createBoard() {
        Board board = new Board(BOARD_ROWS, BOARD_COLUMNS);

        int humanColumn = random.nextInt(
                HUMAN_MIN_COLUMN, HUMAN_MAX_COLUMN + 1);
        int computerColumn = random.nextInt(
                COMPUTER_MIN_COLUMN, COMPUTER_MAX_COLUMN + 1);

        board.addVehicle(new Vehicle(
                'A', MIN_VEHICLE_LENGTH, true,
                HUMAN_TARGET_ROW, humanColumn));

        board.addVehicle(new Vehicle(
                'B', MIN_VEHICLE_LENGTH, true,
                COMPUTER_TARGET_ROW, computerColumn));

        board.setTargetVehicle(PlayerType.HUMAN, 'A');
        board.setTargetVehicle(PlayerType.COMPUTER, 'B');

        for (int i = 0; i < EXTRA_VEHICLES; i++) {
            char vehicleId = (char) ('C' + i);
            placeRandomVehicle(board, vehicleId);
        }

        return board;
    }

    private void placeRandomVehicle(
            final Board board, final char vehicleId) {

        for (int attempt = 0;
             attempt < MAX_PLACEMENT_ATTEMPTS;
             attempt++) {

            boolean horizontal = random.nextBoolean();
            int length = random.nextInt(
                    MIN_VEHICLE_LENGTH, MAX_VEHICLE_LENGTH + 1);

            int maxRow = horizontal
                    ? BOARD_ROWS - 1
                    : BOARD_ROWS - length;

            int maxColumn = horizontal
                    ? BOARD_COLUMNS - length
                    : BOARD_COLUMNS - 1;

            int row = random.nextInt(maxRow + 1);
            int column = random.nextInt(maxColumn + 1);

            try {
                board.addVehicle(new Vehicle(
                        vehicleId, length, horizontal, row, column));
                return;
            } catch (IllegalArgumentException exception) {
                // Ütközés esetén új elhelyezést próbálunk.
            }
        }
    }
}
