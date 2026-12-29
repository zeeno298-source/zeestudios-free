package com.zeestudios.studio;

import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.text.InputType;
import android.widget.*;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

/** Parked-only video app. Android Automotive controls activity availability.
 * Never mark the activity distraction optimized.
 */
public final class StudioActivity extends Activity {
    private LinearLayout root;
    private ExoPlayer player;
    private PlayerView playerView;
    private String source;
    private long position;
    private boolean foreground;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            source = state.getString("source");
            position = state.getLong("position");
        }
        if (source == null) showLibrary(); else showPlayer();
    }
    private void base() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setPadding(48, 24, 48, 24);
        root.setBackgroundColor(Color.rgb(11,17,30));
        setContentView(root);
    }
    private void label(String text, float size, int color) {
        TextView view = new TextView(this);
        view.setText(text); view.setTextSize(size); view.setTextColor(color);
        view.setPadding(0, 8, 0, 8); root.addView(view);
    }
    private void showLibrary() {
        releasePlayer();
        source = null; position = 0;
        base();
        label("ZEE STUDIOS", 18, 0xff73e5f4);
        label("Parked cinema", 36, Color.WHITE);
        label("Play an authorised video or live HTTPS HLS stream.", 20, 0xffa9b8cf);
        EditText url = new EditText(this);
        url.setSingleLine(true);
        url.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        url.setTextColor(Color.WHITE);
        url.setHint("https://…/live.m3u8");
        url.setHintTextColor(0xffa9b8cf);
        root.addView(url);
        Button play = new Button(this); play.setText("Play stream");
        play.setOnClickListener(v -> {
            String value = url.getText().toString().trim();
            if (!validSource(value)) {
                url.setError("Use a direct HTTPS video or HLS URL you are authorised to play.");
                return;
            }
            getSharedPreferences("vehicle_library", MODE_PRIVATE).edit().putString("last_stream", value).apply();
            source = value; position = 0; showPlayer();
        });
        root.addView(play);
        String saved = getSharedPreferences("vehicle_library", MODE_PRIVATE).getString("last_stream", "");
        if (validSource(saved)) {
            Button resume = new Button(this); resume.setText("Play saved stream");
            resume.setOnClickListener(v -> { source = saved; position = 0; showPlayer(); });
            root.addView(resume);
        }
        Button demo = new Button(this); demo.setText("Play bundled demo video");
        demo.setOnClickListener(v -> {
            source = "android.resource://" + getPackageName() + "/" + R.raw.studio_ident;
            position = 0; showPlayer();
        });
        root.addView(demo);
    }
    private boolean validSource(String value) {
        try {
            Uri uri = Uri.parse(value);
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || uri.getUserInfo() != null) return false;
            host = host.toLowerCase(java.util.Locale.ROOT);
            for (String blocked : new String[]{"youtube.com","youtu.be","googlevideo.com"}) {
                if (host.equals(blocked) || host.endsWith("." + blocked)) return false;
            }
            return true;
        } catch (Exception e) { return false; }
    }
    private void showPlayer() {
        releasePlayer(); base();
        label("ZeeStudios / Video", 20, 0xff73e5f4);
        playerView = new PlayerView(this);
        root.addView(playerView, new LinearLayout.LayoutParams(-1, 0, 1));
        Button back = new Button(this); back.setText("Back to library");
        back.setOnClickListener(v -> showLibrary()); root.addView(back);
        if (foreground) preparePlayer();
    }
    private void preparePlayer() {
        if (player != null || source == null || playerView == null) return;
        // Accept the bundled resource only when it matches this app's own demo.
        String demo = "android.resource://" + getPackageName() + "/" + R.raw.studio_ident;
        if (!source.equals(demo) && !validSource(source)) { showLibrary(); return; }
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(PlaybackException error) {
                Toast.makeText(StudioActivity.this, "Playback failed. Check stream access and format.", Toast.LENGTH_LONG).show();
            }
        });
        player.setMediaItem(MediaItem.fromUri(source));
        if (position > 0) player.seekTo(position);
        player.prepare(); player.play();
    }
    private void releasePlayer() {
        if (player != null) {
            if (!player.isCurrentMediaItemLive()) position = player.getCurrentPosition();
            if (playerView != null) playerView.setPlayer(null);
            player.release(); player = null;
        }
    }
    @Override protected void onResume() {
        super.onResume(); foreground = true;
        if (source != null) preparePlayer();
    }
    @Override protected void onPause() {
        foreground = false; releasePlayer(); super.onPause();
    }
    @Override protected void onDestroy() { releasePlayer(); super.onDestroy(); }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("source", source);
        out.putLong("position", player == null ? position : player.getCurrentPosition());
    }
    @Override public void onBackPressed() {
        if (source != null) showLibrary(); else super.onBackPressed();
    }
}
