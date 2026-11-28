package com.respoi.app;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.widget.*;import android.view.*;import org.json.*;import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root;String tab="new",selected;
 public void onCreate(Bundle b){super.onCreate(b);selected=getIntent().getStringExtra("id");if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);}
 protected void onResume(){super.onResume();render();}
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);selected=i.getStringExtra("id");render();}
 void text(LinearLayout l,String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(0,12,0,12);l.addView(t);}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setOnClickListener(v->r.run());l.addView(b);}
 void render(){Store.prune(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,48,24,24);ScrollView scroll=new ScrollView(this);scroll.addView(root);setContentView(scroll);text(root,"Respoi",30);text(root,"情報が、あなたに適応する。",16);
 button(root,"通知アクセス設定",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 LinearLayout nav=new LinearLayout(this);root.addView(nav);button(nav,"未処理",()->{tab="new";selected=null;render();});button(nav,"保存済み",()->{tab="saved";selected=null;render();});button(root,"ポイ済み",()->{tab="hidden";selected=null;render();});button(root,"あとで",()->{tab="later";selected=null;render();});button(root,"通知ルール",()->settings());
 ArrayList<String> ids=new ArrayList<>(Store.prefs(this).getAll().keySet());ids.sort((a,b)->Long.compare(Store.get(this,b).optLong("time"),Store.get(this,a).optLong("time")));
 for(String id:ids){JSONObject j=Store.get(this,id);if(selected!=null?!id.equals(selected):!j.optString("state").equals(tab))continue;
 text(root,j.optString("pkg"),12);text(root,j.optString("title"),22);text(root,j.optString("body"),18);text(root,"通知から取得した内容（メール全文とは限りません）",12);
 LinearLayout row=new LinearLayout(this);root.addView(row);button(row,"保存",()->decide(id,"saved"));button(row,"ポイ",()->decide(id,"hidden"));button(row,"未処理に戻す",()->decide(id,"new"));}
 }
 void decide(String id,String s){Store.decide(this,id,s);getSystemService(NotificationManager.class).cancel(id,1);selected=null;InboxListener.compact(this);render();}
 void settings(){root.removeAllViews();button(root,"戻る",()->render());String[] modes={"original","record","replace","save","quiet","compact"};String[] labels={"そのまま","記録のみ","置き換え","自動保存","静かに蓄積","圧縮"};
 java.util.TreeSet<String> keys=new java.util.TreeSet<>();for(String k:Store.rules(this).getAll().keySet())if(k.startsWith("seen:")){String key=k.substring(5);keys.add(key);keys.add(key.split("\\|",2)[0]);}
 keys.add("com.google.android.gm");for(String key:keys){text(root,key,14);button(root,Store.rules(this).getString(key,"original"),()->new AlertDialog.Builder(this).setTitle(key).setItems(labels,(d,i)->{Store.rules(this).edit().putString(key,modes[i]).apply();settings();}).show());}
 button(root,"保持期間: "+Store.rules(this).getInt("retention",7)+"日",()->new AlertDialog.Builder(this).setItems(new String[]{"1日","7日","30日"},(d,i)->{Store.rules(this).edit().putInt("retention",new int[]{1,7,30}[i]).apply();settings();}).show());
 button(root,"再通知: "+Store.rules(this).getInt("snooze",60)+"分",()->new AlertDialog.Builder(this).setItems(new String[]{"15分","60分","180分"},(d,i)->{Store.rules(this).edit().putInt("snooze",new int[]{15,60,180}[i]).apply();settings();}).show());
 }
}