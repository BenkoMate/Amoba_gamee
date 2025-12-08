package org.example.game;

import java.util.List;
import java.util.Random;
import java.util.Scanner;
import org.example.model.Board;
import org.example.model.Position;
import org.example.model.Symbol;
import org.example.db.DatabaseManager;
import org.example.db.FileManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameController {

    private static final Logger logger = LoggerFactory.getLogger(GameController.class);

    private final DatabaseManager dbManager;
    private final FileManager fileManager;

    private Board board;
    private String playerName;

    private static final int N_ROWS = 10;
    private static final int M_COLS = 10;
    private final Random random = new Random();
    private final Scanner scanner = new Scanner(System.in);

    public GameController(DatabaseManager dbManager, FileManager fileManager) {
        this.dbManager = dbManager;
        this.fileManager = fileManager;
    }

    public void start() {
        this.board = new Board(N_ROWS, M_COLS);

        System.out.println("Üdvözöllek a játékban!");
        System.out.print("Kérlek add meg a neved: ");
        playerName = scanner.nextLine();

        System.out.println("Szeretnél mentett játékot betölteni? (i/n)");
        String choice = scanner.nextLine();
        if (choice.equalsIgnoreCase("i")) {
            Board loadedBoard = fileManager.loadGame();
            if (loadedBoard != null) {
                this.board = loadedBoard;
                System.out.println("Játék sikeresen betöltve!");
            } else {
                System.out.println("Nem sikerült betölteni, ezért új játék indul.");
            }
        }
        gameLoop();
    }

    private void gameLoop() {
        boolean gameRunning = true;

        while (gameRunning) {
            printBoard();
            System.out.println(playerName + " (X) következik.");
            System.out.println("Formátum: 'a1' vagy save/exit ");

            boolean validMoveMade = false;
            while (!validMoveMade) {
                String input = scanner.nextLine().trim().toLowerCase();

                if (input.equals("save")) {
                    fileManager.saveGame(board);
                    System.out.println(" Játék mentve!");
                    continue;
                }
                if (input.equals("exit")) {
                    System.out.println("Kilépés!");
                    System.exit(0);
                }

                try {
                    Position pos = parseInput(input);
                    board.place(pos, Symbol.X);
                    validMoveMade = true;

                    logger.info("Játékos lépett: {}", input);

                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    System.out.println("Hibás lépés! " + e.getMessage());
                    // 3. Hiba naplózása is hasznos (WARN szinten)
                    logger.warn("Érvénytelen lépési kísérlet: {}", e.getMessage());
                }
            }

            if (board.checkWin(Symbol.X)) {
                printBoard();
                System.out.println("GRATULÁLOK! Nyertél!");
                dbManager.saveWin(playerName);
                dbManager.displayHighScores();
                waitForExit();
                return;
            }

            System.out.println("A gép gondolkodik...");
            makeComputerMove();

            if (board.checkWin(Symbol.O)) {
                printBoard();
                System.out.println("A Gép nyert! Próbáld újra.");
                waitForExit();
                return;
            }

            if (board.getValidMoves().isEmpty()) {
                printBoard();
                System.out.println("Döntetlen!");
                waitForExit();
                return;
            }
        }
    }

    private void waitForExit() {
        System.out.println("\n------------------------------------------------");
        System.out.println("A játék véget ért.");
        System.out.println("Adatbázis: http://localhost:8081");
        System.out.println("Felhasználónév: Mate");
        System.out.println("Jelszó: (Nem kell jelszót használnod!)");
        System.out.println("------------------------------------------------");
        System.out.println("Ha végeztél, nyomj ENTER-t a kilépéshez!");
        scanner.nextLine();
        System.out.println("Köszönöm a játékot!");
        System.exit(0);
    }

    private void makeComputerMove() {
        List<Position> validMoves = board.getValidMoves();
        if (!validMoves.isEmpty()) {
            Position move = validMoves.get(random.nextInt(validMoves.size()));
            board.place(move, Symbol.O);

            logger.info("Gép lépett: {}", move);
            System.out.println("Gép lépett: " + move);
        }
    }

    private Position parseInput(String input) {
        if (input.length() < 2) throw new IllegalArgumentException("Túl rövid bemenet.");
        char colChar = input.charAt(0);
        String rowStr = input.substring(1);
        int col = colChar - 'a';
        int row = Integer.parseInt(rowStr) - 1;
        return new Position(row, col);
    }

    private void printBoard() {
        System.out.print("   ");
        for (int c = 0; c < board.getCols(); c++) {
            System.out.print((char)('a' + c) + " ");
        }
        System.out.println();
        for (int r = 0; r < board.getRows(); r++) {
            System.out.printf("%2d ", (r + 1));
            for (int c = 0; c < board.getCols(); c++) {
                System.out.print(board.getCell(r, c) + " ");
            }
            System.out.println();
        }
    }
}