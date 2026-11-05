package com.dynia.queens.solver;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;

public class Solver {

    public boolean solve(Board board) {
        for (int row = 0; row < board.getSize(); row++) {
            return solveRow(board, row);
        }
        return false;
    }

    private boolean solveRow(Board board, int row) {
        if (row == board.getSize()) return true; // Every row has a queen, return true. Without this, this method runs forever

        for(int col = 0; col < row; col++) {
            if (board.canPlaceQueen(row, col)) {
                board.getCell(row, col).setState(CellState.QUEEN);
                if(solveRow(board, row+1)) {
                    return true;
                }
                else {
                    board.getCell(row,col).setState(CellState.EMPTY);
                }
            }
        }
        return false;
    }
}
