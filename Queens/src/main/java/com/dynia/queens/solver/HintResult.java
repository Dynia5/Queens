package com.dynia.queens.solver;

public enum HintResult {
    REMOVED_WRONG_QUEEN, // Removes wrong placed queen on board
    REMOVED_WRONG_X,
    PLACED_QUEEN, // Adds queen to board - currently when current board is correct queen-wise
    NOTHING_TO_DO // Board complete - nothing to add
}
