package org.example.model;

import java.util.ArrayList;
import java.util.List;


public class Board {
    private final int rows;
    private final int cols;
    private final Symbol[][] grid;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new Symbol[rows][cols];
        clear();
    }

    public void clear() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = Symbol.EMPTY;
            }
        }
        grid[rows / 2][cols / 2] = Symbol.X;
    }

    public void setCell(int r, int c, Symbol symbol) {
        if (isValidCoordinate(r, c)) {
            grid[r][c] = symbol;
        }
    }

    public void place(Position pos, Symbol symbol) {
        int r = pos.getRow();
        int c = pos.getCol();

        if (!isValidCoordinate(r, c)) {
            throw new IllegalArgumentException("A koordináta a pályán kívül esik: " + pos);
        }
        if (grid[r][c] != Symbol.EMPTY) {
            throw new IllegalArgumentException("A mező már foglalt: " + pos);
        }
        if (!hasNeighbor(r, c)) {
            throw new IllegalArgumentException("A csak meglévő jel mellé  léphetsz!");
        }

        grid[r][c] = symbol;
    }

    public boolean isValidMove(Position pos) {
        int r = pos.getRow();
        int c = pos.getCol();

        if (!isValidCoordinate(r, c)) return false;
        if (grid[r][c] != Symbol.EMPTY) return false;

        return hasNeighbor(r, c);
    }

    private boolean isValidCoordinate(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    private boolean hasNeighbor(int r, int c) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr;
                int nc = c + dc;
                if (isValidCoordinate(nr, nc) && grid[nr][nc] != Symbol.EMPTY) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean checkWin(Symbol symbol) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == symbol) {
                    if (checkDirection(r, c, 0, 1, symbol) ||
                            checkDirection(r, c, 1, 0, symbol) ||
                            checkDirection(r, c, 1, 1, symbol) ||
                            checkDirection(r, c, 1, -1, symbol)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean checkDirection(int r, int c, int dr, int dc, Symbol symbol) {
        for (int i = 1; i < 5; i++) {
            int nr = r + i * dr;
            int nc = c + i * dc;
            if (!isValidCoordinate(nr, nc) || grid[nr][nc] != symbol) {
                return false;
            }
        }
        return true;
    }

    public List<Position> getValidMoves() {
        List<Position> moves = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position p = new Position(r, c);
                if (isValidMove(p)) {
                    moves.add(p);
                }
            }
        }
        return moves;
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public Symbol getCell(int r, int c) { return grid[r][c]; }
}