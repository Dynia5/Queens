package com.dynia.queens.generator;


import com.dynia.queens.model.Board;
import com.dynia.queens.solver.Solver;

import java.util.*;

public class Generator {
    private final Random random = new Random();
    private final Solver solver = new Solver();

    // Directions
    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};
    public int attempts = 0;

    private int[] placeQueens(int size) {
        int[] queenCols = new int[size];
        Arrays.fill(queenCols, -1);
        placeRow(queenCols, 0, size);
        return queenCols;
    }
    private boolean placeRow(int[] queenCols, int row, int size) {
        if (row == size) return true;
        List<Integer> columns = new ArrayList<>();
        for(int i = 0; i < size; i++) {
            columns.add(i);
        }
        Collections.shuffle(columns, random);
        for(int col : columns) {

            // Checking if this column is already used by a row above
            boolean used = false;
            for(int r = 0; r < row; r++) {
                if(queenCols[r] == col) {
                    used = true;
                }
            }
            if (used) {
                continue;
            }

            // If row > 0, checking whenever it touches queen in the row directly above
            if (row > 0) {
                if (Math.abs(col - queenCols[row - 1]) <= 1) {
                    continue;
                }
            }

            queenCols[row] = col;
            if(placeRow(queenCols, row+1, size)) {
                return true;
            }
            else {
                queenCols[row] = -1;
            }
        }
        return false;
    }

    private int[][] growRegions(int[] queenCols, int size) {
        int[][] regions = new int[size][size];
        for(int i=0; i<size; i++) {
            Arrays.fill(regions[i], -1);
        }

        for (int r = 0; r < size; r++) {
            regions[r][queenCols[r]] = r;
        }

        int unclaimed = size * size - size;


        while(unclaimed > 0){
            int r = random.nextInt(size);
            int c = random.nextInt(size);

            if (regions[r][c] == -1) continue;
            int d = random.nextInt(4);
            int neighbourRow = r + DR[d];
            int neighbourCol = c + DC[d];

            if((neighbourRow >= 0 && neighbourRow < size) && (neighbourCol >= 0 && neighbourCol < size) && regions[neighbourRow][neighbourCol] == -1) {
                regions[neighbourRow][neighbourCol] = regions[r][c];
                unclaimed--;
            }
        }
        return regions;
    }
    public int[][] generateByRetry(int size) {
        int counter = 0;
        while (true) {
            counter++;
            int[] queenCols = placeQueens(size);
            int[][] regions = growRegions(queenCols, size);
            Board board = new Board(regions);
            if (solver.countSolutions(board, 2) == 1) {
                attempts = counter;
                return regions;
            }
        }
    }
    public int getAttempts() {
        return attempts;
    }
}
