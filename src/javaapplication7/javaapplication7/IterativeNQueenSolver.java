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

//public class SolvingNQueenBoard {
//
//    public Board board;

//    public SolvingNQueenBoard(Board _board) {
//        this.board = _board;
//    }
//
//    public void BackTrackingSolver() {
//        this.board.SetSolvedBoard(
//            BackTrack(0, new HashMap<>(), new HashMap<>(), new boolean[board.getSize()], board.getBoard(), board.getSize())
//        );
//    }
//
//    public int[][] BackTrack(int r, Map<Integer, Boolean> PosDiagonal, Map<Integer, Boolean> NegDiagonal,
//                             boolean[] Columns, int[][] solvedboard, int n) {
//
//        if (r == n) return solvedboard;
//
//        for (int c = 0; c < n; c++) {
//
//            if (Columns[c] || PosDiagonal.getOrDefault(r - c, false) || NegDiagonal.getOrDefault(r + c, false))
//                continue;
//
//            solvedboard[r][c] = 1;
//            Columns[c] = true;
//            PosDiagonal.put(r - c, true);
//            NegDiagonal.put(r + c, true);
//
//            int[][] result = BackTrack(r + 1, PosDiagonal, NegDiagonal, Columns, solvedboard, n);
//
//            if (result != null) return result;
//
//            solvedboard[r][c] = 0;
//            Columns[c] = false;
//            PosDiagonal.put(r - c, false);
//            NegDiagonal.put(r + c, false);
//        }
//
//        return null;
//    }
//}

import java.util.concurrent.atomic.AtomicBoolean;

public class IterativeNQueenSolver {

    private final int size;
    private final int[][] board;
    private final AtomicBoolean solved;

    public IterativeNQueenSolver(int size, int[][] board, AtomicBoolean solved) {
        this.size = size;
        this.board = board;
        this.solved = solved;
    }

    // iterative backtracking starting from row 1, queen at row0Col is already placed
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
                    // حل كامل
                    if (solved.compareAndSet(false, true)) {
                        // نقل الحل إلى Board المشترك
                        for (int i = 0; i < size; i++) {
                            for (int j = 0; j < size; j++)
                                board[i][j] = (rows[i] == j) ? 1 : 0;
                        }
                    }
                    return;
                }
            } else {
                // backtrack
                r--;
                if (r > 0) c = rows[r] + 1;
            }
        }
    }

    private boolean isSafe(int[] rows, int r, int c) {
        for (int i = 0; i < r; i++) {
            if (rows[i] == c || Math.abs(rows[i] - c) == r - i)
                return false;
        }
        return true;
    }
}