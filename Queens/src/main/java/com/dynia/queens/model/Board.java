package com.dynia.queens.model;

public class Board {
    private final int size;
    private final Cell[][] grid;

    public Board(int[][] regions) {
        this.size = regions.length;
        this.grid = new Cell[size][size];
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                grid[row][col] = new Cell(row, col, regions[row][col]);
            }
        }
    }

    public int getSize() {
        return size;
    }
    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    public boolean isInside(int row, int col) {
        return ((row >= 0 && row < size) && (col >= 0 && col < size));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                sb.append(grid[row][col].toString());
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    // Checkers
    public boolean hasQueenInRow(int row) {
        for(int col=0; col<size; col++) {
            if(grid[row][col].hasQueen()) { // Checks entire row for queen
                return true;
            }
        }
        return false;
    }
    public boolean hasQueenInColumn(int col) {
        for (int row = 0; row < size; row++) {
            if(grid[row][col].hasQueen()) { // Checks entire column for queen
                return true;
            }
        }
        return false;
    }
    public boolean hasQueenInRegion(int regionId) {
        for(int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (grid[row][col].getRegionId() == regionId && grid[row][col].hasQueen()) { // Checks entire region from entire board if it has a queen
                    return true;
                }
            }
        }
        return false;
    }
    public boolean hasAdjacentQueen(int row, int col) {
        for(int dr = -1; dr <= 1; dr++) {
            for(int dc = -1; dc <= 1; dc++) {
                if(dr == 0 && dc == 0) continue; // If checked cell is square itself

                if(isInside(row + dr, col + dc)) { // Doesn't check outside of bounds
                    if(grid[row + dr][col+dc].hasQueen()) { // Returns true if there's a queen around the checked cell
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean canPlaceQueen(int row, int col) {
        int regionId = grid[row][col].getRegionId();
        return !(hasQueenInRow(row) || hasQueenInColumn(col) || hasQueenInRegion(regionId) || hasAdjacentQueen(row, col));
    }

    public boolean isSolved() {
        int[] rowCount = new int[size];
        int[] colCount = new int[size];
        int[] regionCount = new int[size];

        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                if(grid[row][col].hasQueen()) {
                    rowCount[row] += 1;
                    colCount[col] += 1;
                    regionCount[grid[row][col].getRegionId()] += 1;
                    if(hasAdjacentQueen(row, col)) return false; // Two queens are touching, board can't be solved
                }
            }
        }
        for(int row = 0; row < rowCount.length; row++) {
            if(rowCount[row] != 1) {
                return false;
            }
        }
        for(int col = 0; col < colCount.length; col++) {
            if (colCount[col] != 1) {
                return false;
            }
        }
        for(int reg = 0; reg < regionCount.length; reg++) {
            if(regionCount[reg] != 1) {
                return false;
            }
        }
        return true;
    }

    public void clear() { // Clears board and sets every state to empty
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                grid[row][col].setState(CellState.EMPTY);
            }
        }
    }

    public void clearAutoX() { // Clears board of each AUTO_X, needed for method applyAutoX()
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                if(grid[row][col].getState() == CellState.AUTO_X) {
                    grid[row][col].setState(CellState.EMPTY);
                }
            }
        }
    }

    private boolean isBlockedBy(int queenRow, int queenCol, int row, int col) { // Checks if field should be an X based on queen
        if (queenRow == row && queenCol == col) return false; // Same square doesn't change, this check is unimportant due to Empty cell check
        boolean sameRow = row == queenRow;
        boolean sameCol = col == queenCol;
        boolean sameRegion = grid[row][col].getRegionId() == grid[queenRow][queenCol].getRegionId();
        boolean adjacent = Math.abs(row - queenRow) <= 1 && Math.abs(col - queenCol) <= 1;

        return sameRow || sameCol || sameRegion || adjacent;

    }

    private void placeAutoX(int queenRow, int queenCol) { // Places them auto Xs for queen cords
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                if(grid[row][col].getState() == CellState.EMPTY && isBlockedBy(queenRow, queenCol, row, col)) {
                    grid[row][col].setState(CellState.AUTO_X);
                }
            }
        }
    }

    public void applyAutoX() { // For each existing queen place auto Xs
        clearAutoX();
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                if(grid[row][col].hasQueen()) {
                    placeAutoX(row, col);
                }
            }
        }
    }

    public Board copyEmpty() { // Returns an empty copied board with its regions, needed for the hint button
        int[][] regions = new int[size][size];
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                regions[row][col] = grid[row][col].getRegionId(); // Builds regions array by each grid region id
            }
        }

        return new Board(regions);
    }
    public boolean isEmpty() {
        for(int row = 0; row < size; row++) {
            for(int col = 0; col < size; col++) {
                if(grid[row][col].hasQueen() || grid[row][col].getState() == CellState.MARKED_X || grid[row][col].getState() == CellState.AUTO_X) {
                    return false;
                }
            }
        }
        return true;
    }
}
