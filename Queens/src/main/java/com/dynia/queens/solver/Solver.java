package com.dynia.queens.solver;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;

import java.util.ArrayList;
import java.util.List;

public class Solver {

    public boolean solve(Board board) {
        return solveRow(board, 0);
    }

    private boolean solveRow(Board board, int row) {
        if (row == board.getSize()) return true; // Every row has a queen, return true. Without this, this method runs forever

        for(int col = 0; col < board.getSize(); col++) {
            // System.out.println("row " + row + ", trying col " + col); // For debugging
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

    public int countSolutions(Board board, int limit) {
        return countRow(board, 0, limit);
    }
    private int countRow(Board board, int row, int limit) {
        if (row == board.getSize()) return 1;
        int count = 0;
        for(int col = 0; col < board.getSize(); col++) {
            if(board.canPlaceQueen(row, col)) {
                board.getCell(row, col).setState(CellState.QUEEN);
                count += countRow(board, row+1, limit);
                board.getCell(row, col).setState(CellState.EMPTY);
                if(count >= limit) {
                    return count;
                }
            }
        }
        return count;
    }

    private void findRow(Board board, int row, int limit, int[] cols, List<int[]> solutions) {
        if(row == board.getSize()) {
            solutions.add(cols.clone());
            return;
        }
        for(int col = 0; col < board.getSize(); col++) {
            if(board.canPlaceQueen(row, col)) {
                board.getCell(row, col).setState(CellState.QUEEN);
                cols[row] = col;
                findRow(board, row+1, limit, cols, solutions);
                board.getCell(row, col).setState(CellState.EMPTY);

                if(solutions.size() >= limit) {
                    return;
                }
            }
        }
    }

    public List<int[]> findSolutions(Board board, int limit) {
        List<int[]> solutions = new ArrayList<>();
        int[] cols = new int[board.getSize()];
        findRow(board, 0, limit, cols, solutions);
        return solutions;
    }
}
