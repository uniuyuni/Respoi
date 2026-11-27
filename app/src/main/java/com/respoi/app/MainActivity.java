package com.respoi.app;
import android.app.*;import android.os.*;import android.content.*;import android.provider.Settings;import android.widget.*;import android.view.*;import org.json.*;import java.util.*;
public class MainActivity extends Activity {
 LinearLayout root;String tab="new",selected;
 public void onCreate(Bundle b){super.onCreate(b);selected=getIntent().getStringExtra("id");if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);}
 protected void onResume(){super.onResume();render();}
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);selected=i.getStringExtra("id");render();}
 void text(LinearLayout l,String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setPadding(0,12,0,12);l.addView(t);}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);b.setOnClickListener(v->r.run());l.addView(b);}
 void render(){root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,48,24,24);ScrollView scroll=new ScrollView(this);scroll.addView(root);setContentView(scroll);text(root,"Respoi",30);text(root,"情報が、あなたに適応する。",16);
 button(root,"通知アクセス設定",()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 LinearLayout nav=new LinearLayout(this);root.addView(nav);button(nav,"未処理",()->{tab="new";selected=null;render();});button(nav,"保存済み",()->{tab="saved";selected=null;render();});
 ArrayList<String> ids=new ArrayList<>(Store.prefs(this).getAll().keySet());ids.sort((a,b)->Long.compare(Store.get(this,b).optLong("time"),Store.get(this,a).optLong("time")));
 for(String id:ids){JSONObject j=Store.get(this,id);if(selected!=null?!id.equals(selected)||j.optString("state").equals("hidden"):!j.optString("state").equals(tab))continue;
 text(root,j.optString("title"),22);text(root,j.optString("body"),18);text(root,"通知から取得した内容（メール全文とは限りません）",12);
 LinearLayout row=new LinearLayout(this);root.addView(row);button(row,"保存",()->decide(id,"saved"));button(row,"ポイ",()->decide(id,"hidden"));button(root,"Gmailを開く",()->{Intent i=getPackageManager().getLaunchIntentForPackage("com.google.android.gm");if(i!=null)startActivity(i);});}
 }
 void decide(String id,String s){Store.decide(this,id,s);getSystemService(NotificationManager.class).cancel(id,1);selected=null;render();}
}