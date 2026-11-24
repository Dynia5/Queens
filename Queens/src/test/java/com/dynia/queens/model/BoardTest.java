package com.dynia.queens.model;

import com.dynia.queens.solver.Solver;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {
    private static final int[][] REGIONS = {
            {0, 0, 1, 1, 1},
            {0, 1, 1, 2, 2},
            {0, 3, 3, 2, 2},
            {3, 3, 4, 4, 2},
            {3, 4, 4, 4, 4}
    };

    @Test
    void emptyBoardIsNotSolved() {
        Board board = new Board(REGIONS);
        boolean solved = board.isSolved();
        assertFalse(solved); // Empty board should return false because it isn't solved
    }

    @Test
    void canPlaceQueen() {
        Board board = new Board(REGIONS);
        boolean canPlace = board.canPlaceQueen(0, 2);
        assertTrue(canPlace); // For test regions, cell(0,2) should be a placeable queen place
    }

    @Test
    void cantPlaceQueen() {
        Board board = new Board(REGIONS);
        board.getCell(0, 2).setState(CellState.QUEEN);
        boolean cantPlace = board.canPlaceQueen(0, 3);
        assertFalse(cantPlace); // Queen shouldn't be placeable, already exists a queen next to it
    }

    @Test
    void copiedBoardsMatch() {
        Board board = new Board(REGIONS);
        Board boardCopy = board.copyEmpty();
        for(int row = 0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                assertEquals(board.getCell(row, col).getRegionId(), boardCopy.getCell(row, col).getRegionId()); // Each region ID should be the same if the copied board is the same
            }
        }
    }

    @Test
    void newBoardHasEmptyCells() {
        Board board = new Board(REGIONS);
        for(int row = 0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                assertSame(CellState.EMPTY, board.getCell(row, col).getState());
            }
        }
    }

    @Test
    void isInsideCheck() {
        Board board = new Board(REGIONS); // Regions is a 5x5 board
        // Each field should be inside board, values are from 0 to 4
        assertTrue(board.isInside(4, 4));
        assertTrue(board.isInside(2, 4));
        assertTrue(board.isInside(0, 4));
        assertTrue(board.isInside(3, 0));

        // Each field should be outside board
        assertFalse(board.isInside(-1, 0)); // Row is wrong, value is below
        assertFalse(board.isInside(2, -1)); // Col is wrong, value is below
        assertFalse(board.isInside(-1, -1)); // Both are wrong, values are below
        assertFalse(board.isInside(3, 5)); // Col is wrong, value is above
        assertFalse(board.isInside(5, 3)); // Row is wrong, value is above
        assertFalse(board.isInside(5, 5)); // Both are wrong, values are above
    }

    @Test
    void canPlaceQueenByRow() {
        Board board = new Board(REGIONS);
        int randomRow = ThreadLocalRandom.current().nextInt(0, 5);
        board.getCell(randomRow, 0).setState(CellState.QUEEN); // Test Queen

        assertTrue(board.hasQueenInRow(randomRow)); // Should return true

        // Checks different rows if there's a queen
        for(int row = 0; row < board.getSize(); row++) {
            if(row == randomRow) continue; // Don't check for the same row
            assertFalse(board.hasQueenInRow(row));
        }
    }

    @Test
    void canPlaceQueenByCol() {
        Board board = new Board(REGIONS);
        int randomCol = ThreadLocalRandom.current().nextInt(0, 5);
        board.getCell(0, randomCol).setState(CellState.QUEEN); // Test Queen

        assertTrue(board.hasQueenInColumn(randomCol)); // Should return true

        // Checks different rows if there's a queen
        for(int col = 0; col < board.getSize(); col++) {
            if(col == randomCol) continue; // Don't check for the same row
            assertFalse(board.hasQueenInColumn(col));
        }
    }

    @Test
    void canPlaceQueenByRegion() {
        Board board = new Board(REGIONS);
        int randomRow = ThreadLocalRandom.current().nextInt(0, 5);
        int randomCol = ThreadLocalRandom.current().nextInt(0, 5);
        int randomRegionId = board.getCell(randomRow, randomCol).getRegionId();
        board.getCell(randomRow, randomCol).setState(CellState.QUEEN);

        assertTrue(board.hasQueenInRegion(randomRegionId));

        for(int row = 0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                int regId = board.getCell(row, col).getRegionId();
                if(regId == randomRegionId) {
                    assertTrue(board.hasQueenInRegion(regId)); // Returns true for each region
                }
                else {
                    assertFalse(board.hasQueenInRegion(regId)); // Should return false, other regions don't have currently queen
                }
            }
        }
    }

    @Test
    void adjacentQueenCheck() {
        Board board = new Board(REGIONS);
        board.getCell(2, 2).setState(CellState.QUEEN);
        // Checks all possible places for queen
        assertTrue(board.hasAdjacentQueen(3, 2));
        assertTrue(board.hasAdjacentQueen(2, 3));
        assertTrue(board.hasAdjacentQueen(1, 2));
        assertTrue(board.hasAdjacentQueen(2, 1));
        assertTrue(board.hasAdjacentQueen(3, 3));
        assertTrue(board.hasAdjacentQueen(1, 1));
        assertTrue(board.hasAdjacentQueen(1, 3));
        assertTrue(board.hasAdjacentQueen(3, 1));

        // Should assert false for non-adjacent queens
        assertFalse(board.hasAdjacentQueen(2, 2));
        assertFalse(board.hasAdjacentQueen(2, 4));
        assertFalse(board.hasAdjacentQueen(1, 4));
        assertFalse(board.hasAdjacentQueen(4, 2));
    }

    @Test
    void isSolvedCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        solver.solve(board);
        assertTrue(board.isSolved()); // Solver should properly solve board

        for(int row = 0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                if(board.getCell(row, col).hasQueen()) {
                    board.getCell(row, col).setState(CellState.EMPTY);
                    break;
                }
            }
        }
        assertFalse(board.isSolved()); // Board with one removed queen shouldn't be solved
        board.clear();
        // Board has queens in each row, column and region
        board.getCell(0, 0).setState(CellState.QUEEN);
        board.getCell(1, 2).setState(CellState.QUEEN);
        board.getCell(2, 3).setState(CellState.QUEEN);
        board.getCell(3, 1).setState(CellState.QUEEN);
        board.getCell(4, 4).setState(CellState.QUEEN);
        assertFalse(board.isSolved()); // Returns false, because even though each queen is placed, two queens are adjacent
    }

    @Test
    void clearCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        solver.solve(board);
        for(int row = 0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                if(!board.getCell(row, col).hasQueen()) {
                    board.getCell(row, col).setState(CellState.MARKED_X);
                }
            }
        }
        board.clear();
        assertTrue(board.isEmpty()); // Returns true if clear() clears everything alongside Xs
    }

    @Test
    void copyEmptyCheck() {
        Board board = new Board(REGIONS);
        int randomRow = ThreadLocalRandom.current().nextInt(0, 5);
        int randomCol = ThreadLocalRandom.current().nextInt(0, 5);
        board.getCell(randomRow, randomCol).setState(CellState.QUEEN);
        Board boardCopy = board.copyEmpty(); // Should copy board without queen

        for(int row = 0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                boolean regionsEqual = board.getCell(row, col).getRegionId() == boardCopy.getCell(row, col).getRegionId();
                if(board.getCell(row, col).hasQueen()) {
                    boolean queenNoQueen = board.getCell(row, col).hasQueen() && !boardCopy.getCell(row, col).hasQueen();
                    assertTrue(queenNoQueen); // Board has queen, copied board doesn't have queen
                }
                assertTrue(regionsEqual); // Asserts true for each region in original board and copied board being the same

            }
        }
    }

    @Test
    void getSizeCheck() {
        Board board = new Board(REGIONS);
        final int size = board.getSize();
        assertEquals(5, size); // Original board should have 5x5 regions
        final int[][] boardSevenSize = { // should have getSize = 7
                {0, 0, 0, 1, 1, 1, 1},
                {0, 0, 1, 1, 2, 2, 3},
                {4, 0, 1, 2, 2, 3, 3},
                {4, 4, 4, 2, 3, 3, 5},
                {4, 5, 5, 5, 5, 5, 5},
                {4, 5, 5, 5, 6, 6, 6},
                {5, 5, 6, 6, 6, 6, 6}
        };
        Board sevenBoard = new Board(boardSevenSize);
        final int sevenBoardSize = sevenBoard.getSize();
        assertEquals(7, sevenBoardSize);
    }

    @Test
    void checkAutoXForOneQueenCheck() {
        for(int queenRow = 0; queenRow < REGIONS.length; queenRow++) {
            for(int queenCol = 0; queenCol < REGIONS.length; queenCol++) {
                Board board = new Board(REGIONS);
                board.getCell(queenRow, queenCol).setState(CellState.QUEEN);
                board.applyAutoX();
                for(int row = 0; row < board.getSize(); row++) { // Checks each row if Xs are correctly placed
                    if (row == queenRow) continue;
                    assertEquals(CellState.AUTO_X, board.getCell(row, queenCol).getState());
                }
                for(int col = 0; col < board.getSize(); col++) {
                    if(col == queenCol) continue;
                    assertEquals(CellState.AUTO_X, board.getCell(queenRow, col).getState());
                }
                for(int row = 0; row < board.getSize(); row++) { // Checks entire region of queen,
                    for(int col = 0; col < board.getSize(); col++) {
                        if(row == queenRow && col == queenCol) continue;
                        if(board.getCell(row, col).getRegionId() == board.getCell(queenRow, queenCol).getRegionId()) {
                            assertSame(CellState.AUTO_X, board.getCell(row, col).getState());
                        }
                    }
                }
                for(int dr = -1; dr <= 1; dr++) {
                    for(int dc = -1; dc <= 1; dc++) {
                        if(dr == 0 && dc == 0) continue; // If checked cell is square itself

                        if(board.isInside(queenRow + dr, queenCol + dc)) { // Doesn't check outside of bounds
                            assertSame(CellState.AUTO_X, board.getCell(queenRow + dr, queenCol + dc).getState());
                        }
                    }
                }
            }
        }
    }

    @Test
    void nonBlockedSquareIsEmptyCheck() {
        Board board = new Board(REGIONS);
        board.getCell(2, 2).setState(CellState.QUEEN);
        board.applyAutoX();
        assertSame(CellState.EMPTY, board.getCell(0, 0).getState()); // For queen at (2, 2), cell (0, 0) should be empty
    }

    @Test
    void markedXStaysMarkedCheck() {
        Board board = new Board(REGIONS);
        board.getCell(1, 2).setState(CellState.MARKED_X); // Placed marked X at future AUTO_X space
        board.getCell(2, 2).setState(CellState.QUEEN); // Placed queen at place, places AUTO_Xs everywhere
        board.applyAutoX();
        assertSame(CellState.MARKED_X, board.getCell(1, 2).getState());
    }

    @Test
    void markedXNotRemovedFromQueenRemovalCheck() {
        // When human placed X (MARKED_X) gets placed, and queen is placed
        // where the queen would place an AUTO_X at the MARKED_X place
        // and then the queen is removed, the MARKED_X which was placed
        // before should NOT get removed
        Board board = new Board(REGIONS);
        board.getCell(1, 2).setState(CellState.MARKED_X); // Placed marked X at future AUTO_X space
        board.getCell(2, 2).setState(CellState.QUEEN); // Placed queen at place, places AUTO_Xs everywhere
        board.applyAutoX();
        assertSame(CellState.MARKED_X, board.getCell(1, 2).getState()); // Same test as before
        board.getCell(2, 2).setState(CellState.EMPTY); // Changes queen to EMPTY, like a human removed the queen
        board.applyAutoX();
        assertSame(CellState.MARKED_X, board.getCell(1, 2).getState());

        for (int row = 0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                assertNotSame(CellState.AUTO_X, board.getCell(row, col).getState());
            }
        }
    }
}