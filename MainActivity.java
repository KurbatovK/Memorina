package com.example.memorycanvas;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TilesView view;
    private TextView status;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        view = findViewById(R.id.view);
        status = findViewById(R.id.status);
        view.setProgressListener(this::showProgress);
        Bundle game = state == null ? null : state.getBundle("game");
        if (game == null) {
            view.newGame();
        } else {
            view.restoreGame(game);
        }
        findViewById(R.id.restart).setOnClickListener(button -> view.newGame());
    }

    private void showProgress(int pairs) {
        status.setText(pairs == TilesView.PAIRS
                ? "Вы выиграли! Все пары найдены."
                : "Найдено пар: " + pairs + " из " + TilesView.PAIRS);
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBundle("game", view.saveGame());
    }
}
