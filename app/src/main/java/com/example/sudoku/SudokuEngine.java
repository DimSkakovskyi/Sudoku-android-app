package com.example.sudoku;

import java.util.Random;

public class SudokuEngine {

    private static final int SIZE = 9;
    private static final int BOX_SIZE = 3;

    private SudokuEngine() {
        // utility-клас
    }

    // Генерація нової гри
    public static SudokuGame generateGame(int removedCells) {
        Random rnd = new Random(System.currentTimeMillis());

        int[][] solution = new int[SIZE][SIZE];

        // Заповнюємо дошку повним розв’язком backtracking-ом
        fillBoard(solution, 0, rnd);

        // Копія як задача
        int[][] puzzle = copyBoard(solution);

        // Видаляємо клітинки для отримання задачі
        removeCells(puzzle, removedCells, rnd);

        return new SudokuGame(puzzle, solution);
    }

    // Рекурсивний backtracking для заповнення дошки
    private static boolean fillBoard(int[][] board, int cellIndex, Random rnd) {
        if (cellIndex == SIZE * SIZE) {
            return true;
        }

        int row = cellIndex / SIZE;
        int col = cellIndex % SIZE;

        if (board[row][col] != 0) {
            return fillBoard(board, cellIndex + 1, rnd);
        }

        int[] numbers = shuffledNumbers(rnd);

        for (int i = 0; i < numbers.length; i++) {
            int num = numbers[i];
            if (isSafe(board, row, col, num)) {
                board[row][col] = num;
                if (fillBoard(board, cellIndex + 1, rnd)) {
                    return true;
                }
                // backtrack
                board[row][col] = 0;
            }
        }
        return false;
    }

    private static int[] shuffledNumbers(Random rnd) {
        int[] arr = new int[9];
        for (int i = 0; i < 9; i++) {
            arr[i] = i + 1;
        }
        // простий Fisher–Yates shuffle
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
        return arr;
    }

    private static void removeCells(int[][] board, int cellsToRemove, Random rnd) {
        int removed = 0;
        while (removed < cellsToRemove) {
            int row = rnd.nextInt(SIZE);
            int col = rnd.nextInt(SIZE);
            if (board[row][col] != 0) {
                board[row][col] = 0;
                removed++;
            }
        }
    }

    private static int[][] copyBoard(int[][] src) {
        int[][] dst = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(src[r], 0, dst[r], 0, SIZE);
        }
        return dst;
    }

    // Перевірка, чи можна поставити num у (row, col)
    private static boolean isSafe(int[][] board, int row, int col, int num) {
        // рядок і стовпчик
        for (int i = 0; i < SIZE; i++) {
            if (board[row][i] == num) return false;
            if (board[i][col] == num) return false;
        }

        // блок 3x3
        int boxRow = row - row % BOX_SIZE;
        int boxCol = col - col % BOX_SIZE;

        for (int r = boxRow; r < boxRow + BOX_SIZE; r++) {
            for (int c = boxCol; c < boxCol + BOX_SIZE; c++) {
                if (board[r][c] == num) return false;
            }
        }
        return true;
    }

    // Чи поле повністю заповнене й коректне
    public static boolean isCompleteAndValid(int[][] board) {
        // усі клітинки в діапазоні 1..9
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int v = board[r][c];
                if (v < 1 || v > 9) {
                    return false;
                }
            }
        }

        // рядки
        for (int r = 0; r < SIZE; r++) {
            boolean[] seen = new boolean[10];
            for (int c = 0; c < SIZE; c++) {
                int v = board[r][c];
                if (seen[v]) return false;
                seen[v] = true;
            }
        }

        // стовпчики
        for (int c = 0; c < SIZE; c++) {
            boolean[] seen = new boolean[10];
            for (int r = 0; r < SIZE; r++) {
                int v = board[r][c];
                if (seen[v]) return false;
                seen[v] = true;
            }
        }

        // блоки 3x3
        for (int boxRow = 0; boxRow < SIZE; boxRow += BOX_SIZE) {
            for (int boxCol = 0; boxCol < SIZE; boxCol += BOX_SIZE) {
                boolean[] seen = new boolean[10];
                for (int r = boxRow; r < boxRow + BOX_SIZE; r++) {
                    for (int c = boxCol; c < boxCol + BOX_SIZE; c++) {
                        int v = board[r][c];
                        if (seen[v]) return false;
                        seen[v] = true;
                    }
                }
            }
        }

        return true;
    }

    // Порівняння двох дощок
    public static boolean boardsEqual(int[][] a, int[][] b) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (a[r][c] != b[r][c]) {
                    return false;
                }
            }
        }
        return true;
    }
}
