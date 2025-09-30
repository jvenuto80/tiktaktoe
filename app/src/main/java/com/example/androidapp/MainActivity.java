package com.example.androidapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.RadioGroup;
import android.widget.RadioButton;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private char[][] board = new char[3][3];
    private boolean playerX = true;
    private TextView statusText, titleText, scoreText;
    private Button[] buttons = new Button[9];
    private Button resetButton;
    private RadioGroup modeGroup;
    private RadioButton humanMode, computerMode;
    private boolean vsComputer = false;
    private int xWins = 0, oWins = 0, draws = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        titleText = findViewById(R.id.titleText);
        scoreText = findViewById(R.id.scoreText);
        modeGroup = findViewById(R.id.modeGroup);
        humanMode = findViewById(R.id.humanMode);
        computerMode = findViewById(R.id.computerMode);
        resetButton = findViewById(R.id.resetButton);

        buttons[0] = findViewById(R.id.button1);
        buttons[1] = findViewById(R.id.button2);
        buttons[2] = findViewById(R.id.button3);
        buttons[3] = findViewById(R.id.button4);
        buttons[4] = findViewById(R.id.button5);
        buttons[5] = findViewById(R.id.button6);
        buttons[6] = findViewById(R.id.button7);
        buttons[7] = findViewById(R.id.button8);
        buttons[8] = findViewById(R.id.button9);

        for (Button button : buttons) {
            button.setOnClickListener(this);
        }
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetGame();
            }
        });

        modeGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                vsComputer = (checkedId == R.id.computerMode);
                resetGame();
            }
        });

        updateScore();
        resetGame();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.button1) makeMove(0, 0);
        else if (id == R.id.button2) makeMove(0, 1);
        else if (id == R.id.button3) makeMove(0, 2);
        else if (id == R.id.button4) makeMove(1, 0);
        else if (id == R.id.button5) makeMove(1, 1);
        else if (id == R.id.button6) makeMove(1, 2);
        else if (id == R.id.button7) makeMove(2, 0);
        else if (id == R.id.button8) makeMove(2, 1);
        else if (id == R.id.button9) makeMove(2, 2);
    }

    private void makeMove(int row, int col) {
        if (board[row][col] != ' ') return;
        board[row][col] = playerX ? 'X' : 'O';
        buttons[row * 3 + col].setText(String.valueOf(board[row][col]));
        int winner = checkWinner();
        if (winner != 0) {
            if (winner == 10) {
                statusText.setText(vsComputer ? "Computer wins!" : "Player O wins!");
                oWins++;
            } else {
                statusText.setText(vsComputer ? "You win!" : "Player X wins!");
                xWins++;
            }
            updateScore();
            disableButtons();
        } else if (isDraw()) {
            statusText.setText("It's a draw!");
            draws++;
            updateScore();
            disableButtons();
        } else {
            playerX = !playerX;
            statusText.setText((playerX ? "Player X" : (vsComputer ? "Computer" : "Player O")) + "'s turn");
            if (vsComputer && !playerX) {
                // Computer's turn
                new android.os.Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        makeComputerMove();
                    }
                }, 500);
            }
        }
    }

    private void makeComputerMove() {
        int[] bestMove = getBestMove();
        makeMove(bestMove[0], bestMove[1]);
    }

    private int[] getBestMove() {
        int bestScore = Integer.MIN_VALUE;
        int[] move = new int[2];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == ' ') {
                    board[i][j] = 'O';
                    int score = minimax(board, 0, false);
                    board[i][j] = ' ';
                    if (score > bestScore) {
                        bestScore = score;
                        move[0] = i;
                        move[1] = j;
                    }
                }
            }
        }
        return move;
    }

    private int minimax(char[][] board, int depth, boolean isMaximizing) {
        int result = checkWinner();
        if (result != 0) return result;
        if (isDraw()) return 0;
        if (isMaximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == ' ') {
                        board[i][j] = 'O';
                        int score = minimax(board, depth + 1, false);
                        board[i][j] = ' ';
                        bestScore = Math.max(score, bestScore);
                    }
                }
            }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == ' ') {
                        board[i][j] = 'X';
                        int score = minimax(board, depth + 1, true);
                        board[i][j] = ' ';
                        bestScore = Math.min(score, bestScore);
                    }
                }
            }
            return bestScore;
        }
    }

    private int checkWinner() {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == board[i][1] && board[i][1] == board[i][2] && board[i][0] != ' ') {
                return board[i][0] == 'O' ? 10 : -10;
            }
        }
        for (int j = 0; j < 3; j++) {
            if (board[0][j] == board[1][j] && board[1][j] == board[2][j] && board[0][j] != ' ') {
                return board[0][j] == 'O' ? 10 : -10;
            }
        }
        if (board[0][0] == board[1][1] && board[1][1] == board[2][2] && board[0][0] != ' ') {
            return board[0][0] == 'O' ? 10 : -10;
        }
        if (board[0][2] == board[1][1] && board[1][1] == board[2][0] && board[0][2] != ' ') {
            return board[0][2] == 'O' ? 10 : -10;
        }
        return 0;
    }

    private void resetGame() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = ' ';
            }
        }
        for (Button button : buttons) {
            button.setText("");
            button.setEnabled(true);
        }
        playerX = true;
        statusText.setText("Player X's turn");
    }

    private boolean isDraw() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == ' ') return false;
            }
        }
        return true;
    }

    private void disableButtons() {
        for (Button button : buttons) {
            button.setEnabled(false);
        }
    }

    private void updateScore() {
        scoreText.setText(String.format(getString(R.string.score), xWins, oWins, draws));
    }
}