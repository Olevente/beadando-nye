
package hu.egyetem.rushhour.cli;

import hu.egyetem.rushhour.model.AIPlayer;
import hu.egyetem.rushhour.model.Board;
import hu.egyetem.rushhour.model.Game;
import hu.egyetem.rushhour.model.Player;
import hu.egyetem.rushhour.model.PlayerType;
import hu.egyetem.rushhour.model.Vehicle;
import hu.egyetem.rushhour.persistence.DatabaseManager;
import hu.egyetem.rushhour.persistence.BoardFile;
import hu.egyetem.rushhour.persistence.GameFile;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * A Rush Hour játék parancssoros belépési pontja.
 */
public final class Main {

    /** A mentési fájl helye. */
    private static final Path SAVE_PATH =
            Path.of("rush-hour.save");

    /** Kezdőpálya fájlja. */
    private static final Path BOARD_PATH = Path.of("board.txt");

    /** Beépített pálya méretei. */
    private static final int DEFAULT_ROWS = 6;
    /** Beépített pálya oszlopszáma. */
    private static final int DEFAULT_COLUMNS = 12;
    /** Személyautó hossza. */
    private static final int DEFAULT_CAR_LENGTH = 2;
    /** Teherautó hossza. */
    private static final int DEFAULT_TRUCK_LENGTH = 3;
    /** Emberi céljármű helye. */
    private static final int HUMAN_TARGET_ROW = 1;
    /** Emberi céljármű oszlopa. */
    private static final int HUMAN_TARGET_COLUMN = 4;
    /** Gépi céljármű sora. */
    private static final int COMPUTER_TARGET_ROW = 4;
    /** Gépi céljármű oszlopa. */
    private static final int COMPUTER_TARGET_COLUMN = 6;
    /** Nulla index. */
    private static final int ZERO = 0;
    /** Első oszlop. */
    private static final int FIRST_COLUMN = 1;
    /** Második sor. */
    private static final int SECOND_ROW = 2;
    /** Harmadik sor. */
    private static final int THIRD_ROW = 3;
    /** Ötödik oszlop. */
    private static final int FIFTH_COLUMN = 5;
    /** Tizedik oszlop. */
    private static final int TENTH_COLUMN = 9;

    /** Az adatbázis fájljának helye. */
    private static final Path DATABASE_PATH =
            Path.of("rush-hour.db");

    private Main() {
        throw new UnsupportedOperationException("Segédosztály.");
    }

