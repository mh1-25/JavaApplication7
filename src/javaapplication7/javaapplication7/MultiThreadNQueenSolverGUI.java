package javaapplication7;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Multi-threaded N-Queens solver with GUI integration
 * Features:
 * - Parallel search using multiple threads
 * - Real-time progress updates to GUI
 * - Configurable delay for visualization
 * - Thread-safe solution sharing
 */
public class MultiThreadNQueenSolverGUI {

    private final Board board;
    private final int size;
    private final AtomicBoolean solved = new AtomicBoolean(false);
    private final AtomicBoolean stopped = new AtomicBoolean(false);
    private final int delay;
    private final NQueensGUI gui;
    private final int threadCount;
    private ExecutorService executor;

    /**
     * Constructor
     * @param board The board to solve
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
    }

    /**
     * Main solving method - distributes work across threads
     */
    public void solve() {
        executor = Executors.newFixedThreadPool(threadCount);
        Future<?>[] futures = new Future[size];

        // Each thread starts with a different column in row 0
        for (int col = 0; col < size && col < threadCount; col++) {
            final int startCol = col;
            final int threadId = col;
            
            futures[col] = executor.submit(() -> {
                IterativeNQueenSolverGUI solver = new IterativeNQueenSolverGUI(
                    size, 
                    board.getBoard(), 
                    solved, 
                    stopped,
                    delay,
                    gui,
                    threadId
                );
                solver.solveFromColumn(startCol);
            });
        }

        // Wait for all threads
        for (int i = 0; i < size && i < threadCount; i++) {
            try {
                futures[i].get();
            } catch (Exception e) {
                e.printStackTrace();
            }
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
     * Checks if a solution was found
     */
    public boolean isSolved() {
        return solved.get();
    }
}