package com.example.sudoku;

import android.util.Log;

public class AppLogger {

    private static final String GLOBAL_TAG = "SudokuApp";

    public static void d(String tag, String message) {
        Log.d(GLOBAL_TAG + "-" + tag, message);
    }

    public static void e(String tag, String message, Throwable throwable) {
        Log.e(GLOBAL_TAG + "-" + tag, message, throwable);
    }

    public static void e(String tag, String message) {
        Log.e(GLOBAL_TAG + "-" + tag, message);
    }
}
