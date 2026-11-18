package com.dynia.queens.solver;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HinterTest {
    private static final int[][] REGIONS = {
            {0, 0, 1, 1, 1},
            {0, 1, 1, 2, 2},
            {0, 3, 3, 2, 2},
            {3, 3, 4, 4, 2},
            {3, 4, 4, 4, 4}
    };
    // Example solutions: (0,0), (1,2), (2,4), (3,1), (4,3)

    @Test
    void wrongQueenIsRemovedCheck() {
        Board board = new Board(REGIONS);
        board.getCell(0, 1).setState(CellState.QUEEN);
        HintResult result = new Hinter().applyHint(board);

        // Wrong queen placement should be caught and removed by hinter
        assertEquals(HintResult.REMOVED_WRONG_QUEEN, result);
        assertFalse(board.getCell(0, 1).hasQueen());
    }

    @Test
    void wrongXIsRemovedCheck() {
        Board board = new Board(REGIONS);
        board.getCell(0, 0).setState(CellState.MARKED_X);
        HintResult result = new Hinter().applyHint(board);

        // Wrong X placement should be caught and removed by hinter, alongside with setting the field to empty
        assertEquals(HintResult.REMOVED_WRONG_X, result);
        assertEquals(CellState.EMPTY, board.getCell(0, 0).getState());
    }

    @Test
    void placedQueenCheck() {
        Board board = new Board(REGIONS);
        HintResult result = new Hinter().applyHint(board);

        // Hinter should check for queen placement, return proper result and place queen
        assertEquals(HintResult.PLACED_QUEEN, result);
        assertTrue(board.getCell(0, 0).hasQueen());

        boolean noOtherQueens = !board.getCell(1, 2).hasQueen() && !board.getCell(2, 4).hasQueen() && !board.getCell(3, 1).hasQueen() && !board.getCell(4, 3).hasQueen(); // Simplified by IntelliJ
        assertTrue(noOtherQueens); // No other queens should be placed, hinter places one at a time
    }

    @Test
    void correctQueensAreLeftAloneCheck() {
        Board board = new Board(REGIONS);
        board.getCell(0, 0).setState(CellState.QUEEN); // Place correct queen

        HintResult result = new Hinter().applyHint(board); // Should apply queen to next possible place
        assertEquals(HintResult.PLACED_QUEEN, result); // Result should place new queen
        assertTrue(board.getCell(0, 0).hasQueen()); // Original placed queen should remain untouched
        assertTrue(board.getCell(1, 2).hasQueen()); // Hint should place queen here
    }

    @Test
    void nothingToDoCheck() {
        Board board = new Board(REGIONS);
        Solver solver = new Solver();
        solver.solve(board); // First solve board to check hint
        HintResult result = new Hinter().applyHint(board); // Hint on already solved board

        assertEquals(HintResult.NOTHING_TO_DO, result); // Solved board should not have any hints to do
    }

    @Test
    void priorityHintCheck() {
        Board board = new Board(REGIONS);
        board.getCell(0, 1).setState(CellState.QUEEN); // Place wrong queen
        board.getCell(1, 2).setState(CellState.MARKED_X); // Place wrong X

        HintResult result = new Hinter().applyHint(board);

        assertEquals(HintResult.REMOVED_WRONG_QUEEN, result); // Priority should go to wrong queen
        assertEquals(CellState.MARKED_X, board.getCell(1, 2).getState()); // X should still be in place, hint only does one thing at a time
    }
}
