package com.dynia.queens.solver;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;
import org.junit.jupiter.api.Test;


import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SolverTest {
        private static final int[][] REGIONS = {
                {0, 0, 1, 1, 1},
                {0, 1, 1, 2, 2},
                {0, 3, 3, 2, 2},
                {3, 3, 4, 4, 2},
                {3, 4, 4, 4, 4}
        };

    @Test
    void solveCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        assertTrue(solver.solve(board)); // Solved board returns true
    }

    @Test
    void countSolutionsCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        final int solutions = 4; // Amount of solutions for this specific board
        assertEquals(solutions, solver.countSolutions(board, 10)); // countSolutions() returns solutions amount, equal should be true
        // countSolutions() should leave empty board
        for(int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                assertEquals(CellState.EMPTY, board.getCell(row, col).getState());
            }
        }
    }

    @Test
    void unsolvableBoardCheck() {
        final int[][] UNSOLVABLEBOARD = { // Unsolvable because double single fields next to each other
                {0, 0, 1, 1, 1},
                {0, 1, 1, 1, 2},
                {0, 3, 2, 2, 2},
                {0, 4, 2, 2, 2},
                {0, 2, 2, 2, 2}
        };
        Board board = new Board(UNSOLVABLEBOARD);
        Solver solver = new Solver();
        assertFalse(solver.solve(board)); // Unsolvable board can't be solved so returns false
    }

    @Test
    void countEntriesCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        int limit = 2; // For limit 2, board should have only 2 entries
        assertEquals(2, solver.findSolutions(board, limit).size());
        limit = 10; // For limit 4, board should have 10 entries
        assertEquals(4, solver.findSolutions(board, limit).size());
    }

    @Test
    void firstEntryCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        int[] entry = {0, 2, 4, 1, 3}; // First entry for REGIONS board
        assertArrayEquals(entry, solver.findSolutions(board, 1).get(0));
    }
    @Test
    void emptyBoardAfterFindingSolutionsCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        solver.findSolutions(board, 10); // No matter what it does, this method should still leave the board empty
        for(int row = 0; row < board.getSize(); row++) {
            for(int col= 0; col < board.getSize(); col++) {
                assertSame(CellState.EMPTY, board.getCell(row, col).getState());
            }
        }
    }

    @Test
    void allClonesAreDifferent() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        List<int[]> solutions = solver.findSolutions(board, 10);
        for(int i = 0; i < solutions.size(); i++) {
            for(int j = i+1; j < solutions.size(); j++) {
                assertFalse(Arrays.equals(solutions.get(i), solutions.get(j)));
            }
        }
    }
}