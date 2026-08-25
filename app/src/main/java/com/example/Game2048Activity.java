package com.example;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game2048Activity extends AppCompatActivity {

    private int[][] board = new int[4][4];
    private TextView[][] cellViews = new TextView[4][4];
    private int score = 0;
    private int bestScore = 0;
    private boolean isGameOver = false;

    private TextView tvScore, tvBestScore, tvMessage;
    private SharedPreferences prefs;
    private GestureDetector gestureDetector;
    private Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_2048);

        prefs = getSharedPreferences("game_2048_prefs", Context.MODE_PRIVATE);
        bestScore = prefs.getInt("best_score", 0);

        ImageView btnBack = findViewById(R.id.btnBack2048);
        btnBack.setOnClickListener(v -> finish());

        tvScore = findViewById(R.id.tvScore2048);
        tvBestScore = findViewById(R.id.tvBestScore2048);
        tvMessage = findViewById(R.id.tvGameMessage);
        tvBestScore.setText(String.valueOf(bestScore));

        GridLayout gridLayout = findViewById(R.id.grid2048);
        initGrid(gridLayout);

        findViewById(R.id.btnNewGame2048).setOnClickListener(v -> startNewGame());

        findViewById(R.id.btnUp).setOnClickListener(v -> move(Direction.UP));
        findViewById(R.id.btnDown).setOnClickListener(v -> move(Direction.DOWN));
        findViewById(R.id.btnLeft).setOnClickListener(v -> move(Direction.LEFT));
        findViewById(R.id.btnRight).setOnClickListener(v -> move(Direction.RIGHT));

        gestureDetector = new GestureDetector(this, new SwipeListener());
        findViewById(R.id.cardGameBoard).setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

        startNewGame();
    }

    private void initGrid(GridLayout grid) {
        grid.removeAllViews();
        int cellSizeDp = 68;
        int density = (int) getResources().getDisplayMetrics().density;
        int cellSizePx = cellSizeDp * density;
        int marginPx = 4 * density;

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                TextView tv = new TextView(this);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = cellSizePx;
                params.height = cellSizePx;
                params.setMargins(marginPx, marginPx, marginPx, marginPx);
                tv.setLayoutParams(params);
                tv.setGravity(Gravity.CENTER);
                tv.setTextSize(20);
                tv.setTypeface(null, Typeface.BOLD);
                cellViews[r][c] = tv;
                grid.addView(tv);
            }
        }
    }

    private void startNewGame() {
        score = 0;
        isGameOver = false;
        tvScore.setText("0");
        tvMessage.setText("Join the tiles, get to 2048!");
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                board[r][c] = 0;
            }
        }
        spawnTile();
        spawnTile();
        updateUI();
    }

    private void spawnTile() {
        List<int[]> empty = new ArrayList<>();
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 0) empty.add(new int[]{r, c});
            }
        }
        if (!empty.isEmpty()) {
            int[] spot = empty.get(random.nextInt(empty.size()));
            board[spot[0]][spot[1]] = (random.nextDouble() < 0.9) ? 2 : 4;
        }
    }

    private enum Direction { UP, DOWN, LEFT, RIGHT }

    private void move(Direction dir) {
        if (isGameOver) return;
        boolean moved = false;

        switch (dir) {
            case LEFT: moved = slideLeft(); break;
            case RIGHT: rotateBoard(2); moved = slideLeft(); rotateBoard(2); break;
            case UP: rotateBoard(3); moved = slideLeft(); rotateBoard(1); break;
            case DOWN: rotateBoard(1); moved = slideLeft(); rotateBoard(3); break;
        }

        if (moved) {
            spawnTile();
            updateUI();
            checkGameState();
        }
    }

    private boolean slideLeft() {
        boolean changed = false;
        for (int r = 0; r < 4; r++) {
            int[] row = new int[4];
            int idx = 0;
            for (int c = 0; c < 4; c++) {
                if (board[r][c] != 0) {
                    row[idx++] = board[r][c];
                }
            }

            for (int i = 0; i < 3; i++) {
                if (row[i] != 0 && row[i] == row[i + 1]) {
                    row[i] *= 2;
                    score += row[i];
                    row[i + 1] = 0;
                    i++;
                }
            }

            int[] finalRow = new int[4];
            int finalIdx = 0;
            for (int i = 0; i < 4; i++) {
                if (row[i] != 0) {
                    finalRow[finalIdx++] = row[i];
                }
            }

            for (int c = 0; c < 4; c++) {
                if (board[r][c] != finalRow[c]) {
                    changed = true;
                    board[r][c] = finalRow[c];
                }
            }
        }
        return changed;
    }

    private void rotateBoard(int times) {
        for (int t = 0; t < times; t++) {
            int[][] temp = new int[4][4];
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    temp[c][3 - r] = board[r][c];
                }
            }
            board = temp;
        }
    }

    private void updateUI() {
        tvScore.setText(String.valueOf(score));
        if (score > bestScore) {
            bestScore = score;
            tvBestScore.setText(String.valueOf(bestScore));
            prefs.edit().putInt("best_score", bestScore).apply();
        }

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                int val = board[r][c];
                TextView tv = cellViews[r][c];
                if (val == 0) {
                    tv.setText("");
                    tv.setBackgroundColor(Color.parseColor("#CDC1B4"));
                } else {
                    tv.setText(String.valueOf(val));
                    tv.setTextColor(val <= 4 ? Color.parseColor("#776E65") : Color.parseColor("#F9F6F2"));
                    tv.setBackgroundColor(getTileColor(val));
                }
            }
        }
    }

    private int getTileColor(int val) {
        switch (val) {
            case 2: return Color.parseColor("#EEE4DA");
            case 4: return Color.parseColor("#EDE0C8");
            case 8: return Color.parseColor("#F2B179");
            case 16: return Color.parseColor("#F59563");
            case 32: return Color.parseColor("#F67C5F");
            case 64: return Color.parseColor("#F65E3B");
            case 128: return Color.parseColor("#EDCF72");
            case 256: return Color.parseColor("#EDCC61");
            case 512: return Color.parseColor("#EDC850");
            case 1024: return Color.parseColor("#EDC53F");
            case 2048: return Color.parseColor("#EDC22E");
            default: return Color.parseColor("#3C3A32");
        }
    }

    private void checkGameState() {
        boolean has2048 = false;
        boolean hasMoves = false;

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 2048) has2048 = true;
                if (board[r][c] == 0) hasMoves = true;
                if (r < 3 && board[r][c] == board[r + 1][c]) hasMoves = true;
                if (c < 3 && board[r][c] == board[r][c + 1]) hasMoves = true;
            }
        }

        if (has2048) {
            tvMessage.setText("🎉 You reached 2048! Incredible!");
            Toast.makeText(this, "🎉 2048 Reached!", Toast.LENGTH_LONG).show();
        } else if (!hasMoves) {
            isGameOver = true;
            tvMessage.setText("Game Over! No more moves.");
            Toast.makeText(this, "Game Over! Tap New Game to retry.", Toast.LENGTH_SHORT).show();
        }
    }

    private class SwipeListener extends GestureDetector.SimpleOnGestureListener {
        private static final int SWIPE_THRESHOLD = 50;
        private static final int SWIPE_VELOCITY_THRESHOLD = 50;

        @Override
        public boolean onDown(MotionEvent e) { return true; }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            if (e1 == null || e2 == null) return false;
            float diffY = e2.getY() - e1.getY();
            float diffX = e2.getX() - e1.getX();
            if (Math.abs(diffX) > Math.abs(diffY)) {
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) move(Direction.RIGHT);
                    else move(Direction.LEFT);
                    return true;
                }
            } else {
                if (Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffY > 0) move(Direction.DOWN);
                    else move(Direction.UP);
                    return true;
                }
            }
            return false;
        }
    }
}
