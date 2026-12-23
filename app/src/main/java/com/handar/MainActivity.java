package com.handar;
import android.Manifest;
import android.app.Activity;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.FrameLayout;
import androidx.webkit.WebViewAssetLoader;

public class MainActivity extends Activity {
  WebView ui, web;
  boolean touching;
  long down;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    float d = getResources().getDisplayMetrics().density;
    ui = new WebView(this); web = new WebView(this);
    for (WebView w : new WebView[]{ui, web}) { w.getSettings().setJavaScriptEnabled(true); w.getSettings().setDomStorageEnabled(true); }
    final WebViewAssetLoader loader = new WebViewAssetLoader.Builder().addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
    ui.setWebViewClient(new WebViewClient() { @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return loader.shouldInterceptRequest(r.getUrl()); } });
    ui.setWebChromeClient(new WebChromeClient() { @Override public void onPermissionRequest(PermissionRequest r) { r.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE}); } });
    web.setWebViewClient(new WebViewClient() { @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return !r.getUrl().toString().startsWith("http"); } });
    ui.addJavascriptInterface(this, "Android"); FrameLayout root = new FrameLayout(this); root.addView(ui);
    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, (int)(getResources().getDisplayMetrics().heightPixels*0.55)); lp.setMargins((int)(16*d),(int)(60*d),(int)(16*d),0); root.addView(web,lp); web.setVisibility(View.GONE); setContentView(root);
    if(checkSelfPermission(Manifest.permission.CAMERA)!=0) requestPermissions(new String[]{Manifest.permission.CAMERA},1);
    ui.loadUrl("https://appassets.androidplatform.net/assets/index.html");
  }
  @JavascriptInterface public void open(String url) { runOnUiThread(()->{web.setVisibility(View.VISIBLE);web.loadUrl(url);}); }
  @JavascriptInterface public void close() { runOnUiThread(()->web.setVisibility(View.GONE)); }
  @JavascriptInterface public boolean touch(int action,float x,float y) {
    float d=getResources().getDisplayMetrics().density; float px=x*d-web.getLeft(),py=y*d-web.getTop();
    if(action==0) touching=web.getVisibility()==View.VISIBLE&&px>=0&&py>=0&&px<web.getWidth()&&py<web.getHeight();
    if(!touching)return false;
    runOnUiThread(()->{if(action==0)down=SystemClock.uptimeMillis();MotionEvent e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,px,py,0);web.dispatchTouchEvent(e);e.recycle();}); return true;
  }
  @Override public void onBackPressed(){if(web.getVisibility()!=View.VISIBLE)super.onBackPressed();else if(web.canGoBack())web.goBack();else web.setVisibility(View.GONE);}
}
