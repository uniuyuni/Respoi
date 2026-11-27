package com.respoi.app;
import android.app.*;import android.content.*;import android.os.*;import android.service.notification.*;import android.net.Uri;
public class InboxListener extends NotificationListenerService {
 public void onNotificationPosted(StatusBarNotification sbn){
 if(!sbn.getPackageName().equals("com.google.android.gm"))return;
 Notification n=sbn.getNotification();if((n.flags & Notification.FLAG_GROUP_SUMMARY)!=0)return;
 Bundle e=n.extras;String title=String.valueOf(e.getCharSequence(Notification.EXTRA_TITLE,"Gmail"));String body=String.valueOf(e.getCharSequence(Notification.EXTRA_BIG_TEXT,e.getCharSequence(Notification.EXTRA_TEXT,"")));
 String id=sbn.getKey()+"|"+sbn.getPostTime();if(Store.prefs(this).contains(id))return;
 Store.add(this,id,title,body);
 NotificationManager m=getSystemService(NotificationManager.class);m.createNotificationChannel(new NotificationChannel("mail","Respoi 新着",NotificationManager.IMPORTANCE_DEFAULT));
 Intent open=new Intent(this,MainActivity.class).setData(Uri.parse("respoi://mail/"+Uri.encode(id))).putExtra("id",id);
 PendingIntent p=PendingIntent.getActivity(this,0,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 Notification out=new Notification.Builder(this,"mail").setSmallIcon(android.R.drawable.ic_dialog_email).setContentTitle(title).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body)).setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(p).setAutoCancel(true).addAction(new Notification.Action.Builder(null,"保存",action(id,"saved")).build()).addAction(new Notification.Action.Builder(null,"ポイ",action(id,"hidden")).build()).build();
 if(m.areNotificationsEnabled())m.notify(id,1,out);
 }
 PendingIntent action(String id,String state){Intent i=new Intent(this,Decision.class).setData(Uri.parse("respoi://decision/"+state+"/"+Uri.encode(id))).putExtra("id",id).putExtra("state",state);return PendingIntent.getBroadcast(this,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
}