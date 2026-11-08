package com.dynia.queens;

import com.dynia.queens.generator.Generator;
import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;
import com.dynia.queens.solver.Solver;

import java.lang.reflect.Array;
import java.util.Arrays;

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

        System.out.println("Is solved? (Should return false): " + board.isSolved()); // Checking if solved, should return false on empty board

        System.out.println("Amount of solutions for this board: " + solver.countSolutions(board, 10));

        if(solver.solve(board)) {
            System.out.println("Board solved:\n" + board);
            System.out.println("Is now solved? (Should return true): " + board.isSolved()); // Solved board should return true
        }
        else {
            System.out.println("Board cannot be solved:\n" + board);
            System.out.println("Now it shouldn't be solved, checking: " + board.isSolved()); // Unsolvable boards should return false
        }

        System.out.println("Generating multiple example boards: ");
        Generator generator = new Generator();
        int[] sizes = {5, 8, 9, 12};
        for(int size : sizes) {
            System.out.println("Size: " + size);
            for(int i=0; i<5; i++) {
                long start = System.currentTimeMillis();
                generator.generate(size);
                long end = System.currentTimeMillis();

                System.out.println("Attempts: " + generator.getAttempts() + ", time: " + (end - start) + " ms");
            }
        }

    }
}
