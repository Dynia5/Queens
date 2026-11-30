package com.dynia.queens.generator;


import com.dynia.queens.model.Board;
import com.dynia.queens.solver.Solver;

import java.util.*;

public class Generator {
    private final Random random = new Random();
    private final Solver solver = new Solver();

    private static final int MAX_REPAIRS = 200; // Maximum amount of retries for the smart generator

    // Directions
    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};
    public int attempts = 0;

    // Counters for generateByRepair, reset at the start of every call
    private int freshBoards = 0;      // how many boards were grown from scratch
    private int repairs = 0;          // how many successful repairOnce calls
    private long solverTimeNanos = 0; // total time spent inside findSolutions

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

    private int fill(int[][] regions, boolean[][] visited, int row, int col, int regionId) {
        int size = regions.length;

        if(row < 0 || row >= size || col < 0 || col >= size) return 0; // Checks if not outside the board

        if(visited[row][col]) return 0; // If already painted, return 0
        if(regions[row][col] != regionId) return 0; // If a different region, also return 0

        visited[row][col] = true; // "Paints" square

        int painted = 1;
        for(int d = 0; d < 4; d++) {
            painted += fill(regions, visited, row+DR[d], col+DC[d], regionId);
        }
        return painted;
    }

    boolean isRegionConnected(int[][] regions, int regionId) {
        int size = regions.length;
        int total = 0;
        int startRow = -1, startCol = -1;

        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                if(regions[row][col] == regionId) {
                    total++;
                    if(startRow == -1) {
                        startRow = row;
                        startCol = col;
                    }
                }
            }
        }
        if(total == 0) return false;

        boolean[][] visited = new boolean[size][size];
        int painted = fill(regions, visited, startRow, startCol, regionId);
        return painted == total;
    }

    private int[] findOtherSolution(List<int[]> solutions, int[] queenCols) {
        for(int i=0; i < solutions.size(); i++) {
            if(!Arrays.equals(solutions.get(i), queenCols)) {
                return solutions.get(i); // Return new solution
            }
        }
        return null; // No other solution
    }

    private boolean repairOnce(int[][] regions, int[] queenCols, int[] other) {
        int size = regions.length;

        // Random order of rows and directions, so the repair doesn't repeat the same
        // choice every time and get stuck moving squares back and forth
        List<Integer> rows = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            rows.add(i);
        }
        Collections.shuffle(rows, random);

        List<Integer> directions = new ArrayList<>(List.of(0, 1, 2, 3));

        for (int row : rows) {
            if (other[row] == queenCols[row]) continue;

            int col = other[row];
            int oldRegion = regions[row][col];

            Collections.shuffle(directions, random);
            for (int d : directions) {
                int nRow = row + DR[d];
                int nCol = col + DC[d];
                if (nRow < 0 || nRow >= size || nCol < 0 || nCol >= size) continue;

                int newRegion = regions[nRow][nCol];
                if (newRegion == oldRegion) continue;

                regions[row][col] = newRegion;
                if (isRegionConnected(regions, oldRegion)) {
                    return true;
                }
                regions[row][col] = oldRegion;
            }
        }
        return false;
    }

    public int[][] generateByRepair(int size) {
        freshBoards = 0;
        repairs = 0;
        solverTimeNanos = 0;

        while (true) {
            freshBoards++;
            int[] queenCols = placeQueens(size);
            int[][] regions = growRegions(queenCols, size);

            for (int repair = 0; repair < MAX_REPAIRS; repair++) {
                long start = System.nanoTime();
                List<int[]> solutions = solver.findSolutions(new Board(regions), 2);
                solverTimeNanos += System.nanoTime() - start;

                int[] other = findOtherSolution(solutions, queenCols);

                if (other == null) {
                    return regions;
                }
                if (!repairOnce(regions, queenCols, other)) {
                    break;
                }
                repairs++;
            }
        }
    }

    public int getFreshBoards() {
        return freshBoards;
    }
    public int getRepairs() {
        return repairs;
    }
    public long getSolverTimeMillis() {
        return solverTimeNanos / 1_000_000; // nanoseconds -> milliseconds
    }
}
