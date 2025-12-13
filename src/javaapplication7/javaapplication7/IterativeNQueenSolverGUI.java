package javaapplication7;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Iterative backtracking N-Queens solver with real-time GUI updates
 * This class performs the actual solving algorithm and sends updates to GUI
 */
public class IterativeNQueenSolverGUI {

    private final int size;
    private final int[][] sharedBoard;  // Reference to shared board for final solution
    private final AtomicBoolean solved;
    private final AtomicBoolean stopped;
    private final int delay;
    private final NQueensGUI gui;
    private final int threadId;
    
    // Local working board for this thread
    private int[][] localBoard;

    /**
     * Constructor
     * @param size Board size (N)
     * @param sharedBoard Shared board for storing final solution
     * @param solved Atomic flag indicating if any thread found solution
     * @param stopped Atomic flag for stopping execution
     * @param delay Milliseconds to wait between steps (for visualization)
     * @param gui GUI reference for sending updates
     * @param threadId This thread's identifier
     */
    public IterativeNQueenSolverGUI(int size, int[][] sharedBoard, AtomicBoolean solved, 
                                    AtomicBoolean stopped, int delay, NQueensGUI gui, int threadId) {
        this.size = size;
        this.sharedBoard = sharedBoard;
        this.solved = solved;
        this.stopped = stopped;
        this.delay = delay;
        this.gui = gui;
        this.threadId = threadId;
        this.localBoard = new int[size][size];
    }

    /**
     * Main solving method - starts from a specific column in row 0
     * Uses iterative backtracking to avoid stack overflow for large N
     * 
     * @param row0Col Starting column for queen in row 0
     */
    public void solveFromColumn(int row0Col) {
        // Check if already solved or stopped
        if (solved.get() || stopped.get()) return;

        // Array to track queen positions: rows[i] = column of queen in row i
        int[] rows = new int[size];
        rows[0] = row0Col;  // Place first queen
        
        // Update local board and notify GUI
        updateLocalBoard(rows, 1);
        notifyGUI(1, true);

        int r = 1;  // Start from row 1
        int c = 0;  // Current column to try

        // Iterative backtracking loop
        while (r > 0 && !solved.get() && !stopped.get()) {
            boolean found = false;
            
            // Try to place queen in current row
            while (c < size && !solved.get() && !stopped.get()) {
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
                    // Atomically claim the solution
                    if (solved.compareAndSet(false, true)) {
                        // Copy solution to shared board
                        synchronized (sharedBoard) {
                            for (int i = 0; i < size; i++) {
                                for (int j = 0; j < size; j++) {
                                    sharedBoard[i][j] = (rows[i] == j) ? 1 : 0;
                                }
                            }
                        }
                        
                        // Final update to GUI with solution
                        updateLocalBoard(rows, size);
                        notifyGUI(size, false);
                        markSolved();
                    }
                    return;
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
        
        // Thread finished without finding solution
        notifyGUI(0, false);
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
     * Notifies GUI of current state
     * 
     * @param currentRow Current row being processed
     * @param working Whether the thread is actively working
     */
    private void notifyGUI(int currentRow, boolean working) {
        if (gui != null && !solved.get()) {
            gui.updateThreadPanel(threadId, copyBoard(localBoard), currentRow, working);
        }
    }

    /**
     * Marks this thread as having found a solution in the GUI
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
}