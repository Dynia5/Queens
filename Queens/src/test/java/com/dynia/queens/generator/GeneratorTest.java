package com.dynia.queens.generator;

import com.dynia.queens.model.Board;
import com.dynia.queens.solver.Solver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GeneratorTest {

    @Test
    void arraySizeCheck() {
        Generator generator = new Generator();
        for(int size = 5; size <= 8; size++) {
            for(int i=0; i < 10; i++) {
                int[][] regions = generator.generateByRetry(size);
                assertEquals(size, regions.length); // Checks that board row is the proper size
                for (int row = 0; row < size; row++) {
                    assertEquals(size, regions[row].length); // Checks that each board row is the proper size
                }
            }
        }
    }

    @Test
    void noUnclaimedSquaresCheck() {
        Generator generator = new Generator();
        for(int size = 5; size <=8; size++) {
            for(int i=0; i<10; i++) {
                int[][] regions = generator.generateByRetry(size);
                for(int row = 0; row < size; row++) {
                    for(int col = 0; col < size; col++) {
                        assertNotEquals(-1, regions[row][col]); // Checks that each square is claimed with a region ID
                    }
                }
            }
        }
    }

    @Test
    void validRegionIDsCheck() {
        Generator generator = new Generator();
        for(int size = 5; size <= 8; size++) {
            for(int i=0; i<10; i++) {
                int[][] regions = generator.generateByRetry(size);
                for(int row = 0; row < size; row++) {
                    for(int col = 0; col < size; col++) {
                        assertTrue(regions[row][col] >=0 && regions[row][col] < size); // Checks if each region ID is proper - is between 0 and size exclusive
                    }
                }
            }
        }
    }

    @Test
    void eachRegionIDExists() {
        Generator generator = new Generator();
        for(int size = 5; size <= 8; size++) {
            for(int i=0; i<10; i++) {
                int[][] regions = generator.generateByRetry(size);
                int[] count = new int[size];
                for(int row = 0; row < size; row++) {
                    for(int col = 0; col < size; col++) {
                        count[regions[row][col]]++;
                    }
                }
                for(int j=0; j<size; j++) {
                    assertTrue(count[j]>0); // Checks if each region id is properly used, each number from 0 to size exclusive should be counted at least once
                }
            }
        }
    }

    @Test
    void onlyOneSolutionCheck() {
        Generator generator = new Generator();
        Solver solver = new Solver();
        for(int size = 5; size <=8; size++) {
            for(int i=0; i<10; i++) {
                int[][] regions = generator.generateByRetry(size);
                Board board = new Board(regions);
                assertEquals(1, solver.countSolutions(board, 2)); // Function should only return one solution
            }
        }
    }
}