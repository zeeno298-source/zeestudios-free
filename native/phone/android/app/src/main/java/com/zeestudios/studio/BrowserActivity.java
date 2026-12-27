package com.zeestudios.studio;

import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.*;
import java.util.Locale;

/** Phone-only browser and official YouTube embed. Not a car display activity. */
public final class BrowserActivity extends Activity {
    private WebView web;
    private FrameLayout content;
    private View fullscreen;
    private WebChromeClient.CustomViewCallback fullscreenCallback;
    private EditText address;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setFitsSystemWindows(true);
        layout.setBackgroundColor(0xff0b111e);
        TextView brand = new TextView(this);
        brand.setText("ZeeStudios  /  Player");
        brand.setTextSize(20); brand.setTextColor(0xff75e7f5); brand.setPadding(20,12,20,12);
        layout.addView(brand);
        String id = getIntent().getStringExtra("youtubeId");
        boolean youtube = id != null && id.matches("[A-Za-z0-9_-]{11}");
        if (!youtube) {
            LinearLayout bar = new LinearLayout(this);
            address = new EditText(this);
            address.setSingleLine(); address.setTextColor(Color.WHITE);
            address.setHint("https://website.com"); address.setText("https://www.google.com");
            bar.addView(address, new LinearLayout.LayoutParams(0,-2,1));
            Button go = new Button(this); go.setText("Go");
            go.setOnClickListener(v -> navigate(address.getText().toString()));
            bar.addView(go); layout.addView(bar);
        }
        content = new FrameLayout(this);
        layout.addView(content, new LinearLayout.LayoutParams(-1,0,1));
        web = new WebView(this);
        content.addView(web, new FrameLayout.LayoutParams(-1,-1));
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                return !"https".equalsIgnoreCase(uri.getScheme());
            }
            @Override public void onPageFinished(WebView view, String url) {
                if (address != null && url != null) address.setText(url);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullscreen != null) { callback.onCustomViewHidden(); return; }
                fullscreen = view; fullscreenCallback = callback;
                content.setVisibility(View.GONE);
                ViewGroup decor = (ViewGroup) getWindow().getDecorView();
                decor.addView(view, new ViewGroup.LayoutParams(-1,-1));
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
            @Override public void onHideCustomView() { closeFullscreen(); }
        });
        setContentView(layout);
        if (youtube) {
            String html = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head>" +
                "<body style='margin:0;background:#0b111e;display:grid;place-items:center;min-height:70vh'>" +
                "<iframe style='width:100%;height:auto;min-height:200px;aspect-ratio:16/9;border:0' " +
                "src='https://www.youtube.com/embed/" + id + "' allow='accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share' allowfullscreen></iframe></body></html>";
            web.loadDataWithBaseURL("https://" + getPackageName().toLowerCase(Locale.ROOT), html, "text/html", "UTF-8", null);
        } else navigate("https://www.google.com");
    }
    private void navigate(String value) {
        Uri uri = Uri.parse(value.trim());
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null) {
            address.setError("Enter a valid HTTPS address"); return;
        }
        web.loadUrl(uri.toString());
    }
    private void closeFullscreen() {
        if (fullscreen == null) return;
        ViewGroup parent = (ViewGroup) fullscreen.getParent();
        if (parent != null) parent.removeView(fullscreen);
        fullscreen = null;
        getWindow().getDecorView().setSystemUiVisibility(0);
        content.setVisibility(View.VISIBLE);
        if (fullscreenCallback != null) { fullscreenCallback.onCustomViewHidden(); fullscreenCallback = null; }
    }
    @Override public void onBackPressed() {
        if (fullscreen != null) closeFullscreen();
        else if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
    @Override protected void onPause() {
        if (web != null) { web.onPause(); web.pauseTimers(); }
        super.onPause();
    }
    @Override protected void onResume() {
        super.onResume();
        if (web != null) { web.resumeTimers(); web.onResume(); }
    }
    @Override protected void onDestroy() {
        closeFullscreen();
        if (web != null) {
            if (web.getParent() instanceof ViewGroup) ((ViewGroup)web.getParent()).removeView(web);
            web.destroy(); web = null;
        }
        super.onDestroy();
    }
}
