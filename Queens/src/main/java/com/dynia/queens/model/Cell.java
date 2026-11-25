package com.dynia.queens.model;

public class Cell {
    private final int row;
    private final int col;
    private final int regionId;
    private CellState state;

    public Cell(int row, int col, int regionId) {
        this.row = row;
        this.col = col;
        this.regionId = regionId;
        state = CellState.EMPTY;
    }

    public int getRow() {
        return row;
    }
    public int getCol() {
        return col;
    }
    public int getRegionId() {
        return regionId;
    }
    public CellState getState() {
        return state;
    }

    public void setState(CellState state) {
        this.state = state;
    }

    public boolean hasQueen() {
        return state == CellState.QUEEN;
    }

    @Override
    public String toString() {
        if (state == CellState.QUEEN) {
            return "Q";
        }
        if (state == CellState.MARKED_X || state == CellState.AUTO_X) {
            return "X";
        }
        else return ".";
    }

    public void cycleState() { // Cycles between Cell states for UI purposes (game rule)
        if (state == CellState.EMPTY) {
            setState(CellState.MARKED_X);
        }
        else if(state == CellState.MARKED_X || state == CellState.AUTO_X) {
            setState(CellState.QUEEN);
        }
        else if(state == CellState.QUEEN) {
            setState(CellState.EMPTY);
        }
    }
}
