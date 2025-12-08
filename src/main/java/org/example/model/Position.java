package org.example.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;


@Getter
@EqualsAndHashCode
public class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("A koordináta nem lehet negatív.");
        }
        this.row = row;
        this.col = col;
    }

    @Override
    public String toString() {
        char colChar = (char) ('a' + col);
        return String.format("%c%d", colChar, row + 1);
    }
}