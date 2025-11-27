package com.example.sudoku;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.gridlayout.widget.GridLayout;

public class MainActivity extends AppCompatActivity {

    private SudokuGame game;
    private EditText[][] cells = new EditText[9][9];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupGrid();

        Button btnNewGame = findViewById(R.id.btnNewGame);
        Button btnCheck = findViewById(R.id.btnCheck);
        Button btnShowSolution = findViewById(R.id.btnShowSolution);

        btnNewGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startNewGame();
            }
        });

        btnShowSolution.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSolution();
            }
        });

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkSolution();
            }
        });

        startNewGame();
    }

    private void showSolution() {
        if (game == null) return;

        int[][] sol = game.getSolution();
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                EditText cell = cells[row][col];
                cell.setText(String.valueOf(sol[row][col]));
                cell.setEnabled(false); // після автозаповнення блокуємо редагування
            }
        }

        Toast.makeText(this, "Розв’язок підставлено", Toast.LENGTH_SHORT).show();
        AppLogger.d("MainActivity", "Solution autofilled");
    }


    // Створення 9x9 поля EditText у GridLayout
    private void setupGrid() {
        GridLayout grid = findViewById(R.id.gridSudoku);
        grid.setRowCount(9);
        grid.setColumnCount(9);

        int thin = dpToPx(2);   // тонкі лінії
        int thick = dpToPx(6);  // товсті між 3x3 блоками

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                EditText edit = new EditText(this);

                GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                        GridLayout.spec(row, 1f),
                        GridLayout.spec(col, 1f)
                );
                params.width = 0;
                params.height = 0;

                // товсті проміжки на межах блоків 3x3
                int left = (col % 3 == 0) ? thick : thin;
                int top = (row % 3 == 0) ? thick : thin;
                int right = (col == 8) ? thick : thin;
                int bottom = (row == 8) ? thick : thin;

                params.setMargins(left, top, right, bottom);

                edit.setLayoutParams(params);
                edit.setGravity(Gravity.CENTER);
                edit.setTextSize(18f);
                edit.setInputType(InputType.TYPE_CLASS_NUMBER);
                edit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1)});
                edit.setBackgroundResource(android.R.drawable.edit_text);

                grid.addView(edit);
                cells[row][col] = edit;
            }
        }
    }

    // helper
    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }


    // Генерація нової гри
    private void startNewGame() {
        AppLogger.d("MainActivity", "Starting new Sudoku game");
        game = SudokuEngine.generateGame(45); // 45 видалених клітинок ≈ середня складність

        int[][] puzzle = game.getPuzzle();

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int value = puzzle[row][col];
                EditText cell = cells[row][col];

                if (value == 0) {
                    cell.setText("");
                    cell.setEnabled(true);
                } else {
                    cell.setText(String.valueOf(value));
                    cell.setEnabled(false); // стартові числа не змінюємо
                }
            }
        }
    }

    // Перевірка розв’язку користувача
    private void checkSolution() {
        int[][] playerBoard = new int[9][9];

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                String text = cells[row][col].getText().toString().trim();
                int value;
                try {
                    value = Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    value = 0;
                }
                playerBoard[row][col] = value;
            }
        }

        // 1) Перевірка, що поле повне й дотримані правила судоку
        if (!SudokuEngine.isCompleteAndValid(playerBoard)) {
            AppLogger.d("MainActivity", "Solution is invalid or incomplete");
            Toast.makeText(this, R.string.message_incorrect, Toast.LENGTH_SHORT).show();
            return;
        }

        // 2) Порівняння з правильним розв’язком
        boolean correct = SudokuEngine.boardsEqual(
                playerBoard,
                game.getSolution()
        );

        if (correct) {
            AppLogger.d("MainActivity", "User solved Sudoku correctly");
            Toast.makeText(this, R.string.message_correct, Toast.LENGTH_LONG).show();
        } else {
            AppLogger.d("MainActivity", "User solution has mistakes");
            Toast.makeText(this, R.string.message_incorrect, Toast.LENGTH_SHORT).show();
        }
    }
}
