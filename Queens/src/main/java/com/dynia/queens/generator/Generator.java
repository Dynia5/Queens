package com.dynia.queens.generator;


import java.util.*;

public class Generator {
    private final Random random = new Random();

    public int[] placeQueens(int size) {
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
}
