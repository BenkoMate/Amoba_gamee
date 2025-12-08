package org.example.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(10, 10);
    }

    @Test
    void testInitialization() {
        assertEquals(Symbol.X, board.getCell(5, 5));
        assertEquals(Symbol.EMPTY, board.getCell(0, 0));
    }

    @Test
    void testValidMove() {
        Position validPos = new Position(5, 6);

        assertTrue(board.isValidMove(validPos), "A lépésnek érvényesnek kell lennie a kezdő X mellett");
        assertDoesNotThrow(() -> board.place(validPos, Symbol.O));
        assertEquals(Symbol.O, board.getCell(5, 6));
    }

    @Test
    void testInvalidMoveNotNeighbor() {
        Position invalidPos = new Position(0, 0);

        assertFalse(board.isValidMove(invalidPos), "Nem szabadna érvényesnek lennie, ha nincs szomszédja");
        assertThrows(IllegalArgumentException.class, () -> board.place(invalidPos, Symbol.O));
    }

    @Test
    void testInvalidMoveOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> board.place(new Position(99, 99), Symbol.X));
    }

    @Test
    void testInvalidMoveOccupied() {
        Position center = new Position(5, 5);
        assertFalse(board.isValidMove(center));
        assertThrows(IllegalArgumentException.class, () -> board.place(center, Symbol.O));
    }

    @Test
    void testHorizontalWin() {
        board.place(new Position(5, 6), Symbol.X);
        board.place(new Position(5, 7), Symbol.X);
        board.place(new Position(5, 8), Symbol.X);
        board.place(new Position(5, 4), Symbol.X); // Most már 5 db van

        assertTrue(board.checkWin(Symbol.X), "Vízszintes 5-ösnek nyernie kell");
    }

    @Test
    void testVerticalWin() {
        board.place(new Position(4, 5), Symbol.X);
        board.place(new Position(6, 5), Symbol.X);
        board.place(new Position(7, 5), Symbol.X);
        board.place(new Position(8, 5), Symbol.X);

        assertTrue(board.checkWin(Symbol.X), "Függőleges 5-ösnek nyernie kell");
    }

    @Test
    void testDiagonalWin() {
        board.place(new Position(4, 4), Symbol.X);
        board.place(new Position(3, 3), Symbol.X);
        board.place(new Position(6, 6), Symbol.X);
        board.place(new Position(7, 7), Symbol.X);

        assertTrue(board.checkWin(Symbol.X), "Átlós 5-ösnek nyernie kell");
    }

    @Test
    void testGetValidMoves() {
        assertEquals(8, board.getValidMoves().size());
    }
}