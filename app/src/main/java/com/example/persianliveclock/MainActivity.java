package com.example.persianliveclock;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.Color;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.app.WallpaperManager;
import android.content.ComponentName;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import org.json.JSONArray;

public class MainActivity extends Activity {
 private static final int PICK_IMAGE=4102;
 private WebView web;
 private SharedPreferences prefs;
 private File imageDir;

 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  prefs=getSharedPreferences("clock_backgrounds",MODE_PRIVATE);
  imageDir=new File(getFilesDir(),"background_archive");
  if(!imageDir.exists()) imageDir.mkdirs();
  getWindow().setStatusBarColor(Color.rgb(13,25,40));
  getWindow().setNavigationBarColor(Color.BLACK);
  web=new WebView(this);
  web.setBackgroundColor(Color.BLACK);
  WebSettings settings=web.getSettings();
  settings.setJavaScriptEnabled(true);
  settings.setDomStorageEnabled(true);
  web.addJavascriptInterface(new ClockBridge(),"ClockNative");
  web.setWebViewClient(new WebViewClient());
  web.setWebChromeClient(new WebChromeClient());
  setContentView(web);
  web.loadUrl("file:///android_asset/index.html");
 }

 private JSONArray images(){
  try{return new JSONArray(prefs.getString("archive","[]"));}catch(Exception e){return new JSONArray();}
 }
 private void saveArchive(JSONArray a){prefs.edit().putString("archive",a.toString()).apply();}
 private File imageFile(String name){
  if(name==null || !name.matches("bg_[0-9]+_[0-9]+\\.jpg")) return null;
  return new File(imageDir,name);
 }
 private Bitmap decodeImage(File f,int maxSide){
  try{
   BitmapFactory.Options b=new BitmapFactory.Options();b.inJustDecodeBounds=true;
   BitmapFactory.decodeFile(f.getAbsolutePath(),b);
   int sample=1;while(b.outWidth/sample>maxSide*2 || b.outHeight/sample>maxSide*2)sample*=2;
   BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=sample;
   return BitmapFactory.decodeFile(f.getAbsolutePath(),o);
  }catch(Exception e){return null;}
 }
 private String imageData(String name){
  File f=imageFile(name);if(f==null || !f.exists())return "";
  Bitmap bmp=decodeImage(f,1800);if(bmp==null)return "";
  ByteArrayOutputStream out=new ByteArrayOutputStream();bmp.compress(Bitmap.CompressFormat.JPEG,95,out);bmp.recycle();
  return "data:image/jpeg;base64,"+android.util.Base64.encodeToString(out.toByteArray(),android.util.Base64.NO_WRAP);
 }
 private void activate(String name){
  if(imageFile(name)==null)return;
  prefs.edit().putString("active",name).apply();
  ClockWidgetProvider.updateNow(this);
 }
 private String importImage(Uri uri){
  try{
   InputStream in=getContentResolver().openInputStream(uri);
   BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
   BitmapFactory.decodeStream(in,null,bounds);if(in!=null)in.close();
   int sample=1;while(bounds.outWidth/sample>2400 || bounds.outHeight/sample>3200)sample*=2;
   BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;
   in=getContentResolver().openInputStream(uri);
   Bitmap bmp=BitmapFactory.decodeStream(in,null,opts);if(in!=null)in.close();
   if(bmp==null)return null;
   String name="bg_"+System.currentTimeMillis()+"_"+(int)(Math.random()*100000)+".jpg";
   File dest=new File(imageDir,name);FileOutputStream out=new FileOutputStream(dest);
   bmp.compress(Bitmap.CompressFormat.JPEG,96,out);out.flush();out.close();bmp.recycle();
   return name;
  }catch(Exception e){return null;}
 }
 private class ClockBridge {
  @JavascriptInterface public void pickImage(){runOnUiThread(()->{
   Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");
   i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
   startActivityForResult(i,PICK_IMAGE);
  });}
  @JavascriptInterface public String getArchive(){return images().toString();}
  @JavascriptInterface public String getActive(){return prefs.getString("active","");}
  @JavascriptInterface public String getImageData(String name){return imageData(name);}
  @JavascriptInterface public void useImage(String name){runOnUiThread(()->activate(name));}
  @JavascriptInterface public void openLockWallpaper(){runOnUiThread(()->{
   try{
    Intent i=new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
    i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(MainActivity.this,ClockWallpaperService.class));
    startActivity(i);
   }catch(Exception e){Toast.makeText(MainActivity.this,"تنظیم تصویر زنده در این دستگاه پشتیبانی نشد.",Toast.LENGTH_LONG).show();}
  });}
 }
 @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
  super.onActivityResult(requestCode,resultCode,data);
  if(requestCode==PICK_IMAGE && resultCode==RESULT_OK && data!=null && data.getData()!=null){
   String name=importImage(data.getData());
   if(name==null){Toast.makeText(this,"خواندن عکس انجام نشد.",Toast.LENGTH_SHORT).show();return;}
   JSONArray a=images();a.put(name);saveArchive(a);activate(name);
   String encoded=imageData(name);
   if(web!=null)web.evaluateJavascript("window.onNativeImageAdded("+org.json.JSONObject.quote(name)+","+org.json.JSONObject.quote(encoded)+")",null);
  }
 }
}
