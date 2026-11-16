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
    void cycleStateCyclesProperly() { // Checks cycleState function if it properly cycles
        // Proper order:
        /*
            EMPTY
            MARKED_X
            QUEEN
         */
        Cell cell = new Cell(0, 0, 0);
        cell.cycleState();
        assertSame(CellState.MARKED_X, cell.getState());
        cell.cycleState();
        assertSame(CellState.QUEEN, cell.getState());
        cell.cycleState();
        assertSame(CellState.EMPTY, cell.getState());
    }

    @Test
    void hasQueenCheck() {
        // Checks hasQueen() alongside with checking if CellState is proper
        Cell cell = new Cell(0, 0, 0);
        cell.setState(CellState.QUEEN);
        assertTrue(cell.hasQueen());
        assertNotSame(CellState.EMPTY, cell.getState());
        assertNotSame(CellState.MARKED_X, cell.getState());
    }

    @Test
    void getRegionIdCheck() { // Checks getRegionId()
        int randomRegionId = ThreadLocalRandom.current().nextInt(0, 10);
        Cell cell = new Cell(0, 0, randomRegionId);
        assertEquals(cell.getRegionId(), randomRegionId);
    }
    @Test
    void getRowAndColCheck() { // Checks both getRow() and getCell()
        int randomRow = ThreadLocalRandom.current().nextInt(0, 5);
        int randomCol = ThreadLocalRandom.current().nextInt(0, 5);
        Cell cell = new Cell(randomRow, randomCol, 0);
        assertEquals(cell.getRow(), randomRow);
        assertEquals(cell.getCol(), randomCol);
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
}
