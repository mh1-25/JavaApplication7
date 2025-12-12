package javaapplication7;

import java.util.ArrayList;
import java.util.List;

/**
 * Real-time N-Queens solver with GUI callback support
 * Updates the GUI as it explores the solution space
 */
public class RealTimeIterativeNQueenSolver {
    
    private final int size;
    private final int delay;
    private final List<int[][]> solutions;
    private final NQueensGUI.ThreadStatusPanel statusPanel;
    
    public RealTimeIterativeNQueenSolver(int size, int delay, NQueensGUI.ThreadStatusPanel statusPanel) {
        this.size = size;
        this.delay = delay;
        this.solutions = new ArrayList<>();
        this.statusPanel = statusPanel;
    }
    
    /**
     * Find all solutions starting with a queen at (0, row0Col)
     * Updates GUI in real-time during the search
     */
    public List<int[][]> solveFromColumn(int row0Col) {
        solutions.clear();
        
        if (size == 1) {
            // Special case: 1x1 board
            int[][] board = new int[1][1];
            board[0][0] = 1;
            solutions.add(board);
            updateGUI(board, 0);
            return solutions;
        }
        
        int[] rows = new int[size]; // rows[i] = column of queen in row i
        rows[0] = row0Col;
        
        int r = 1; // start from row 1
        int c = 0;
        
        while (r >= 1) {
            // Update GUI with current search state
            if (delay > 0) {
                updateGUI(createBoard(rows, r), r);
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return solutions;
                }
            }
            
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
                    int[][] solution = createBoard(rows, r);
                    solutions.add(solution);
                    updateGUI(solution, r);
                    
                    // Small pause to show the solution
                    if (delay > 0) {
                        try {
                            Thread.sleep(delay * 2);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return solutions;
                        }
                    }
                    
                    // Backtrack to find more solutions
                    r--;
                    c = rows[r] + 1;
                }
            } else {
                // Backtrack
                r--;
                if (r >= 1) {
                    c = rows[r] + 1;
                } else {
                    break; // No more solutions with this starting column
                }
            }
        }
        
        return solutions;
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
    
    /**
     * Create a 2D board representation from the rows array
     * Only fills up to currentRow to show partial progress
     */
    private int[][] createBoard(int[] rows, int currentRow) {
        int[][] board = new int[size][size];
        for (int i = 0; i < Math.min(currentRow, size); i++) {
            board[i][rows[i]] = 1;
        }
        return board;
    }
    
    /**
     * Update the GUI with current board state
     */
    private void updateGUI(int[][] board, int currentRow) {
        if (statusPanel != null) {
            statusPanel.updateBoard(board, currentRow);
        }
    }
    
    /**
     * Get all solutions found
     */
    public List<int[][]> getSolutions() {
        return solutions;
    }
}
