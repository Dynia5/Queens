package com.dynia.queens.solver;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;

public class Hinter {
    private final Solver solver = new Solver();

    public HintResult applyHint(Board board) {
        Board copiedBoard = board.copyEmpty();
        solver.solve(copiedBoard);

        // Checks if there's a wrong queen, if there is then remove it
        for(int row = 0; row < copiedBoard.getSize(); row++) {
            for(int col = 0; col < copiedBoard.getSize(); col++) {
                if(board.getCell(row, col).hasQueen() && !copiedBoard.getCell(row, col).hasQueen()) {
                    board.getCell(row, col).setState(CellState.EMPTY);
                    return HintResult.REMOVED_WRONG_QUEEN;
                }
            }
        }

        // This check only happens if there's no wrong quee
        // Checks if there's a wrong X, if there is then remove it
        for(int row = 0; row < copiedBoard.getSize(); row++) {
            for(int col = 0; col < copiedBoard.getSize(); col++) {
                if(copiedBoard.getCell(row, col).hasQueen() && board.getCell(row, col).getState() == CellState.MARKED_X) {
                    board.getCell(row, col).setState(CellState.EMPTY);
                    return HintResult.REMOVED_WRONG_X;
                }
            }
        }

        // This check only happens if there's no wrong queen or no wrong X
        // Checks empty space if it should have a queen, if there's a missing queen then it gets added
        for(int row = 0; row < copiedBoard.getSize(); row++) {
            for(int col = 0; col < copiedBoard.getSize(); col++) {
                if(copiedBoard.getCell(row, col).hasQueen() && !board.getCell(row, col).hasQueen()) {
                    board.getCell(row, col).setState(CellState.QUEEN);
                    return HintResult.PLACED_QUEEN;
                }
            }
        }
        return HintResult.NOTHING_TO_DO; // Nothing left to do for the hint, board is already solved
    }
}
