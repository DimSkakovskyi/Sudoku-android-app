package com.example.sudoku;

public class SudokuGame {

    private final int[][] puzzle;
    private final int[][] solution;

    public SudokuGame(int[][] puzzle, int[][] solution) {
        this.puzzle = puzzle;
        this.solution = solution;
    }

    public int[][] getPuzzle() {
        return puzzle;
    }

    public int[][] getSolution() {
        return solution;
    }
}
