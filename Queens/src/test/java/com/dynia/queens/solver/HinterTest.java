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
    // Solutions for this board: (0,0), (1,2), (2,4), (3,1), (4,3)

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
    }
}
