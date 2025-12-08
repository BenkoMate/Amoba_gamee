package org.example.db;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.example.model.Board;
import org.example.model.Symbol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class FileManager {
    private static final Logger logger = LoggerFactory.getLogger(FileManager.class);
    private static final String FILE_NAME = "gamestate.txt";

    public void saveGame(Board board) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_NAME))) {
            writer.write(board.getRows() + "," + board.getCols());
            writer.newLine();

            for (int r = 0; r < board.getRows(); r++) {
                for (int c = 0; c < board.getCols(); c++) {
                    writer.write(board.getCell(r, c).name());
                    if (c < board.getCols() - 1) writer.write(",");
                }
                writer.newLine();
            }
        } catch (IOException e) {
            logger.error("Hiba mentéskor", e);
        }
    }

    public Board loadGame() {
        Path path = Paths.get(FILE_NAME);
        if (!Files.exists(path)) return null;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String[] dims = reader.readLine().split(",");
            int r = Integer.parseInt(dims[0]);
            int c = Integer.parseInt(dims[1]);

            Board board = new Board(r, c);

            for (int i = 0; i < r; i++) {
                String lineContent = reader.readLine();
                if (lineContent == null) break;

                String[] cells = lineContent.split(",");
                for (int j = 0; j < c; j++) {
                    if (j < cells.length) {
                        board.setCell(i, j, Symbol.valueOf(cells[j]));
                    }
                }
            }
            return board;
        } catch (IOException | IllegalArgumentException | NullPointerException e) {
            logger.error("Hiba betöltéskor", e);
            return null;
        }
    }
}