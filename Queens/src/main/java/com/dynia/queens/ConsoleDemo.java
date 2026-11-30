package com.dynia.queens;

import com.dynia.queens.generator.Generator;
import com.dynia.queens.model.Board;
import com.dynia.queens.model.CellState;
import com.dynia.queens.solver.Solver;

import java.util.ArrayList;
import java.util.Objects;

public class ConsoleDemo {
    public static boolean copiedBoardsMatch(ArrayList<Integer> originalBoard, ArrayList<Integer> copiedBoard) {
        for(int i=0; i < originalBoard.size(); i++) {
            if(!Objects.equals(originalBoard.get(i), copiedBoard.get(i))) {
                return false;
            }
        }
        return true;
    }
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
        int[] sizes = {9, 10, 11};
        for(int size : sizes) {
            System.out.println("Size: " + size);
            for(int i=0; i<5; i++) {
                long start = System.currentTimeMillis();
                generator.generateByRepair(size);
                long end = System.currentTimeMillis();

                System.out.println("Fresh boards: " + generator.getFreshBoards()
                        + ", repairs: " + generator.getRepairs()
                        + ", solver time: " + generator.getSolverTimeMillis() + " ms"
                        + ", total time: " + (end - start) + " ms");
            }
        }

        // Testing copying empty board functionality
        Board boardForCopy = new Board(generator.generateByRetry(5));
        System.out.println("New generated board: " + boardForCopy);
        System.out.println("Placing queen: ");
        boardForCopy.getCell(1, 1).setState(CellState.QUEEN);
        System.out.println("Copying board...");
        Board copiedBoard = boardForCopy.copyEmpty();
        System.out.println("Both boards: \nBoard with queen: " + boardForCopy + "\nCopied board (should be empty, only dots): " + copiedBoard);
        System.out.println("Confirming they're the same board by regionId: ");
        ArrayList<Integer> arrayListBoardForCopy = new ArrayList<>();
        ArrayList<Integer> arrayListCopiedBoard = new ArrayList<>();
        System.out.println("Original board:");
        for(int row = 0; row < boardForCopy.getSize(); row++) {
            for(int col = 0; col < boardForCopy.getSize(); col++) {
                int regionId = boardForCopy.getCell(row, col).getRegionId();
                System.out.print(regionId + " ");
                arrayListBoardForCopy.add(regionId);
            }
            System.out.print("\n");
        }
        System.out.println("Copied board:");
        for(int row = 0; row < copiedBoard.getSize(); row++) {
            for(int col = 0; col < copiedBoard.getSize(); col++) {
                int regionId = copiedBoard.getCell(row, col).getRegionId();
                System.out.print(regionId + " ");
                arrayListCopiedBoard.add(regionId);
            }
            System.out.print("\n");
        }

        if(copiedBoardsMatch(arrayListBoardForCopy, arrayListCopiedBoard)) {
            System.out.println("Boards match!");
            System.out.println("Source: first Array: " + arrayListBoardForCopy + ", second array: " + arrayListCopiedBoard);
        }
        else {
            System.out.println("Boards don't match!");
            System.out.println("Source: first Array: " + arrayListBoardForCopy + ", second array: " + arrayListCopiedBoard);
        }

        System.out.println("Generating multiple BIG example boards: ");
        int[] bigSizes = {9, 10, 11, 12, 13, 14};
        for(int size : bigSizes) {
            System.out.println("Size: " + size);
            for(int i=0; i<5; i++) {
                long start = System.currentTimeMillis();
                generator.generateByRepair(size);
                long end = System.currentTimeMillis();

                System.out.println("Time: " + (end - start) + " ms");
            }
            System.out.print("\n");
        }
    }
}
