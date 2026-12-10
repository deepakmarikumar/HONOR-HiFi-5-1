package com.honor.hifiplayer;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(9, 13, 22);
    private final int panel = Color.rgb(20, 28, 43);
    private final int accent = Color.rgb(70, 215, 199);
    private final ArrayList<Uri> tracks = new ArrayList<>();
    private final ArrayList<String> names = new ArrayList<>();
    private MediaPlayer player;
    private TextView trackTitle, status, playButton, trackCount;
    private SeekBar seekBar;
    private int current = -1;
    private boolean prepared = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(20, 12, 20, 12);
        return l;
    }

    private void buildScreen() {
        LinearLayout root = column();
        root.setBackgroundColor(bg);
        root.setPadding(22, 28, 22, 18);

        TextView brand = text("HONOR  •  HiFi 5.1", 24, Color.WHITE, true);
        root.addView(brand);
        TextView sub = text("YOUR PERSONAL MUSIC SYSTEM", 11, accent, true);
        sub.setPadding(0, 5, 0, 20);
        root.addView(sub);

        LinearLayout info = column();
        info.setBackgroundColor(panel);
        TextView welcome = text("LISTEN IN DETAIL", 13, accent, true);
        info.addView(welcome);
        TextView description = text("A simple local music player for your MediaPad T3. Choose audio files stored on your tablet or USB drive.", 14, Color.LTGRAY, false);
        description.setPadding(0, 9, 0, 4);
        info.addView(description);
        root.addView(info);

        Button add = new Button(this);
        add.setText("＋  ADD MUSIC");
        add.setTextColor(Color.BLACK);
        add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(-1, -2);
        addParams.setMargins(0, 18, 0, 12);
        root.addView(add, addParams);
        add.setOnClickListener(v -> chooseMusic());

        trackCount = text("YOUR LIBRARY  •  0 TRACKS", 12, accent, true);
        trackCount.setPadding(2, 12, 0, 8);
        root.addView(trackCount);

        LinearLayout playerCard = column();
        playerCard.setBackgroundColor(panel);
        playerCard.setPadding(18, 18, 18, 18);
        TextView now = text("NOW PLAYING", 11, accent, true);
        playerCard.addView(now);
        trackTitle = text("Select a song to begin", 18, Color.WHITE, true);
        trackTitle.setPadding(0, 12, 0, 6);
        playerCard.addView(trackTitle);
        status = text("No audio selected", 12, Color.LTGRAY, false);
        playerCard.addView(status);

        seekBar = new SeekBar(this);
        seekBar.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
        seekBar.setThumbTintList(android.content.res.ColorStateList.valueOf(accent));
        playerCard.addView(seekBar);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (user && player != null && prepared) player.seekTo(p);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        Button previous = controlButton("PREVIOUS");
        playButton = text("▶", 28, accent, true);
        playButton.setGravity(Gravity.CENTER);
        playButton.setPadding(26, 12, 26, 12);
        Button next = controlButton("NEXT");
        controls.addView(previous);
        controls.addView(playButton);
        controls.addView(next);
        playerCard.addView(controls);
        previous.setOnClickListener(v -> playIndex(current - 1));
        next.setOnClickListener(v -> playIndex(current + 1));
        playButton.setOnClickListener(v -> togglePlayback());
        root.addView(playerCard);

        TextView footer = text("AUDIO OUTPUT: DEVICE DEFAULT  •  5.1 DAC: NOT CONNECTED", 10, Color.GRAY, true);
        footer.setPadding(2, 18, 2, 0);
        root.addView(footer);

        setContentView(root);
    }

    private Button controlButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(10);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(39, 51, 70)));
        return b;
    }

    private void chooseMusic() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, 41);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 41 || result != RESULT_OK || data == null) return;
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount(); i++) addTrack(data.getClipData().getItemAt(i).getUri());
        } else if (data.getData() != null) addTrack(data.getData());
        trackCount.setText("YOUR LIBRARY  •  " + tracks.size() + " TRACKS");
        if (current < 0 && !tracks.isEmpty()) playIndex(0);
    }

    private void addTrack(Uri uri) {
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {}
        if (tracks.contains(uri)) return;
        tracks.add(uri);
        String name = uri.getLastPathSegment();
        if (name == null) name = "Audio track " + tracks.size();
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        names.add(name);
    }

    private void playIndex(int index) {
        if (tracks.isEmpty()) {
            Toast.makeText(this, "Add music first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (index < 0) index = tracks.size() - 1;
        if (index >= tracks.size()) index = 0;
        current = index;
        releasePlayer();
        trackTitle.setText(names.get(current));
        status.setText("Preparing audio…");
        playButton.setText("Ⅱ");
        try {
            player = new MediaPlayer();
            player.setDataSource(this, tracks.get(current));
            player.setOnPreparedListener(mp -> {
                prepared = true;
                status.setText("Playing • Android audio output");
                seekBar.setMax(mp.getDuration());
                mp.start();
                playButton.setText("Ⅱ");
                updateSeek();
            });
            player.setOnCompletionListener(mp -> playIndex(current + 1));
            player.setOnErrorListener((mp, what, extra) -> {
                status.setText("This audio format could not be played.");
                prepared = false;
                return true;
            });
            player.prepareAsync();
        } catch (Exception e) {
            status.setText("Unable to open this audio file.");
            prepared = false;
        }
    }

    private void updateSeek() {
        if (player == null || !prepared) return;
        try {
            seekBar.setProgress(player.getCurrentPosition());
            seekBar.postDelayed(this::updateSeek, 500);
        } catch (Exception ignored) {}
    }

    private void togglePlayback() {
        if (player == null || !prepared) {
            if (!tracks.isEmpty()) playIndex(current < 0 ? 0 : current);
            else Toast.makeText(this, "Add music first", Toast.LENGTH_SHORT).show();
            return;
        }
        if (player.isPlaying()) {
            player.pause();
            playButton.setText("▶");
            status.setText("Paused");
        } else {
            player.start();
            playButton.setText("Ⅱ");
            status.setText("Playing • Android audio output");
            updateSeek();
        }
    }

    private void releasePlayer() {
        prepared = false;
        if (player != null) {
            try { player.stop(); } catch (Exception ignored) {}
            player.release();
            player = null;
        }
    }

    @Override protected void onDestroy() {
        releasePlayer();
        super.onDestroy();
    }
}
