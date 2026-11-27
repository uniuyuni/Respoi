package com.respoi.app;
import android.content.*;
import org.json.*;
class Store {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("inbox",0);}
 static synchronized void add(Context c,String id,String title,String body){
 if(prefs(c).contains(id))return;
 try{JSONObject j=new JSONObject();j.put("title",title);j.put("body",body);j.put("state","new");j.put("time",System.currentTimeMillis());prefs(c).edit().putString(id,j.toString()).commit();}catch(JSONException e){throw new IllegalStateException(e);}
 }
 static JSONObject get(Context c,String id){try{return new JSONObject(prefs(c).getString(id,"{}"));}catch(Exception e){return new JSONObject();}}
 static synchronized void decide(Context c,String id,String state){JSONObject j=get(c,id);if(!j.has("state"))return;try{j.put("state",state);if(state.equals("hidden")){j.remove("body");j.remove("title");}prefs(c).edit().putString(id,j.toString()).commit();}catch(JSONException e){throw new IllegalStateException(e);}}
}