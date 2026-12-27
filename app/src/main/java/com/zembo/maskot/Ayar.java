package com.zembo.maskot;
import android.content.*; import org.json.*; import java.util.*;
/** Ayarlar, Zembo'nun not defteri (bellek) ve sohbet geçmişi. Hepsi yalnızca bu telefonda durur. */
final class Ayar {
  static SharedPreferences p;
  static void kur(Context c){ p=c.getSharedPreferences("zembo",0); }
  static String ad(){ return BuildConfig.AD; }
  static boolean ses(){ return p.getBoolean("ses",true); }
  static boolean konus(){ return p.getBoolean("konus",true); }
  static boolean acik(){ return p.getBoolean("acik",false); }
  static int boy(){ return p.getInt("boy",1); }
  static void yaz(String k,Object v){ SharedPreferences.Editor e=p.edit(); if(v instanceof Boolean)e.putBoolean(k,(Boolean)v); else if(v instanceof Integer)e.putInt(k,(Integer)v); else if(v instanceof Long)e.putLong(k,(Long)v); else e.putString(k,(String)v); e.apply(); }

  static List<String> defter(){ List<String> l=new ArrayList<>(); try{ JSONArray a=new JSONArray(p.getString("defter","[]")); for(int i=0;i<a.length();i++) l.add(a.getString(i)); }catch(JSONException e){} return l; }
  private static void defterYaz(List<String> l){ yaz("defter",new JSONArray(l).toString()); }
  /** Kişisel bilgi (adres, okul, telefon, şifre) deftere girmez. */
  static boolean ozel(String t){ String k=t.toLowerCase(Beyin.TR); return k.matches("(?s).*(şifre|parola|adres|sokak|cadde|mahalle|apartman|okulu|okul ad|telefon|numara|tc |kimlik|hastal|ilaç).*")||t.replaceAll("\\D","").length()>=6; }
  static boolean hatirla(String t){ t=t.trim().replaceAll("[.\\s]+$",""); if(t.length()<3||t.length()>120||ozel(t)) return false;
    List<String> l=defter(); String k=t.toLowerCase(Beyin.TR);
    for(String x:l) if(x.toLowerCase(Beyin.TR).equals(k)) return false;
    // "En sevdiği renk mavi" gibi bilgide konu aynıysa eskisinin yerine geçer
    if(k.startsWith("en sevdiği ")){ String[] w=k.split(" "); if(w.length>3){ String bas="en sevdiği "+w[2]+" "; l.removeIf(x->x.toLowerCase(Beyin.TR).startsWith(bas)); } }
    l.add(t); while(l.size()>40) l.remove(0); defterYaz(l); return true; }
  static void unut(int i){ List<String> l=defter(); if(i>=0&&i<l.size()) l.remove(i); defterYaz(l); }
  static void hepsiniUnut(){ p.edit().remove("defter").remove("sohbet").apply(); }

  /** Sohbet geçmişi: {r:"u"|"z", t:"…"}; en çok 60 satır. */
  static List<String[]> sohbet(){ List<String[]> l=new ArrayList<>(); try{ JSONArray a=new JSONArray(p.getString("sohbet","[]")); for(int i=0;i<a.length();i++){ JSONArray x=a.getJSONArray(i); l.add(new String[]{x.getString(0),x.getString(1)}); } }catch(JSONException e){} return l; }
  static void ekle(String kim,String t){ List<String[]> l=sohbet(); l.add(new String[]{kim,t}); while(l.size()>60) l.remove(0); JSONArray a=new JSONArray(); for(String[] x:l) a.put(new JSONArray(Arrays.asList(x))); yaz("sohbet",a.toString()); }
  static int[] yer(String k){ String s=p.getString("yer_"+k,null); if(s==null) return null; String[] q=s.split(","); return new int[]{Integer.parseInt(q[0]),Integer.parseInt(q[1])}; }
}