    /**
     * Elindítja a játék főmenüjét.
     *
     * @param args parancssori argumentumok
     */
    public static void main(final String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                System.out.println("\n=== RUSH HOUR ===");
                System.out.println("1. Új játék");
                System.out.println("2. Mentett játék betöltése");
                System.out.println("3. Toplista");
                System.out.println("4. Kilépés");
                System.out.print("Választás: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        Player first = createPlayer(
                                scanner,
                                "Játékos neve: ",
                                PlayerType.HUMAN);
                        Player second = new Player(
                                "Számítógép", PlayerType.COMPUTER);

                        Board board = loadStartingBoard();
                        System.out.println("A kezdőpálya betöltve.");

                        Game newGame = new Game(
                                board, first, second);

                        playGame(scanner, newGame);
                        break;

                    case "2":
                        loadGame(scanner);
                        break;

                    case "3":
                        printLeaderboard();
                        break;

                    case "4":
                        running = false;
                        System.out.println("Viszlát!");
                        break;

                    default:
                        System.out.println("Érvénytelen választás!");
                        break;
                }
            }
        }
    }

    private static Player createPlayer(
            final Scanner scanner,
            final String prompt,
            final PlayerType type) {
        System.out.print(prompt);
        return new Player(scanner.nextLine(), type);
    }

    private static Board loadStartingBoard() {
        if (java.nio.file.Files.exists(BOARD_PATH)) {
            try {
                return new BoardFile().load(BOARD_PATH);
            } catch (IOException exception) {
                System.out.println("A board.txt hibás, beépített pálya indul: "
                        + exception.getMessage());
            }
        }
        return defaultBoard();
    }

    private static Board defaultBoard() {
        Board board = new Board(DEFAULT_ROWS, DEFAULT_COLUMNS);
        board.addVehicle(new Vehicle('A', DEFAULT_CAR_LENGTH, true,
                HUMAN_TARGET_ROW, HUMAN_TARGET_COLUMN));
        board.addVehicle(new Vehicle('B', DEFAULT_CAR_LENGTH, true,
                COMPUTER_TARGET_ROW, COMPUTER_TARGET_COLUMN));
        board.addVehicle(new Vehicle('C', DEFAULT_TRUCK_LENGTH,
                false, ZERO, FIRST_COLUMN));
        board.addVehicle(new Vehicle('D', DEFAULT_CAR_LENGTH,
                false, SECOND_ROW, THIRD_ROW));
        board.addVehicle(new Vehicle('E', DEFAULT_TRUCK_LENGTH,
                true, ZERO, FIFTH_COLUMN));
        board.addVehicle(new Vehicle('F', DEFAULT_CAR_LENGTH,
                false, THIRD_ROW, TENTH_COLUMN));
        board.setTargetVehicle(PlayerType.HUMAN, 'A');
        board.setTargetVehicle(PlayerType.COMPUTER, 'B');
        return board;
    }

    private static void loadGame(final Scanner scanner) {
        try {
            Game game = GameFile.load(SAVE_PATH);
            System.out.println("Játék sikeresen betöltve!");
            playGame(scanner, game);
        } catch (IOException exception) {
            System.out.println("Nem sikerült betölteni a játékot: "
                    + exception.getMessage());
        }
    }

    private static void playGame(
            final Scanner scanner, final Game game) {

        AIPlayer aiPlayer = new AIPlayer();

        while (!game.isFinished()) {
            if (game.getCurrentPlayer().getType()
                    == PlayerType.COMPUTER) {
                printBoard(game.getBoard());

                System.out.println("\nA számítógép gondolkodik...");

                Optional<AIPlayer.MoveResult> aiMove =
                        aiPlayer.makeMoveWithDetails(game);
                if (aiMove.isPresent()) {
                    AIPlayer.MoveResult move = aiMove.orElseThrow();
                    String direction = getDirection(move);
                    System.out.println("A számítógép a "
                            + move.vehicleId() + " járművet "
                            + Math.abs(move.distance())
                            + " mezővel " + direction + " mozgatta.");
                    continue;
                }

                System.out.println(
                        "A számítógép nem talált érvényes lépést.");
                return;
            }

            printBoard(game.getBoard());

            System.out.println("\nAktuális játékos: "
                    + game.getCurrentPlayer().getName());

            System.out.println("1. Jármű mozgatása");
            System.out.println("2. Játék mentése");
            System.out.println("3. Vissza a főmenübe");
            System.out.println("4. Pálya mentése szövegfájlba");
            System.out.print("Választás: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    moveVehicle(scanner, game);
                    break;

                case "2":
                    saveGame(game);
                    break;

                case "3":
                    return;

                case "4":
                    saveBoard(game.getBoard());
                    break;

                default:
                    System.out.println("Érvénytelen választás!");
                    break;
            }
        }

        printBoard(game.getBoard());
        System.out.println("\nA játék véget ért!");
        System.out.println("Győztes: "
                + game.getWinner().getName());
        System.out.println("Lépések száma: " + game.getMoveCount());

        saveWinner(game.getWinner(), DATABASE_PATH);
    }

    static void saveWinner(
            final Player winner, final Path databasePath) {
        try {
            DatabaseManager databaseManager =
                    new DatabaseManager(databasePath);

            databaseManager.recordWin(winner.getName());

            System.out.println(
                    "A győztes eredménye sikeresen elmentve az adatbázisba!");
        } catch (SQLException exception) {
            System.out.println(
                    "Nem sikerült elmenteni a győzelmet: "
                            + exception.getMessage());
        }
    }

    private static void printLeaderboard() {
        try {
            DatabaseManager databaseManager =
                    new DatabaseManager(DATABASE_PATH);

            Map<String, Integer> leaderboard =
                    databaseManager.getLeaderboard();

            System.out.println("\n=== TOPLISTA ===");

            if (leaderboard.isEmpty()) {
                System.out.println(
                        "Még nincs elmentett győzelem.");
                return;
            }

            int position = 1;

            for (Map.Entry<String, Integer> entry
                    : leaderboard.entrySet()) {
                System.out.println(position + ". "
                        + entry.getKey() + " - "
                        + entry.getValue() + " győzelem");
                position++;
            }
        } catch (SQLException exception) {
            System.out.println(
                    "Nem sikerült betölteni a toplistát: "
                            + exception.getMessage());
        }
    }

    private static void moveVehicle(
            final Scanner scanner, final Game game) {

        System.out.print("Mozgatandó jármű azonosítója: ");
        String vehicleInput = scanner.nextLine().trim();

        if (vehicleInput.length() != 1) {
            System.out.println("Érvénytelen járműazonosító!");
            return;
        }

        System.out.print("Elmozdulás (+ vagy - mező): ");
        String distanceInput = scanner.nextLine().trim();

        try {
            int distance = Integer.parseInt(distanceInput);

            boolean successful = game.makeMove(
                    vehicleInput.charAt(0), distance);

            if (successful) {
                System.out.println("Sikeres lépés!");
            } else {
                System.out.println("Érvénytelen lépés!");
            }
        } catch (NumberFormatException exception) {
            System.out.println("Adj meg egy egész számot!");
        }
    }

    private static void saveGame(final Game game) {
        try {
            GameFile.save(game, SAVE_PATH);
            System.out.println("Játék sikeresen elmentve!");
        } catch (IOException exception) {
            System.out.println("Mentési hiba: "
                    + exception.getMessage());
        }
    }

    private static void saveBoard(final Board board) {
        try {
            new BoardFile().save(board, BOARD_PATH);
            System.out.println("Pálya sikeresen elmentve: " + BOARD_PATH);
        } catch (IOException exception) {
            System.out.println("Pályamentési hiba: " + exception.getMessage());
        }
    }

    private static String getDirection(
            final AIPlayer.MoveResult move) {
        if (move.horizontal()) {
            return move.distance() > 0 ? "jobbra" : "balra";
        }
        return move.distance() > 0 ? "lefelé" : "felfelé";
    }

    /**
     * Megjeleníti a játéktáblát a terminálban.
     *
     * @param board a megjelenítendő tábla
     */
    private static void printBoard(final Board board) {
        int rows = board.getRows();
        int columns = board.getColumns();
        char[][] cells = new char[rows][columns];

        for (char[] row : cells) {
            Arrays.fill(row, '.');
        }

        for (Vehicle vehicle : board.getVehicles()) {
            for (int i = 0; i < vehicle.getLength(); i++) {
                int row = vehicle.getRow();
                int column = vehicle.getColumn();

                if (vehicle.isHorizontal()) {
                    column += i;
                } else {
                    row += i;
                }

                cells[row][column] = vehicle.getId();
            }
        }

        System.out.println("\n--- JÁTÉKTÁBLA ---");

        for (char[] row : cells) {
            for (char cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }

        System.out.println("Emberi játékos céljárműve: "
                + board.getTargetVehicleId(PlayerType.HUMAN)
                .orElse('-'));
        System.out.println("Számítógépes játékos céljárműve: "
                + board.getTargetVehicleId(PlayerType.COMPUTER)
                .orElse('-'));
    }
}
