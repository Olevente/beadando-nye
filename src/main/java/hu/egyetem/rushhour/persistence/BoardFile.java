
package hu.egyetem.rushhour.persistence;

import hu.egyetem.rushhour.model.Board;
import hu.egyetem.rushhour.model.PlayerType;
import hu.egyetem.rushhour.model.Vehicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * A játéktábla fájlba mentéséért és betöltéséért felel.
 */
public final class BoardFile {

    /** A sorok számának indexe a fájlban. */
    private static final int ROWS_INDEX = 0;

    /** Az oszlopok számának indexe a fájlban. */
    private static final int COLUMNS_INDEX = 1;

    /** Az emberi céljármű indexe a fájlban. */
    private static final int HUMAN_TARGET_INDEX = 2;

    /** A számítógépes céljármű indexe a fájlban. */
    private static final int COMPUTER_TARGET_INDEX = 3;

    /** Az első járműsor indexe a fájlban. */
    private static final int FIRST_VEHICLE_INDEX = 4;

    /** A jármű sorának indexe az adatok között. */
    private static final int VEHICLE_ROW_INDEX = 3;

    /** A jármű oszlopának indexe az adatok között. */
    private static final int VEHICLE_COLUMN_INDEX = 4;

    /** Egy járműsorban tárolt adatok száma. */
    private static final int VEHICLE_DATA_LENGTH = 5;

    /**
     * Elmenti a játéktáblát.
     *
     * @param board a mentendő játéktábla
     * @param path a mentés fájlútvonala
     * @throws IOException ha a fájlba írás sikertelen
     */
    public void save(final Board board, final Path path)
            throws IOException {
        if (board == null || path == null) {
            throw new IllegalArgumentException(
                    "A tábla és az elérési út nem lehet null.");
        }

        StringBuilder content = new StringBuilder();
        content.append(board.getRows()).append('\n');
        content.append(board.getColumns()).append('\n');

        content.append(board.getTargetVehicleId(PlayerType.HUMAN)
                .orElse('-')).append('\n');
        content.append(board.getTargetVehicleId(PlayerType.COMPUTER)
                .orElse('-')).append('\n');

        for (Vehicle vehicle : board.getVehicles()) {
            content.append(vehicle.getId()).append(',')
                    .append(vehicle.getLength()).append(',')
                    .append(vehicle.isHorizontal()).append(',')
                    .append(vehicle.getRow()).append(',')
                    .append(vehicle.getColumn()).append('\n');
        }

        Files.writeString(path, content.toString());
    }

    /**
     * Betölti a korábban elmentett játéktáblát.
     *
     * @param path a mentés fájlútvonala
     * @return a betöltött játéktábla
     * @throws IOException ha a fájl olvasása sikertelen
     */
    public Board load(final Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException(
                    "A fájl elérési útja nem lehet null.");
        }

        List<String> lines = Files.readAllLines(path);

        if (lines.size() < FIRST_VEHICLE_INDEX) {
            throw new IOException("Hiányos vagy üres pályafájl.");
        }

        try {
            int rows = Integer.parseInt(
                    cleanLine(lines.get(ROWS_INDEX)));
            int columns = Integer.parseInt(
                    cleanLine(lines.get(COLUMNS_INDEX)));

            Board board = new Board(rows, columns);

            for (int i = FIRST_VEHICLE_INDEX;
                 i < lines.size(); i++) {
                String[] data = lines.get(i).split(",");

                if (data.length != VEHICLE_DATA_LENGTH) {
                    throw new IOException(
                            "Hibás járműadat a pályafájlban.");
                }

                for (int j = 0; j < data.length; j++) {
                    data[j] = cleanLine(data[j]);
                }

                if (data[0].length() != 1
                        || !data[2].equalsIgnoreCase("true")
                        && !data[2].equalsIgnoreCase("false")) {
                    throw new IOException(
                            "Hibás járműadat a pályafájlban.");
                }

                Vehicle vehicle = new Vehicle(
                        data[0].charAt(0),
                        Integer.parseInt(data[1]),
                        Boolean.parseBoolean(data[2]),
                        Integer.parseInt(data[VEHICLE_ROW_INDEX]),
                        Integer.parseInt(
                                data[VEHICLE_COLUMN_INDEX]));

                board.addVehicle(vehicle);
            }

            setTargetIfPresent(
                    board,
                    PlayerType.HUMAN,
                    cleanLine(lines.get(HUMAN_TARGET_INDEX)));

            setTargetIfPresent(
                    board,
                    PlayerType.COMPUTER,
                    cleanLine(lines.get(COMPUTER_TARGET_INDEX)));

            return board;
        } catch (IllegalArgumentException exception) {
            throw new IOException(
                    "Érvénytelen adat a pályafájlban.", exception);
        }
    }

    private String cleanLine(final String value) {
        return value.replace("\uFEFF", "").trim();
    }

    private void setTargetIfPresent(
            final Board board,
            final PlayerType playerType,
            final String targetId) {
        if (!targetId.equals("-")) {
            if (targetId.length() != 1) {
                throw new IllegalArgumentException(
                        "Érvénytelen céljármű-azonosító.");
            }

            board.setTargetVehicle(
                    playerType, targetId.charAt(0));
        }
    }
}
