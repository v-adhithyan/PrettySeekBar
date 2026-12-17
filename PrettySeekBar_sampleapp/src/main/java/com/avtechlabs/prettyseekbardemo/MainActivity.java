package com.avtechlabs.prettyseekbardemo;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.avtechlabs.prettyseekbar.PrettySeekBar;


import java.util.Locale;

public class MainActivity extends AppCompatActivity implements PrettySeekBar.OnPrettySeekBarChangeListener {
    private MediaPlayer player;
    private PrettySeekBar dial;
    private ImageButton playback;
    private TextView elapsed;
    private int durationMs, displayedSeconds = -1;
    private boolean resumeAfterSeek;

    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            int position = player.getCurrentPosition();
            dial.setProgressFraction(position / (float) durationMs);
            showTime(position);
            if (player.isPlaying()) dial.postDelayed(this, 50);
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar));
        playback = findViewById(R.id.playback);
        elapsed = findViewById(R.id.textViewDuration);
        dial = findViewById(R.id.prettySeekBar);
        player = MediaPlayer.create(this, R.raw.gangnam);
        durationMs = player.getDuration();
        dial.setMaxProgress(Math.round(durationMs / 1000f));
        dial.setOnPrettySeekBarChangeListener(this);
        playback.setOnClickListener(v -> setPlaying(!player.isPlaying()));
        player.setOnCompletionListener(mp -> {
            setPlaying(false);
            dial.setProgressFraction(1f);
            showTime(durationMs);
        });
    }

    private void setPlaying(boolean playing) {
        dial.removeCallbacks(refresh);
        if (playing) {
            player.start();
            dial.post(refresh);
        } else if (player.isPlaying()) {
            player.pause();
        }
        playback.setImageResource(playing ? R.drawable.ic_pause : R.drawable.ic_play);
        playback.setContentDescription(getString(playing ? R.string.pause : R.string.play));
    }

    private void showTime(int millis) {
        int seconds = millis / 1000;
        if (seconds == displayedSeconds) return;
        displayedSeconds = seconds;
        elapsed.setText(String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60));
    }

    @Override public void onStartTrackingTouch(PrettySeekBar bar) {
        resumeAfterSeek = player.isPlaying();
        setPlaying(false);
    }

    @Override public void onProgressChanged(PrettySeekBar bar, int seconds, boolean touched) {
        showTime(Math.round(bar.getProgressFraction() * durationMs));
    }

    @Override public void onStopTrackingTouch(PrettySeekBar bar) {
        int position = Math.round(bar.getProgressFraction() * durationMs);
        player.seekTo(position);
        showTime(position);
        if (resumeAfterSeek) setPlaying(true);
    }

    @Override protected void onStop() {
        resumeAfterSeek = false;
        setPlaying(false);
        super.onStop();
    }

    @Override protected void onDestroy() {
        dial.removeCallbacks(refresh);
        player.release();
        super.onDestroy();
    }
}
