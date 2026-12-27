package com.example.persianliveclock;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.RemoteViews;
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
  AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE); if(a!=null)a.cancel(p);
 }
 @Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(TICK.equals(i.getAction())){update(c,AppWidgetManager.getInstance(c));schedule(c);}}
 private static void schedule(Context c){
  Intent i=new Intent(c,ClockWidgetProvider.class).setAction(TICK);
  PendingIntent p=PendingIntent.getBroadcast(c,22,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  if(a!=null)a.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime()+60000,60000,p);
 }
 private static void update(Context c,AppWidgetManager m){
  int[] ids=m.getAppWidgetIds(new ComponentName(c,ClockWidgetProvider.class));
  String time=new SimpleDateFormat("HH:mm",Locale.US).format(new Date());
  Locale fa=Locale.forLanguageTag("fa-IR");
  String date=new SimpleDateFormat("EEEE، d MMMM yyyy",fa).format(new Date());
  for(int id:ids){
   RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.clock_widget);
   Intent launch=new Intent(c,MainActivity.class);
   PendingIntent pi=PendingIntent.getActivity(c,23,launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   v.setOnClickPendingIntent(R.id.widget_time,pi);
   v.setTextViewText(R.id.widget_time,time);v.setTextViewText(R.id.widget_date,date);
   m.updateAppWidget(id,v);
  }
 }
}
