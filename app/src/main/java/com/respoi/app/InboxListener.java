package com.respoi.app;
import android.app.*;import android.content.*;import android.os.*;import android.service.notification.*;import android.net.Uri;
public class InboxListener extends NotificationListenerService {
 public void onNotificationPosted(StatusBarNotification s){
 if(s.getPackageName().equals(getPackageName()))return;
 Notification n=s.getNotification();if((n.flags&Notification.FLAG_GROUP_SUMMARY)!=0)return;
 String pkg=s.getPackageName(),ch=n.getChannelId();Store.rules(this).edit().putBoolean("seen:"+pkg+"|"+ch,true).apply();
 String mode=Store.mode(this,pkg,ch);if("original".equals(mode))return;
 Bundle e=n.extras;String title=String.valueOf(e.getCharSequence(Notification.EXTRA_TITLE,pkg)),body=String.valueOf(e.getCharSequence(Notification.EXTRA_BIG_TEXT,e.getCharSequence(Notification.EXTRA_TEXT,"")));
 String id=s.getKey()+"|"+s.getPostTime()+"|"+title.hashCode()+"|"+body.hashCode();
 Store.prune(this);if(!Store.add(this,id,title,body,pkg,ch))return;
 boolean safe=s.isClearable()&&(n.flags&(Notification.FLAG_ONGOING_EVENT|Notification.FLAG_FOREGROUND_SERVICE|Notification.FLAG_NO_CLEAR))==0&&!Notification.CATEGORY_CALL.equals(n.category)&&!Notification.CATEGORY_ALARM.equals(n.category)&&!Notification.CATEGORY_TRANSPORT.equals(n.category)&&!Notification.CATEGORY_NAVIGATION.equals(n.category)&&!pkg.equals("android")&&!pkg.equals("com.android.systemui")&&!pkg.equals("com.android.phone")&&n.fullScreenIntent==null;
 if("record".equals(mode)||!safe)return;
 if("save".equals(mode)){if(Store.decide(this,id,"saved"))cancelNotification(s.getKey());return;}
 if("quiet".equals(mode)){cancelNotification(s.getKey());return;}
 if("compact".equals(mode)){if(compact(this))cancelNotification(s.getKey());return;}
 if("replace".equals(mode)&&show(this,id))cancelNotification(s.getKey());
 }
 static PendingIntent action(Context c,String id,String state){Intent i=new Intent(c,Decision.class).setData(Uri.parse("respoi://decision/"+state+"/"+Uri.encode(id))).putExtra("id",id).putExtra("state",state);return PendingIntent.getBroadcast(c,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 static PendingIntent open(Context c,String id){Intent i=new Intent(c,MainActivity.class).setData(Uri.parse("respoi://open/"+Uri.encode(id))).putExtra("id",id);return PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 static boolean show(Context c,String id){NotificationManager m=c.getSystemService(NotificationManager.class);m.createNotificationChannel(new NotificationChannel("mail","Respoi 新着",NotificationManager.IMPORTANCE_DEFAULT));if(!m.areNotificationsEnabled()||m.getNotificationChannel("mail").getImportance()==0)return false;org.json.JSONObject j=Store.get(c,id);try{m.notify(id,1,new Notification.Builder(c,"mail").setSmallIcon(android.R.drawable.ic_dialog_email).setContentTitle(j.optString("title")).setContentText(j.optString("body")).setStyle(new Notification.BigTextStyle().bigText(j.optString("body"))).setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(open(c,id)).setDeleteIntent(action(c,id,"hidden")).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"保存",action(c,id,"saved")).build()).addAction(new Notification.Action.Builder(null,"あとで",action(c,id,"later")).build()).build());return true;}catch(RuntimeException ex){return false;}}
 static boolean compact(Context c){NotificationManager m=c.getSystemService(NotificationManager.class);m.createNotificationChannel(new NotificationChannel("compact","Respoi 圧縮",NotificationManager.IMPORTANCE_MIN));if(!m.areNotificationsEnabled()||m.getNotificationChannel("compact").getImportance()==0)return false;int count=0;for(String id:Store.prefs(c).getAll().keySet()){org.json.JSONObject j=Store.get(c,id);if("new".equals(j.optString("state"))&&"compact".equals(Store.mode(c,j.optString("pkg"),j.optString("channel"))))count++;}if(count==0){m.cancel("compact",2);return true;}try{m.notify("compact",2,new Notification.Builder(c,"compact").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Respoi · "+count+"件").setContentText("未処理の通知を確認").setContentIntent(open(c,"")).setVisibility(Notification.VISIBILITY_PRIVATE).setOnlyAlertOnce(true).build());return true;}catch(RuntimeException ex){return false;}}
}