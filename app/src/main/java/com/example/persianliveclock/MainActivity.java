package com.example.persianliveclock;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  getWindow().setStatusBarColor(Color.rgb(13,25,40));
  getWindow().setNavigationBarColor(Color.BLACK);
  WebView web=new WebView(this);
  web.setBackgroundColor(Color.BLACK);
  WebSettings settings=web.getSettings();
  settings.setJavaScriptEnabled(true);
  web.setWebViewClient(new WebViewClient());
  web.setWebChromeClient(new WebChromeClient());
  setContentView(web);
  web.loadUrl("file:///android_asset/index.html");
 }
}
