package com.zeestudios.studio;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.view.ViewGroup;
import android.graphics.Color;
public final class ArcadeActivity extends Activity {
 private WebView web;
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  web=new WebView(this);
  web.setBackgroundColor(Color.rgb(5,7,10));
  web.setOnApplyWindowInsetsListener((view, insets) -> {
   android.graphics.Insets safe = insets.getInsets(android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
   view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
   return insets;
  });
  WebSettings s=web.getSettings();
  s.setJavaScriptEnabled(true);
  s.setDomStorageEnabled(true);
  s.setAllowFileAccess(false);
  s.setAllowContentAccess(false);
  s.setAllowFileAccessFromFileURLs(false);
  s.setAllowUniversalAccessFromFileURLs(false);
  s.setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return true;}
  });
  setContentView(web);
  web.requestApplyInsets();
  web.loadUrl("file:///android_asset/arcade/index.html");
  getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
   android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
   () -> {
    if(web == null) { finish(); return; }
    web.evaluateJavascript("window.zeeBack ? window.zeeBack() : false",
      result -> { if(!"true".equals(result)) finish(); });
   });
 }
 @Override protected void onPause(){if(web!=null){web.evaluateJavascript("window.zeeSuspend && window.zeeSuspend()",null);web.onPause();}super.onPause();}
 @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
 @Override protected void onDestroy(){if(web!=null){web.stopLoading();if(web.getParent() instanceof ViewGroup)((ViewGroup)web.getParent()).removeView(web);web.destroy();web=null;}super.onDestroy();}
}