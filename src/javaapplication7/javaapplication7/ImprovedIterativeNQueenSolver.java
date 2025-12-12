package javaapplication7;

import java.util.ArrayList;
import java.util.List;

public class ImprovedIterativeNQueenSolver {
    
    private final int size;
    private final List<int[][]> solutions;
    
    public ImprovedIterativeNQueenSolver(int size) {
        this.size = size;
        this.solutions = new ArrayList<>();
    }
    
    /**
     * Find all solutions starting with a queen at (0, row0Col)
     */
    public List<int[][]> solveFromColumn(int row0Col) {
        solutions.clear();
        
        if (size == 1) {
            // Special case: 1x1 board
            int[][] board = new int[1][1];
            board[0][0] = 1;
            solutions.add(board);
            return solutions;
        }
        
        int[] rows = new int[size]; // rows[i] = column of queen in row i
        rows[0] = row0Col;
        
        int r = 1; // start from row 1
        int c = 0;
        
        while (r >= 1) {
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
                    solutions.add(createBoard(rows));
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
     */
    private int[][] createBoard(int[] rows) {
        int[][] board = new int[size][size];
        for (int i = 0; i < size; i++) {
            board[i][rows[i]] = 1;
        }
        return board;
    }
    
    /**
     * Get all solutions found
     */
    public List<int[][]> getSolutions() {
        return solutions;
    }
}
