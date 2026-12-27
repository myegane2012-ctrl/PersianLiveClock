package com.example.persianliveclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.SystemClock;
import android.widget.RemoteViews;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockWidgetProvider extends AppWidgetProvider {
 private static final String TICK="com.example.persianliveclock.TICK";
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c,m);schedule(c);}
 @Override public void onEnabled(Context c){schedule(c);}
 @Override public void onDisabled(Context c){
  Intent i=new Intent(c,ClockWidgetProvider.class).setAction(TICK);
  PendingIntent p=PendingIntent.getBroadcast(c,22,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a!=null)a.cancel(p);
 }
 @Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(TICK.equals(i.getAction())){update(c,AppWidgetManager.getInstance(c));schedule(c);}}
 private static void schedule(Context c){
  Intent i=new Intent(c,ClockWidgetProvider.class).setAction(TICK);
  PendingIntent p=PendingIntent.getBroadcast(c,22,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  if(a!=null)a.setInexactRepeating(AlarmManager.ELAPSED_REALTIME,SystemClock.elapsedRealtime()+60000,60000,p);
 }
 public static void updateNow(Context c){update(c,AppWidgetManager.getInstance(c));}
 private static void update(Context c,AppWidgetManager m){
  int[] ids=m.getAppWidgetIds(new ComponentName(c,ClockWidgetProvider.class));
  String time=new SimpleDateFormat("HH:mm",Locale.US).format(new Date());
  Locale fa=Locale.forLanguageTag("fa-IR");
  String date=new SimpleDateFormat("EEEE، d MMMM yyyy",fa).format(new Date());
  SharedPreferences prefs=c.getSharedPreferences("clock_backgrounds",Context.MODE_PRIVATE);
  String active=prefs.getString("active","");
  for(int id:ids){
   RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.clock_widget);
   Bitmap bmp=null;
   if(active.matches("bg_[0-9]+_[0-9]+\\.jpg")){
    File f=new File(new File(c.getFilesDir(),"background_archive"),active);
    if(f.exists()){
     BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
     BitmapFactory.decodeFile(f.getAbsolutePath(),bounds);
     int sample=1;while(bounds.outWidth/sample>400 || bounds.outHeight/sample>400)sample*=2;
     BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;
     bmp=BitmapFactory.decodeFile(f.getAbsolutePath(),opts);
    }
   }
   if(bmp!=null)v.setImageViewBitmap(R.id.widget_background,bmp);
   else v.setImageViewResource(R.id.widget_background,R.drawable.widget_background);
   Intent launch=new Intent(c,MainActivity.class);
   PendingIntent pi=PendingIntent.getActivity(c,23,launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   v.setOnClickPendingIntent(R.id.widget_time,pi);
   v.setTextViewText(R.id.widget_time,time);v.setTextViewText(R.id.widget_date,date);
   m.updateAppWidget(id,v);
   if(bmp!=null)bmp.recycle();
  }
 }
}
