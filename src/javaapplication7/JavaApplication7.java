/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package javaapplication7;

import java.util.Scanner;

/**
 *
 * @author User
 */
public class JavaApplication7 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter N (board size): ");
        int n = sc.nextInt();

        Board board = new Board(n);
        MultiThreadNQueenSolver solver = new MultiThreadNQueenSolver(board);

        long start = System.currentTimeMillis();
        solver.solve();
        long end = System.currentTimeMillis();

        int[][] solvedBoard = board.getBoard();
        if (solvedBoard != null)
            printBoard(solvedBoard);
        else
            System.out.println("No solution found!");

        System.out.println("\nExecution Time: " + (end - start) + " ms");
    }

    public static void printBoard(int[][] board) {
        int n = board.length;
        System.out.println("\nSolved Board:");
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++)
                System.out.print(board[i][j] + " ");
            System.out.println();
        }
    }
}
    
