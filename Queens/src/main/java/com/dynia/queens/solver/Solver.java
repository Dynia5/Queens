package com.dynia.queens.solver;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;

import java.util.ArrayList;
import java.util.List;

public class Solver {

    // Solves the board and leaves the solution on it as queens.
    // Returns false if the board has no solution.
    public boolean solve(Board board) {
        List<int[]> solutions = findSolutions(board, 1);
        if (solutions.isEmpty()) return false;

        int[] solution = solutions.get(0);
        board.clear(); // Start from an empty board, then place the solution's queens
        for (int row = 0; row < board.getSize(); row++) {
            board.getCell(row, solution[row]).setState(CellState.QUEEN);
        }
        return true;
    }

    // Counts solutions, stopping once 'limit' have been found
    public int countSolutions(Board board, int limit) {
        return findSolutions(board, limit).size();
    }

    // Returns up to 'limit' solutions. Each solution is an array where
    // solution[row] is the column of the queen in that row.
    // The board itself is never changed.
    public List<int[]> findSolutions(Board board, int limit) {
        int size = board.getSize();

        // Read the region IDs once, so the search doesn't go through getCell() each time
        int[][] regionOf = new int[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                regionOf[row][col] = board.getCell(row, col).getRegionId();
            }
        }

        List<int[]> solutions = new ArrayList<>();
        int[] cols = new int[size];               // the notepad: cols[row] = column of that row's queen
        boolean[] usedCol = new boolean[size];    // usedCol[c] = column c already has a queen
        boolean[] usedRegion = new boolean[size]; // usedRegion[r] = region r already has a queen

        findRow(regionOf, 0, limit, cols, usedCol, usedRegion, solutions);
        return solutions;
    }

    private void findRow(int[][] regionOf, int row, int limit, int[] cols,
                         boolean[] usedCol, boolean[] usedRegion, List<int[]> solutions) {
        int size = regionOf.length;
        if (row == size) { // Every row has a queen: one complete solution
            solutions.add(cols.clone());
            return;
        }

        for (int col = 0; col < size; col++) {
            int region = regionOf[row][col];

            // The rules, as quick lookups instead of searching the board
            if (usedCol[col]) continue; // column taken
            if (usedRegion[region]) continue; // region taken
            if (row > 0 && Math.abs(col - cols[row - 1]) <= 1) continue; // touches the queen above

            // Place
            cols[row] = col;
            usedCol[col] = true;
            usedRegion[region] = true;

            findRow(regionOf, row + 1, limit, cols, usedCol, usedRegion, solutions);

            // Undo (cols[row] gets overwritten by the next try, so it needs no undo)
            usedCol[col] = false;
            usedRegion[region] = false;

            if (solutions.size() >= limit) return;
        }
    }
}
