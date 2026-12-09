package com.example.memorycanvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TilesView extends View {
    static final int PAIRS = 4;
    private static final int CARD_COUNT = PAIRS * 2;
    private static final long FLIP_DELAY = 1200;
    private static final String[] PICTURES = {"🍎", "🍐", "🍒", "🍋"};

    interface ProgressListener {
        void onProgress(int pairs);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF[] cells = new RectF[CARD_COUNT];
    private final boolean[] matched = new boolean[CARD_COUNT];
    private final Runnable finishTurn = this::finishTurn;
    private int[] deck;
    private int first = -1;
    private int second = -1;
    private int pairsFound;
    private ProgressListener progressListener;

    public TilesView(Context context, AttributeSet attrs) {
        super(context, attrs);
        for (int position = 0; position < cells.length; position++) {
            cells[position] = new RectF();
        }
    }

    void setProgressListener(ProgressListener listener) {
        progressListener = listener;
    }

    public void newGame() {
        removeCallbacks(finishTurn);
        List<Integer> shuffled = new ArrayList<>();
        for (int picture = 0; picture < PAIRS; picture++) {
            shuffled.add(picture);
            shuffled.add(picture);
        }
        int[] nextDeck = new int[CARD_COUNT];
        do {
            Collections.shuffle(shuffled);
            for (int position = 0; position < CARD_COUNT; position++) {
                nextDeck[position] = shuffled.get(position);
            }
        } while (Arrays.equals(deck, nextDeck));
        deck = nextDeck;
        Arrays.fill(matched, false);
        first = -1;
        second = -1;
        pairsFound = 0;
        updateProgress();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        int columns = width > height ? 4 : 2;
        int rows = CARD_COUNT / columns;
        float gap = 10 * getResources().getDisplayMetrics().density;
        float size = Math.max(0, Math.min((width - gap * (columns - 1)) / columns,
                (height - gap * (rows - 1)) / rows));
        float left = (width - columns * size - (columns - 1) * gap) / 2;
        float top = (height - rows * size - (rows - 1) * gap) / 2;
        for (int position = 0; position < cells.length; position++) {
            float x = left + position % columns * (size + gap);
            float y = top + position / columns * (size + gap);
            cells[position].set(x, y, x + size, y + size);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (deck == null) {
            return;
        }
        for (int position = 0; position < cells.length; position++) {
            if (matched[position]) {
                continue;
            }
            RectF cell = cells[position];
            boolean open = position == first || position == second;
            float radius = cell.width() * 0.13f;
            paint.setColor(open ? 0xFFE0EFE8 : 0xFF285B4D);
            canvas.drawRoundRect(cell, radius, radius, paint);
            if (open) {
                paint.setColor(Color.BLACK);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(cell.width() * 0.55f);
                float baseline = cell.centerY() - (paint.ascent() + paint.descent()) / 2;
                canvas.drawText(PICTURES[deck[position]], cell.centerX(), baseline, paint);
            } else {
                paint.setColor(0xFFA8CAB9);
                canvas.drawCircle(cell.centerX(), cell.centerY(), cell.width() * 0.14f, paint);
                paint.setColor(0xFF285B4D);
                canvas.drawCircle(cell.centerX(), cell.centerY(), cell.width() * 0.09f, paint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_UP && deck != null && second == -1) {
            for (int position = 0; position < cells.length; position++) {
                if (position != first && !matched[position]
                        && cells[position].contains(event.getX(), event.getY())) {
                    performClick();
                    if (first == -1) {
                        first = position;
                    } else {
                        second = position;
                        postDelayed(finishTurn, FLIP_DELAY);
                    }
                    invalidate();
                    break;
                }
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void finishTurn() {
        if (deck[first] == deck[second]) {
            matched[first] = true;
            matched[second] = true;
            pairsFound++;
        }
        first = -1;
        second = -1;
        updateProgress();
    }

    private void updateProgress() {
        progressListener.onProgress(pairsFound);
        invalidate();
    }

    Bundle saveGame() {
        Bundle state = new Bundle();
        state.putIntArray("deck", deck.clone());
        state.putBooleanArray("matched", matched.clone());
        state.putInt("first", first);
        state.putInt("second", second);
        state.putInt("pairs", pairsFound);
        return state;
    }

    void restoreGame(Bundle state) {
        deck = state.getIntArray("deck");
        System.arraycopy(state.getBooleanArray("matched"), 0, matched, 0, CARD_COUNT);
        first = state.getInt("first");
        second = state.getInt("second");
        pairsFound = state.getInt("pairs");
        if (second != -1) {
            postDelayed(finishTurn, FLIP_DELAY);
        }
        updateProgress();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(finishTurn);
        super.onDetachedFromWindow();
    }
}
