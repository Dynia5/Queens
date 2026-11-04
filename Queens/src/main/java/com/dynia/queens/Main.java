package com.dynia.queens;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;

public class Main {
    public static void main(String[] args) {

        int[][] regions = {
                {0, 0, 1, 1, 1},
                {0, 1, 1, 2, 2},
                {0, 3, 3, 2, 2},
                {3, 3, 4, 4, 2},
                {3, 4, 4, 4, 4}
        };
        Board board = new Board(regions);
        board.getCell(2, 0).setState(CellState.QUEEN);

        System.out.println("Board:\n" + board);
        System.out.println("Can place queen in 2, 3: " + board.canPlaceQueen(2, 3)); // Should return false
        System.out.println("Can place queen in 4, 0: " + board.canPlaceQueen(4, 0)); // Should return false
        System.out.println("Can place queen in 0, 1: " + board.canPlaceQueen(0, 1)); // Should return false
        System.out.println("Can place queen in 1, 1: " + board.canPlaceQueen(1, 1)); // Should return false
        System.out.println("Can place queen in 0, 3: " + board.canPlaceQueen(0, 3)); // Should return true
    }
}
