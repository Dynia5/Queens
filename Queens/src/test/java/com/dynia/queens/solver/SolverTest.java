package com.dynia.queens.solver;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;
import org.junit.jupiter.api.Test;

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
}