/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaapplication7;

/**
 *
 * @author User
 */
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;


//
public class MultiThreadNQueenSolver {

    private final Board board;
    private final int size;
    private final AtomicBoolean solved = new AtomicBoolean(false);

    public MultiThreadNQueenSolver(Board board) {
        this.board = board;
        this.size = board.getSize();
    }

    public void solve() {
        ExecutorService executor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        Future<?>[] futures = new Future[size];

        for (int col = 0; col < size; col++) {
            final int startCol = col;
            futures[col] = executor.submit(() -> {
                IterativeNQueenSolver solver = new IterativeNQueenSolver(size, board.getBoard(), solved);
                solver.solveFromColumn(startCol);
            });
        }

        // انتظار انتهاء كل Threads
        for (Future<?> f : futures) {
            try { f.get(); } catch (Exception e) { e.printStackTrace(); }
        }

        executor.shutdown();
    }
}