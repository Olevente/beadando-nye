
package hu.egyetem.rushhour.persistence;

import hu.egyetem.rushhour.model.Board;
import hu.egyetem.rushhour.model.Game;
import hu.egyetem.rushhour.model.Player;
import hu.egyetem.rushhour.model.PlayerType;
import hu.egyetem.rushhour.model.Vehicle;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A teljes játékállás mentését és betöltését kezeli.
 */
public final class GameFile {

    /** A mentési fájl formátumának verziója. */
    private static final int FILE_VERSION = 2;

    /** A segédosztály nem példányosítható. */
    private GameFile() {
        throw new UnsupportedOperationException("Segédosztály.");
    }

    /**
     * Elmenti a teljes játékállást.
     *
     * @param game a mentendő játék
     * @param path a mentési fájl helye
     * @throws IOException fájlkezelési hiba esetén
     */
    public static void save(final Game game, final Path path)
            throws IOException {
        try (DataOutputStream output = new DataOutputStream(
                Files.newOutputStream(path))) {

            output.writeInt(FILE_VERSION);
            writeBoard(output, game.getBoard());
            writePlayer(output, game.getFirstPlayer());
            writePlayer(output, game.getSecondPlayer());

            output.writeBoolean(
                    game.getCurrentPlayer() == game.getFirstPlayer());
            output.writeInt(game.getMoveCount());
            output.writeBoolean(game.isFinished());

            if (game.getWinner() == null) {
                output.writeBoolean(false);
            } else {
                output.writeBoolean(true);
                output.writeBoolean(
                        game.getWinner() == game.getFirstPlayer());
            }
        }
    }

    /**
     * Betölti a mentett játékállást.
     *
     * @param path a mentési fájl helye
     * @return a betöltött játék
     * @throws IOException fájlkezelési vagy formátumhiba esetén
     */
    public static Game load(final Path path) throws IOException {
        try (DataInputStream input = new DataInputStream(
                Files.newInputStream(path))) {

            int version = input.readInt();
            if (version != FILE_VERSION) {
                throw new IOException("Nem támogatott mentési verzió.");
            }

            Board board = readBoard(input);
            Player firstPlayer = readPlayer(input);
            Player secondPlayer = readPlayer(input);

            boolean firstIsCurrent = input.readBoolean();
            int moveCount = input.readInt();
            boolean finished = input.readBoolean();

            Player winner = null;
            if (input.readBoolean()) {
                winner = input.readBoolean()
                        ? firstPlayer : secondPlayer;
            }

            Game game = new Game(board, firstPlayer, secondPlayer);
            Player currentPlayer = firstIsCurrent
                    ? firstPlayer : secondPlayer;

            game.restoreState(
                    currentPlayer, winner, moveCount, finished);

            return game;
        } catch (IllegalArgumentException
                 | IllegalStateException exception) {
            throw new IOException(
                    "Érvénytelen mentési adat.", exception);
        }
    }

    private static void writeBoard(
            final DataOutputStream output, final Board board)
            throws IOException {
        output.writeInt(board.getRows());
        output.writeInt(board.getColumns());

        for (PlayerType playerType : PlayerType.values()) {
            boolean hasTarget = board
                    .getTargetVehicleId(playerType).isPresent();

            output.writeBoolean(hasTarget);

            if (hasTarget) {
                output.writeChar(board
                        .getTargetVehicleId(playerType).orElseThrow());
            }
        }

        output.writeInt(board.getVehicles().size());

        for (Vehicle vehicle : board.getVehicles()) {
            output.writeChar(vehicle.getId());
            output.writeInt(vehicle.getLength());
            output.writeBoolean(vehicle.isHorizontal());
            output.writeInt(vehicle.getRow());
            output.writeInt(vehicle.getColumn());
        }
    }

    private static Board readBoard(final DataInputStream input)
            throws IOException {
        int rows = input.readInt();
        int columns = input.readInt();

        if (rows <= 0 || columns <= 0) {
            throw new IOException("Érvénytelen táblaméret.");
        }

        boolean[] hasTargets = new boolean[PlayerType.values().length];
        char[] targetIds = new char[PlayerType.values().length];

        for (PlayerType playerType : PlayerType.values()) {
            int index = playerType.ordinal();
            hasTargets[index] = input.readBoolean();

            if (hasTargets[index]) {
                targetIds[index] = input.readChar();
            }
        }

        Board board = new Board(rows, columns);

        int vehicleCount = input.readInt();
        if (vehicleCount < 0 || vehicleCount > rows * columns) {
            throw new IOException("Érvénytelen járműszám.");
        }

        for (int i = 0; i < vehicleCount; i++) {
            char id = input.readChar();
            int length = input.readInt();
            boolean horizontal = input.readBoolean();
            int row = input.readInt();
            int column = input.readInt();

            board.addVehicle(
                    new Vehicle(id, length, horizontal, row, column));
        }

        for (PlayerType playerType : PlayerType.values()) {
            int index = playerType.ordinal();

            if (hasTargets[index]) {
                board.setTargetVehicle(
                        playerType, targetIds[index]);
            }
        }

        return board;
    }

    private static void writePlayer(
            final DataOutputStream output, final Player player)
            throws IOException {
        output.writeUTF(player.getName());
        output.writeUTF(player.getType().name());
        output.writeInt(player.getWins());
    }

    private static Player readPlayer(final DataInputStream input)
            throws IOException {
        String name = input.readUTF();
        PlayerType type = PlayerType.valueOf(input.readUTF());
        int wins = input.readInt();

        Player player = new Player(name, type);
        player.restoreWins(wins);

        return player;
    }
}
