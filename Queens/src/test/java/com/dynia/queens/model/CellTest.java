package com.dynia.queens.model;

import org.junit.jupiter.api.Test;

import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

public class CellTest {

    @Test
    void cycleStateCyclesProperly() { // Checks cycleState function if it properly cycles
        // Proper order:
        /*
            EMPTY
            MARKED_X
            QUEEN
         */
        Cell cell = new Cell(0, 0, 0);
        cell.cycleState();
        assertSame(CellState.MARKED_X, cell.getState());
        cell.cycleState();
        assertSame(CellState.QUEEN, cell.getState());
        cell.cycleState();
        assertSame(CellState.EMPTY, cell.getState());
    }

    @Test
    void hasQueenCheck() {
        // Checks hasQueen() alongside with checking if CellState is proper
        Cell cell = new Cell(0, 0, 0);
        cell.setState(CellState.QUEEN);
        assertTrue(cell.hasQueen());
        assertNotSame(CellState.EMPTY, cell.getState());
        assertNotSame(CellState.MARKED_X, cell.getState());
    }

    @Test
    void getRegionIdCheck() { // Checks getRegionId()
        int randomRegionId = ThreadLocalRandom.current().nextInt(0, 10);
        Cell cell = new Cell(0, 0, randomRegionId);
        assertEquals(cell.getRegionId(), randomRegionId);
    }
    @Test
    void getRowAndColCheck() { // Checks both getRow() and getCell()
        int randomRow = ThreadLocalRandom.current().nextInt(0, 5);
        int randomCol = ThreadLocalRandom.current().nextInt(0, 5);
        Cell cell = new Cell(randomRow, randomCol, 0);
        assertEquals(cell.getRow(), randomRow);
        assertEquals(cell.getCol(), randomCol);
    }
}