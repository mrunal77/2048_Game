package com.game2048;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    private static final int GRID_SIZE = 4;
    private final int[][] grid = new int[GRID_SIZE][GRID_SIZE];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF tileRect = new RectF();
    private final RectF boardRect = new RectF();
    private final Random random = new Random();
    
    private float startX, startY;
    private static final float SWIPE_THRESHOLD = 100;
    private boolean gameOver = false;

    public GameView(Context context) {
        super(context);
        init();
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        restart();
    }

    private void restart() {
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                grid[r][c] = 0;
            }
        }
        gameOver = false;
        spawnTile();
        spawnTile();
        invalidate();
    }

    private void spawnTile() {
        List<int[]> emptyTiles = new ArrayList<>();
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                if (grid[r][c] == 0) emptyTiles.add(new int[]{r, c});
            }
        }
        if (!emptyTiles.isEmpty()) {
            int[] pos = emptyTiles.get(random.nextInt(emptyTiles.size()));
            grid[pos[0]][pos[1]] = random.nextInt(10) == 0 ? 4 : 2;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#FAF8EF")); // Light background

        float width = getWidth();
        float height = getHeight();
        float padding = 30;
        float boardSize = Math.min(width, height) - padding * 2;
        float tileSize = (boardSize - padding * (GRID_SIZE + 1)) / GRID_SIZE;

        float offsetX = (width - boardSize) / 2;
        float offsetY = (height - boardSize) / 2;

        // Draw board background
        paint.setColor(Color.parseColor("#BBADA0"));
        boardRect.set(offsetX, offsetY, offsetX + boardSize, offsetY + boardSize);
        canvas.drawRoundRect(boardRect, 20, 20, paint);

        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                float left = offsetX + padding + c * (tileSize + padding);
                float top = offsetY + padding + r * (tileSize + padding);
                drawTile(canvas, grid[r][c], left, top, tileSize);
            }
        }

        if (gameOver) {
            paint.setColor(Color.argb(150, 255, 255, 255));
            canvas.drawRect(0, 0, width, height, paint);
            paint.setColor(Color.parseColor("#776E65"));
            paint.setTextSize(100);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Game Over!", width / 2, height / 2, paint);
            paint.setTextSize(50);
            canvas.drawText("Tap to Restart", width / 2, height / 2 + 100, paint);
        }
    }

    private void drawTile(Canvas canvas, int value, float left, float top, float size) {
        paint.setColor(getTileColor(value));
        tileRect.set(left, top, left + size, top + size);
        canvas.drawRoundRect(tileRect, 15, 15, paint);

        if (value != 0) {
            paint.setColor(value > 4 ? Color.WHITE : Color.parseColor("#776E65"));
            paint.setFakeBoldText(true);
            paint.setTextSize(size / 2.5f);
            paint.setTextAlign(Paint.Align.CENTER);
            String text = String.valueOf(value);
            
            Paint.FontMetrics fm = paint.getFontMetrics();
            float textY = top + size / 2 - (fm.ascent + fm.descent) / 2;
            canvas.drawText(text, left + size / 2, textY, paint);
        }
    }

    private int getTileColor(int value) {
        switch (value) {
            case 2:    return Color.parseColor("#EEE4DA");
            case 4:    return Color.parseColor("#EDE0C8");
            case 8:    return Color.parseColor("#F2B179");
            case 16:   return Color.parseColor("#F59563");
            case 32:   return Color.parseColor("#F67C5F");
            case 64:   return Color.parseColor("#F65E3B");
            case 128:  return Color.parseColor("#EDCF72");
            case 256:  return Color.parseColor("#EDCC61");
            case 512:  return Color.parseColor("#EDC850");
            case 1024: return Color.parseColor("#EDC53F");
            case 2048: return Color.parseColor("#EDC22E");
            default:   return Color.parseColor("#CDC1B4");
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameOver) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                restart();
            }
            return true;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX = event.getX();
                startY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
                float endX = event.getX();
                float endY = event.getY();
                handleSwipe(startX, startY, endX, endY);
                performClick();
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void handleSwipe(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        boolean moved = false;

        if (Math.abs(dx) > Math.abs(dy)) {
            if (Math.abs(dx) > SWIPE_THRESHOLD) {
                if (dx > 0) moved = moveRight();
                else moved = moveLeft();
            }
        } else {
            if (Math.abs(dy) > SWIPE_THRESHOLD) {
                if (dy > 0) moved = moveDown();
                else moved = moveUp();
            }
        }

        if (moved) {
            spawnTile();
            if (isGameOver()) {
                gameOver = true;
            }
            invalidate();
        }
    }

    private boolean isGameOver() {
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                if (grid[r][c] == 0) return false;
                if (r < GRID_SIZE - 1 && grid[r][c] == grid[r + 1][c]) return false;
                if (c < GRID_SIZE - 1 && grid[r][c] == grid[r][c + 1]) return false;
            }
        }
        return true;
    }

    private boolean moveLeft() {
        boolean totalMoved = false;
        for (int r = 0; r < GRID_SIZE; r++) {
            int[] newRow = new int[GRID_SIZE];
            int target = 0;
            boolean merged = false;
            for (int c = 0; c < GRID_SIZE; c++) {
                if (grid[r][c] != 0) {
                    if (target > 0 && newRow[target - 1] == grid[r][c] && !merged) {
                        newRow[target - 1] *= 2;
                        merged = true;
                        totalMoved = true;
                    } else {
                        newRow[target] = grid[r][c];
                        if (target != c) totalMoved = true;
                        target++;
                        merged = false;
                    }
                }
            }
            for (int c = 0; c < GRID_SIZE; c++) grid[r][c] = newRow[c];
        }
        return totalMoved;
    }

    private boolean moveRight() {
        boolean totalMoved = false;
        for (int r = 0; r < GRID_SIZE; r++) {
            int[] newRow = new int[GRID_SIZE];
            int target = 0;
            boolean merged = false;
            for (int c = GRID_SIZE - 1; c >= 0; c--) {
                if (grid[r][c] != 0) {
                    if (target > 0 && newRow[GRID_SIZE - target] == grid[r][c] && !merged) {
                        newRow[GRID_SIZE - target] *= 2;
                        merged = true;
                        totalMoved = true;
                    } else {
                        newRow[GRID_SIZE - 1 - target] = grid[r][c];
                        if (GRID_SIZE - 1 - target != c) totalMoved = true;
                        target++;
                        merged = false;
                    }
                }
            }
            for (int c = 0; c < GRID_SIZE; c++) grid[r][c] = newRow[c];
        }
        return totalMoved;
    }

    private boolean moveUp() {
        boolean totalMoved = false;
        for (int c = 0; c < GRID_SIZE; c++) {
            int[] newCol = new int[GRID_SIZE];
            int target = 0;
            boolean merged = false;
            for (int r = 0; r < GRID_SIZE; r++) {
                if (grid[r][c] != 0) {
                    if (target > 0 && newCol[target - 1] == grid[r][c] && !merged) {
                        newCol[target - 1] *= 2;
                        merged = true;
                        totalMoved = true;
                    } else {
                        newCol[target] = grid[r][c];
                        if (target != r) totalMoved = true;
                        target++;
                        merged = false;
                    }
                }
            }
            for (int r = 0; r < GRID_SIZE; r++) grid[r][c] = newCol[r];
        }
        return totalMoved;
    }

    private boolean moveDown() {
        boolean totalMoved = false;
        for (int c = 0; c < GRID_SIZE; c++) {
            int[] newCol = new int[GRID_SIZE];
            int target = 0;
            boolean merged = false;
            for (int r = GRID_SIZE - 1; r >= 0; r--) {
                if (grid[r][c] != 0) {
                    if (target > 0 && newCol[GRID_SIZE - target] == grid[r][c] && !merged) {
                        newCol[GRID_SIZE - target] *= 2;
                        merged = true;
                        totalMoved = true;
                    } else {
                        newCol[GRID_SIZE - 1 - target] = grid[r][c];
                        if (GRID_SIZE - 1 - target != r) totalMoved = true;
                        target++;
                        merged = false;
                    }
                }
            }
            for (int r = 0; r < GRID_SIZE; r++) grid[r][c] = newCol[r];
        }
        return totalMoved;
    }
}
