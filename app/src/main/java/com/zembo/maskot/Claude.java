package com.zembo.maskot;
import android.os.*; import org.json.*; import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.util.*;
/** Claude sohbeti: yazılanlar sunucuda bekler, nöbetteki Claude oturumu okuyup yanıtlar, yanıtlar buradan alınır. Konuşma "claude" kimliğiyle telefonda durur. */
final class Claude {
  static final String KID="claude"; static final int HAK=30; static boolean burada; private static long son; private static boolean yolda;
  interface Son { void gel(int kod,JSONObject o); } interface Geldi { void gel(List<String> yeni); }
  static String kim(){ String k=Ayar.p.getString("kim",""); if(k.isEmpty()){ k=UUID.randomUUID().toString().replace("-","").substring(0,16); Ayar.yaz("kim",k); } return k; }
  /** Yanıt beklenen ilk iletinin anı; 0 ise beklenen yok */
  static long bekler(){ return Ayar.p.getLong("cBek",0); }
  static boolean yeni(){ return Ayar.p.getBoolean("cYeni",false); }
  static int kalan(){ return Ayar.p.getString("cGun","").equals(Ayar.gun())?Ayar.p.getInt("cKalan",HAK):HAK; }
  private static void durum(JSONObject o){ if(o==null) return; if(o.has("burada")) burada=o.optBoolean("burada"); if(o.has("kalan")){ Ayar.yaz("cKalan",o.optInt("kalan")); Ayar.yaz("cGun",Ayar.gun()); } }
  private static void istek(JSONObject b,Son s){ new Thread(()->{ int kod=0; JSONObject o=null; try{ HttpURLConnection k=(HttpURLConnection)new URL(BuildConfig.BEYIN).openConnection(); k.setConnectTimeout(9000); k.setReadTimeout(15000); k.setRequestMethod("POST"); k.setDoOutput(true); k.setRequestProperty("content-type","application/json"); try(OutputStream w=k.getOutputStream()){ w.write(b.toString().getBytes(StandardCharsets.UTF_8)); } kod=k.getResponseCode(); if(kod==200){ ByteArrayOutputStream c=new ByteArrayOutputStream(); try(InputStream i=k.getInputStream()){ byte[] q=new byte[4096]; int n; while((n=i.read(q))>0) c.write(q,0,n); } o=new JSONObject(new String(c.toByteArray(),StandardCharsets.UTF_8)); } }catch(Exception e){} final int K=kod; final JSONObject O=o; new Handler(Looper.getMainLooper()).post(()->s.gel(K,O)); }).start(); }
  /** Olursa null, olmazsa çocuğa söylenecek söz verir */
  static void yolla(String t,java.util.function.Consumer<String> bitti){ if(Ayar.ozel(t)){ bitti.accept("Adres, telefon, okul ya da şifre yazma, onlar sana kalsın."); return; }
    try{ istek(new JSONObject().put("claude",t).put("kim",kim()),(k,o)->{ if(k==200&&o!=null&&o.has("tamam")){ durum(o); Ayar.ekle(KID,"u",t); if(bekler()==0) Ayar.yaz("cBek",System.currentTimeMillis()); bitti.accept(null); return; } if(k==429){ Ayar.yaz("cKalan",0); Ayar.yaz("cGun",Ayar.gun()); } bitti.accept(k==429?"Bugünlük Claude hakkın bitti. Gece yarısı yenilenir.":k==400?"Bunu yollayamadım. Daha güzel kelimelerle yazar mısın?":"Gidemedi, internet yok galiba. Biraz sonra yine dene."); }); }catch(JSONException e){} }
  /** En sık "ara" ms'de bir bakar. Yeni yanıt yoksa boş liste gelir. */
  static void bak(long ara,Geldi g){ long t=SystemClock.elapsedRealtime(); if(yolda||(son>0&&t-son<ara)) return; son=t; yolda=true; try{ istek(new JSONObject().put("cbak",Ayar.p.getLong("cSon",0)).put("kim",kim()),(k,o)->{ yolda=false; List<String> l=new ArrayList<>(); if(k!=200||o==null){ return; } durum(o); JSONArray a=o.optJSONArray("l"); if(a!=null) for(int i=0;i<a.length();i++){ JSONArray x=a.optJSONArray(i); if(x==null||x.optString(1).isEmpty()) continue; Ayar.yaz("cSon",x.optLong(0)); Ayar.ekle(KID,"c",x.optString(1)); l.add(x.optString(1)); } if(!l.isEmpty()){ Ayar.yaz("cBek",0L); Ayar.yaz("cYeni",true); } g.gel(l); }); }catch(JSONException e){ yolda=false; } }
}
