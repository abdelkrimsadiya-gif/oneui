package com.example;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class TicTacToeActivity extends AppCompatActivity {

    private Button[] buttons = new Button[9];
    private String[] board = new String[9];
    private boolean isXTurn = true;
    private boolean isAiMode = true;
    private boolean isGameOver = false;

    private int scoreX = 0;
    private int scoreO = 0;
    private int scoreDraws = 0;

    private TextView tvScoreX, tvScoreO, tvScoreDraws, tvGameStatus, tvLabelO;
    private Button btnModeToggle;
    private final Handler aiHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tic_tac_toe);

        ImageView btnBack = findViewById(R.id.btnBackTicTacToe);
        btnBack.setOnClickListener(v -> finish());

        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvScoreDraws = findViewById(R.id.tvScoreDraws);
        tvGameStatus = findViewById(R.id.tvGameStatus);
        tvLabelO = findViewById(R.id.tvLabelO);
        btnModeToggle = findViewById(R.id.btnModeToggle);

        int[] ids = {
            R.id.btnCell0, R.id.btnCell1, R.id.btnCell2,
            R.id.btnCell3, R.id.btnCell4, R.id.btnCell5,
            R.id.btnCell6, R.id.btnCell7, R.id.btnCell8
        };

        for (int i = 0; i < 9; i++) {
            final int index = i;
            buttons[i] = findViewById(ids[i]);
            buttons[i].setOnClickListener(v -> onCellClicked(index));
        }

        findViewById(R.id.btnRestartGame).setOnClickListener(v -> resetRound());
        findViewById(R.id.btnResetScores).setOnClickListener(v -> {
            scoreX = 0;
            scoreO = 0;
            scoreDraws = 0;
            updateScoreboard();
            resetRound();
            Toast.makeText(this, "Scores reset", Toast.LENGTH_SHORT).show();
        });

        btnModeToggle.setOnClickListener(v -> {
            isAiMode = !isAiMode;
            btnModeToggle.setText(isAiMode ? "vs AI" : "2 Players");
            tvLabelO.setText(isAiMode ? "AI (O)" : "Player O");
            resetRound();
        });

        resetRound();
    }

    private void resetRound() {
        isGameOver = false;
        isXTurn = true;
        for (int i = 0; i < 9; i++) {
            board[i] = "";
            buttons[i].setText("");
            buttons[i].setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#334155")));
        }
        tvGameStatus.setText("Player X's Turn");
        tvGameStatus.setTextColor(Color.parseColor("#38BDF8"));
    }

    private void updateScoreboard() {
        tvScoreX.setText(String.valueOf(scoreX));
        tvScoreO.setText(String.valueOf(scoreO));
        tvScoreDraws.setText(String.valueOf(scoreDraws));
    }

    private void onCellClicked(int index) {
        if (isGameOver || !board[index].isEmpty()) return;

        if (isXTurn) {
            makeMove(index, "X", Color.parseColor("#38BDF8"));
            if (checkGameState("X")) return;

            isXTurn = false;
            if (isAiMode) {
                tvGameStatus.setText("AI is thinking...");
                tvGameStatus.setTextColor(Color.parseColor("#F43F5E"));
                aiHandler.postDelayed(this::makeAiMove, 450);
            } else {
                tvGameStatus.setText("Player O's Turn");
                tvGameStatus.setTextColor(Color.parseColor("#F43F5E"));
            }
        } else if (!isAiMode) {
            makeMove(index, "O", Color.parseColor("#F43F5E"));
            if (checkGameState("O")) return;

            isXTurn = true;
            tvGameStatus.setText("Player X's Turn");
            tvGameStatus.setTextColor(Color.parseColor("#38BDF8"));
        }
    }

    private void makeMove(int index, String symbol, int color) {
        board[index] = symbol;
        buttons[index].setText(symbol);
        buttons[index].setTextColor(color);
    }

    private void makeAiMove() {
        if (isGameOver) return;

        int bestMove = findBestMove();
        makeMove(bestMove, "O", Color.parseColor("#F43F5E"));
        if (checkGameState("O")) return;

        isXTurn = true;
        tvGameStatus.setText("Player X's Turn");
        tvGameStatus.setTextColor(Color.parseColor("#38BDF8"));
    }

    private int findBestMove() {
        // 1. Can AI win?
        for (int i = 0; i < 9; i++) {
            if (board[i].isEmpty()) {
                board[i] = "O";
                if (checkWinnerForSim("O")) {
                    board[i] = "";
                    return i;
                }
                board[i] = "";
            }
        }
        // 2. Can Player X win? Block it!
        for (int i = 0; i < 9; i++) {
            if (board[i].isEmpty()) {
                board[i] = "X";
                if (checkWinnerForSim("X")) {
                    board[i] = "";
                    return i;
                }
                board[i] = "";
            }
        }
        // 3. Take center
        if (board[4].isEmpty()) return 4;
        // 4. Take corners
        int[] corners = {0, 2, 6, 8};
        for (int c : corners) {
            if (board[c].isEmpty()) return c;
        }
        // 5. Take any open cell
        for (int i = 0; i < 9; i++) {
            if (board[i].isEmpty()) return i;
        }
        return 0;
    }

    private boolean checkWinnerForSim(String p) {
        int[][] wins = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
        };
        for (int[] w : wins) {
            if (board[w[0]].equals(p) && board[w[1]].equals(p) && board[w[2]].equals(p)) {
                return true;
            }
        }
        return false;
    }

    private boolean checkGameState(String p) {
        int[][] wins = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
        };

        for (int[] w : wins) {
            if (board[w[0]].equals(p) && board[w[1]].equals(p) && board[w[2]].equals(p)) {
                isGameOver = true;
                highlightWinningCells(w);
                if (p.equals("X")) {
                    scoreX++;
                    tvGameStatus.setText("🎉 Player X Wins!");
                    tvGameStatus.setTextColor(Color.parseColor("#34A853"));
                } else {
                    scoreO++;
                    tvGameStatus.setText(isAiMode ? "🤖 AI Wins!" : "🎉 Player O Wins!");
                    tvGameStatus.setTextColor(Color.parseColor("#F43F5E"));
                }
                updateScoreboard();
                return true;
            }
        }

        boolean isFull = true;
        for (int i = 0; i < 9; i++) {
            if (board[i].isEmpty()) {
                isFull = false;
                break;
            }
        }

        if (isFull) {
            isGameOver = true;
            scoreDraws++;
            tvGameStatus.setText("🤝 Game is a Draw!");
            tvGameStatus.setTextColor(Color.parseColor("#FBBC04"));
            updateScoreboard();
            return true;
        }

        return false;
    }

    private void highlightWinningCells(int[] w) {
        for (int index : w) {
            buttons[index].setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#15803D")));
        }
    }
}
