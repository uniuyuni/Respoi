package com.respoi.app;
import android.app.*;import android.content.*;
public class Decision extends BroadcastReceiver {public void onReceive(Context c,Intent i){String id=i.getStringExtra("id"),s=i.getStringExtra("state");if(id==null||!("saved".equals(s)||"hidden".equals(s)))return;Store.decide(c,id,s);c.getSystemService(NotificationManager.class).cancel(id,1);}}