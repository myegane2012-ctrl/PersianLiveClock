package com.example.persianliveclock;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.content.SharedPreferences;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockWallpaperService extends WallpaperService {
 @Override public Engine onCreateEngine(){return new ClockEngine();}
 private class ClockEngine extends Engine {
  private final Handler handler=new Handler(Looper.getMainLooper());
  private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  private boolean visible=false;
  private Bitmap background;
  private String loadedName="";
  private final Runnable drawTask=new Runnable(){@Override public void run(){drawFrame();}};
  ClockEngine(){paint.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));}
  @Override public void onVisibilityChanged(boolean v){visible=v;if(v)drawFrame();else handler.removeCallbacks(drawTask);}
  @Override public void onSurfaceChanged(SurfaceHolder h,int f,int w,int he){super.onSurfaceChanged(h,f,w,he);drawFrame();}
  @Override public void onSurfaceDestroyed(SurfaceHolder h){visible=false;handler.removeCallbacks(drawTask);super.onSurfaceDestroyed(h);}
  @Override public void onDestroy(){visible=false;handler.removeCallbacks(drawTask);if(background!=null){background.recycle();background=null;}super.onDestroy();}
  private void loadBackground(){
   SharedPreferences p=getSharedPreferences("clock_backgrounds",MODE_PRIVATE);
   String name=p.getString("active","");
   if(name.equals(loadedName))return;
   if(background!=null){background.recycle();background=null;}
   loadedName=name;
   if(!name.matches("bg_[0-9]+_[0-9]+\\.jpg"))return;
   File f=new File(new File(getFilesDir(),"background_archive"),name);
   if(!f.exists())return;
   BitmapFactory.Options b=new BitmapFactory.Options();b.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getAbsolutePath(),b);
   int sample=1;while(b.outWidth/sample>1600||b.outHeight/sample>2400)sample*=2;
   BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=sample;
   background=BitmapFactory.decodeFile(f.getAbsolutePath(),o);
  }
  private void drawFrame(){
   SurfaceHolder holder=getSurfaceHolder();Canvas c=null;
   try{
    c=holder.lockCanvas();if(c==null)return;
    int w=c.getWidth(),h=c.getHeight();loadBackground();
    if(background!=null){
     float scale=Math.max((float)w/background.getWidth(),(float)h/background.getHeight());
     float dw=background.getWidth()*scale,dh=background.getHeight()*scale;
     RectF dst=new RectF((w-dw)/2f,(h-dh)/2f,(w+dw)/2f,(h+dh)/2f);
     paint.setAlpha(255);c.drawBitmap(background,null,dst,paint);
    }else c.drawColor(0xff101a27);
    paint.setShader(null);paint.setColor(0x3307111b);c.drawRect(0,0,w,h,paint);
    paint.setColor(0x55ffffff);paint.setTextAlign(Paint.Align.CENTER);paint.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
    float clockSize=Math.min(w*0.19f,110f);paint.setTextSize(clockSize);paint.setShadowLayer(10,0,3,0xff000000);
    String time=new SimpleDateFormat("HH:mm",Locale.US).format(new Date());
    float y=h*0.29f;
    paint.setColor(0xffffffff);String hh=time.substring(0,2)+":";
    float left=c.getWidth()/2f;
    float width=paint.measureText(time);
    float start=left-width/2f;
    c.drawText(hh,start+paint.measureText(hh)/2f,y,paint);
    paint.setColor(0xffffcc19);String mm=time.substring(3);
    c.drawText(mm,start+paint.measureText(hh)+paint.measureText(mm)/2f,y,paint);
    paint.clearShadowLayer();paint.setColor(0xffffffff);paint.setTextSize(Math.min(w*0.055f,28f));
    String day=new SimpleDateFormat("EEEE",new Locale("fa","IR")).format(new Date());
    c.drawText(day,w/2f,y+h*0.075f,paint);
    paint.setTextSize(Math.min(w*0.043f,22f));
    String date=new SimpleDateFormat("d MMMM yyyy",new Locale("fa","IR")).format(new Date());
    c.drawText(date,w/2f,y+h*0.12f,paint);
   }catch(Exception ignored){}finally{if(c!=null)holder.unlockCanvasAndPost(c);}
   handler.removeCallbacks(drawTask);if(visible)handler.postDelayed(drawTask,1000);
  }
 }
}