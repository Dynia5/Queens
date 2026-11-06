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

        if(solver.solve(board)) {
            System.out.println("Board solved:\n" + board);
            System.out.println("Is now solved? (Should return true): " + board.isSolved()); // Solved board should return true
        }
        else {
            System.out.println("Board cannot be solved:\n" + board);
            System.out.println("Now it shouldn't be solved, checking: " + board.isSolved()); // Unsolvable boards should return false
        }
        Generator generator = new Generator();
        System.out.println("\n\n\nChecking generator:\n");
        System.out.println(Arrays.toString(generator.placeQueens(8)));
        System.out.println(Arrays.toString(generator.placeQueens(8)));
        System.out.println(Arrays.toString(generator.placeQueens(8)));
        System.out.println(Arrays.toString(generator.placeQueens(8)));
        System.out.println(Arrays.toString(generator.placeQueens(8)));
        System.out.println(Arrays.toString(generator.placeQueens(8)));
        System.out.println(Arrays.toString(generator.placeQueens(8)));
        System.out.println(Arrays.toString(generator.placeQueens(8)));
    }
}
