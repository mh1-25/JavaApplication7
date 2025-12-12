package javaapplication7;

import java.util.concurrent.atomic.AtomicBoolean;

public class FixedIterativeNQueenSolver {

    private final int size;
    private final int[][] board;
    private final AtomicBoolean solved;

    public FixedIterativeNQueenSolver(int size, int[][] board, AtomicBoolean solved) {
        this.size = size;
        this.board = board;
        this.solved = solved;
    }

    /**
     * Iterative backtracking starting from row 1, queen at row0Col is already placed
     */
    public void solveFromColumn(int row0Col) {
        if (solved.get()) return;

        int[] rows = new int[size]; // rows[i] = column of queen in row i
        rows[0] = row0Col;

        int r = 1; // start from row 1
        int c = 0;

        while (r > 0) {
            boolean found = false;
            
            while (c < size) {
                if (isSafe(rows, r, c)) {
                    rows[r] = c;
                    found = true;
                    break;
                }
                c++;
            }

            if (found) {
                r++;
                c = 0;
                
                if (r == size) {
                    // Found a complete solution
                    if (solved.compareAndSet(false, true)) {
                        // Copy solution to shared board
                        synchronized (board) {
                            for (int i = 0; i < size; i++) {
                                for (int j = 0; j < size; j++) {
                                    board[i][j] = (rows[i] == j) ? 1 : 0;
                                }
                            }
                        }
                    }
                    return;
                }
            } else {
                // Backtrack
                r--;
                if (r > 0) {
                    c = rows[r] + 1;
                } else {
                    break; // No solution with this starting column
                }
            }
        }
    }

    /**
     * Check if placing a queen at (r, c) is safe
     */
    private boolean isSafe(int[] rows, int r, int c) {
        for (int i = 0; i < r; i++) {
            // Check same column or diagonal
            if (rows[i] == c || Math.abs(rows[i] - c) == r - i) {
                return false;
            }
        }
        return true;
    }
}
