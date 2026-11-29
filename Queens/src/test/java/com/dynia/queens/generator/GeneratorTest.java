package com.dynia.queens.generator;

import com.dynia.queens.model.Board;
import com.dynia.queens.solver.Solver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GeneratorTest {

    private static final int[][] REGIONS = {
            {0, 0, 1, 1, 1},
            {0, 1, 1, 2, 2},
            {0, 3, 3, 2, 2},
            {3, 3, 4, 4, 2},
            {3, 4, 4, 4, 4}
    };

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

    @Test
    void allRegionsConnectedCheck() {
        Generator generator = new Generator();
        for(int regionId = 0; regionId < REGIONS.length; regionId++) {
            assertTrue(generator.isRegionConnected(REGIONS, regionId)); // Checks if each region in board belongs to one piece
        }
    }

    @Test
    void splitRegionIsNotConnectedCheck() {
        Generator generator = new Generator();
        int[][] split = {
                {0, 1, 1, 1, 1},
                {1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1},
                {1, 1, 1, 1, 1},
                {1, 1, 1, 1, 0}
        };
        assertFalse(generator.isRegionConnected(split, 0)); // Region 0 is not connected
        assertTrue(generator.isRegionConnected(split, 1)); // Region 1 is connected
    }

    @Test
    void missingRegionIsNotConnected() {
        Generator generator = new Generator();
        assertFalse(generator.isRegionConnected(REGIONS, 99)); // Non-existent region doesn't have any functionality
    }

    @Test
    void diagonalOnlyIsNotConnectedCheck() {
        Generator generator = new Generator();
        int[][] diagonal = {
                {0, 1, 1},
                {1, 0, 1},
                {1, 1, 1}
        };
        assertFalse(generator.isRegionConnected(diagonal, 0)); // Region 0 is connected diagonally - doesn't count as connected region
    }

    @Test
    void generatedRegionsAreConnectedCheck() {
        Generator generator = new Generator();
        for(int size = 5; size <= 8; size++) {
            for(int i = 0; i < 10; i++) {
                int[][] regions = generator.generateByRetry(size);
                for(int regionId = 0; regionId < size; regionId++) {
                    assertTrue(generator.isRegionConnected(regions, regionId)); // Every single region should be connected
                }
            }
        }
    }
    private void assertValidBoard(Generator generator, int[][] regions, int size) {
        // Size
        assertEquals(size, regions.length);
        for (int row = 0; row < size; row++) {
            assertEquals(size, regions[row].length);
        }

        // Every square has a valid region ID, and every region exists
        int[] count = new int[size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int id = regions[row][col];
                assertTrue(id >= 0 && id < size);
                count[id]++;
            }
        }
        for (int id = 0; id < size; id++) {
            assertTrue(count[id] > 0);
            assertTrue(generator.isRegionConnected(regions, id));
        }

        // Exactly one solution
        assertEquals(1, new Solver().countSolutions(new Board(regions), 2));
    }

    @Test
    void generateByRepairProducesValidBoards() {
        Generator generator = new Generator();
        for (int size = 5; size <= 9; size++) {
            for (int i = 0; i < 5; i++) {
                assertValidBoard(generator, generator.generateByRepair(size), size);
            }
        }
    }
}