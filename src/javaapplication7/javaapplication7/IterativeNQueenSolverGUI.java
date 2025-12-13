package javaapplication7;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Iterative backtracking N-Queens solver with real-time GUI updates
 * This class performs the actual solving algorithm and sends updates to GUI
 * Modified to find ALL solutions, not just the first one
 */
public class IterativeNQueenSolverGUI {

    private final int size;
    private final List<int[][]> sharedSolutions;  // Shared list for all solutions
    private final AtomicBoolean stopped;
    private final int delay;
    private final NQueensGUI gui;
    private final int threadId;
    
    // Local working board for this thread
    private int[][] localBoard;
    private int solutionsFoundByThisThread = 0;

    /**
     * Constructor
     * @param size Board size (N)
     * @param sharedSolutions Shared list for storing all solutions
     * @param stopped Atomic flag for stopping execution
     * @param delay Milliseconds to wait between steps (for visualization)
     * @param gui GUI reference for sending updates
     * @param threadId This thread's identifier
     */
    public IterativeNQueenSolverGUI(int size, List<int[][]> sharedSolutions, 
                                    AtomicBoolean stopped, int delay, NQueensGUI gui, int threadId) {
        this.size = size;
        this.sharedSolutions = sharedSolutions;
        this.stopped = stopped;
        this.delay = delay;
        this.gui = gui;
        this.threadId = threadId;
        this.localBoard = new int[size][size];
    }

    /**
     * Main solving method - starts from a specific column in row 0
     * Uses iterative backtracking to find ALL solutions
     * 
     * @param row0Col Starting column for queen in row 0
     */
    public void solveFromColumn(int row0Col) {
        // Check if stopped
        if (stopped.get()) return;

        // Special case for N=1
        if (size == 1) {
            int[][] solution = new int[1][1];
            solution[0][0] = 1;
            synchronized (sharedSolutions) {
                sharedSolutions.add(deepCopy(solution));
            }
            updateLocalBoard(new int[]{0}, 1);
            notifyGUI(1, false);
            gui.notifySolutionFound(threadId, solution);
            solutionsFoundByThisThread++;
            return;
        }

        // Array to track queen positions: rows[i] = column of queen in row i
        int[] rows = new int[size];
        rows[0] = row0Col;  // Place first queen
        
        // Update local board and notify GUI
        updateLocalBoard(rows, 1);
        notifyGUI(1, true);

        int r = 1;  // Start from row 1
        int c = 0;  // Current column to try

        // Iterative backtracking loop - continues until all solutions explored
        while (r > 0 && !stopped.get()) {
            boolean found = false;
            
            // Try to place queen in current row
            while (c < size && !stopped.get()) {
                if (isSafe(rows, r, c)) {
                    rows[r] = c;
                    found = true;
                    break;
                }
                c++;
            }

            if (found) {
                // Successfully placed queen, move to next row
                r++;
                c = 0;
                
                // Update visualization
                updateLocalBoard(rows, r);
                notifyGUI(r, true);
                
                // Add delay for visualization
                if (delay > 0) {
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                
                // Check if we've placed all queens (solution found!)
                if (r == size) {
                    // Found a complete solution - add it to shared list
                    int[][] solution = createBoardFromRows(rows);
                    
                    synchronized (sharedSolutions) {
                        sharedSolutions.add(deepCopy(solution));
                    }
                    
                    solutionsFoundByThisThread++;
                    
                    // Notify GUI of new solution
                    updateLocalBoard(rows, size);
                    notifyGUI(size, false);
                    gui.notifySolutionFound(threadId, solution);
                    
                    // Extra pause to show the solution
                    if (delay > 0) {
                        try {
                            Thread.sleep(delay * 2);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                    
                    // Backtrack to find more solutions
                    r--;
                    c = rows[r] + 1;
                }
            } else {
                // Backtrack: no valid position found in current row
                r--;
                if (r > 0) {
                    c = rows[r] + 1;  // Try next column in previous row
                    
                    // Update visualization for backtracking
                    updateLocalBoard(rows, r);
                    notifyGUI(r, true);
                    
                    if (delay > 0) {
                        try {
                            Thread.sleep(delay);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }
            }
        }
        
        // Thread finished - mark as completed
        notifyGUI(0, false);
        if (solutionsFoundByThisThread > 0) {
            markSolved();
        }
    }

    /**
     * Checks if placing a queen at (r, c) is safe
     * A position is safe if no other queen can attack it
     * 
     * @param rows Array of queen positions
     * @param r Row to check
     * @param c Column to check
     * @return true if position is safe
     */
    private boolean isSafe(int[] rows, int r, int c) {
        for (int i = 0; i < r; i++) {
            // Check same column
            if (rows[i] == c) return false;
            
            // Check diagonals
            // Two queens are on same diagonal if |row1-row2| == |col1-col2|
            if (Math.abs(rows[i] - c) == r - i) return false;
        }
        return true;
    }

    /**
     * Updates the local board based on current queen positions
     * 
     * @param rows Array of queen positions
     * @param upToRow Update board up to this row
     */
    private void updateLocalBoard(int[] rows, int upToRow) {
        // Clear board
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                localBoard[i][j] = 0;
            }
        }
        
        // Place queens
        for (int i = 0; i < upToRow && i < size; i++) {
            localBoard[i][rows[i]] = 1;
        }
    }

    /**
     * Creates a 2D board from the rows array
     */
    private int[][] createBoardFromRows(int[] rows) {
        int[][] board = new int[size][size];
        for (int i = 0; i < size; i++) {
            board[i][rows[i]] = 1;
        }
        return board;
    }

    /**
     * Notifies GUI of current state
     * 
     * @param currentRow Current row being processed
     * @param working Whether the thread is actively working
     */
    private void notifyGUI(int currentRow, boolean working) {
        if (gui != null) {
            gui.updateThreadPanel(threadId, copyBoard(localBoard), currentRow, working);
        }
    }

    /**
     * Marks this thread as having found solutions in the GUI
     */
    private void markSolved() {
        if (gui != null) {
            gui.markThreadSolved(threadId);
        }
    }

    /**
     * Creates a deep copy of the board
     * Necessary to prevent race conditions when updating GUI
     * 
     * @param board Board to copy
     * @return Deep copy of the board
     */
    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[size][size];
        for (int i = 0; i < size; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, size);
        }
        return copy;
    }

    /**
     * Creates a deep copy of a board
     */
    private int[][] deepCopy(int[][] board) {
        int[][] copy = new int[board.length][board.length];
        for (int i = 0; i < board.length; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, board.length);
        }
        return copy;
    }
    
    /**
     * Get number of solutions found by this thread
     */
    public int getSolutionsCount() {
        return solutionsFoundByThisThread;
    }
}