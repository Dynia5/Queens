package com.dynia.queens;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;
import com.dynia.queens.solver.Solver;

public class ConsoleDemo {
    public static void main(String[] args) {

        int[][] regions = {
                {0, 0, 1, 1, 1},
                {0, 1, 1, 2, 2},
                {0, 3, 3, 2, 2},
                {3, 3, 4, 4, 2},
                {3, 4, 4, 4, 4}
        };
        Board board = new Board(regions);
        Solver solver = new Solver();
        if(solver.solve(board)) {
            System.out.println("Board solved:\n" + board);
        }
        else {
            System.out.println("Board cannot be solved:\n" + board);
        }
    }
}
