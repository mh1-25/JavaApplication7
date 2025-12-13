package javaapplication7;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Multi-threaded N-Queens solver with GUI integration
 * Features:
 * - Parallel search using multiple threads
 * - Real-time progress updates to GUI
 * - Configurable delay for visualization
 * - Thread-safe solution sharing
 * - Finds ALL solutions, not just the first one
 */
public class MultiThreadNQueenSolverGUI {

    private final Board board;
    private final int size;
    private final List<int[][]> allSolutions;  // Synchronized list for all solutions
    private final AtomicBoolean stopped = new AtomicBoolean(false);
    private final int delay;
    private final NQueensGUI gui;
    private final int threadCount;
    private ExecutorService executor;

    /**
     * Constructor
     * @param board The board to solve (used for backward compatibility)
     * @param threadCount Number of parallel threads
     * @param delay Delay in milliseconds for visualization
     * @param gui Reference to GUI for updates
     */
    public MultiThreadNQueenSolverGUI(Board board, int threadCount, int delay, NQueensGUI gui) {
        this.board = board;
        this.size = board.getSize();
        this.threadCount = threadCount;
        this.delay = delay;
        this.gui = gui;
        this.allSolutions = Collections.synchronizedList(new ArrayList<>());
    }

    /**
     * Main solving method - distributes work across threads
     * Each thread explores starting positions and finds all solutions in that branch
     */
    public void solve() {
        executor = Executors.newFixedThreadPool(threadCount);
        List<Future<?>> futures = new ArrayList<>();

        // Determine how many starting columns to try
        // For small N with few threads, we might try all columns
        int columnsToTry = Math.min(size, Math.max(threadCount, size));
        
        // Each thread starts with a different column in row 0
        for (int col = 0; col < columnsToTry; col++) {
            final int startCol = col;
            final int threadId = col % threadCount;
            
            Future<?> future = executor.submit(() -> {
                IterativeNQueenSolverGUI solver = new IterativeNQueenSolverGUI(
                    size, 
                    allSolutions,  // Pass shared solutions list
                    stopped,
                    delay,
                    gui,
                    threadId
                );
                solver.solveFromColumn(startCol);
            });
            
            futures.add(future);
        }

        // Wait for all threads to complete
        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // After all threads finish, update the board with first solution (for compatibility)
        if (!allSolutions.isEmpty()) {
            board.SetSolvedBoard(allSolutions.get(0));
        }

        executor.shutdown();
    }

    /**
     * Stops all solving threads
     */
    public void stop() {
        stopped.set(true);
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /**
     * Checks if any solutions were found
     */
    public boolean isSolved() {
        return !allSolutions.isEmpty();
    }

    /**
     * Get all solutions found
     */
    public List<int[][]> getAllSolutions() {
        return new ArrayList<>(allSolutions);
    }

    /**
     * Get total number of solutions found
     */
    public int getSolutionCount() {
        return allSolutions.size();
    }
}