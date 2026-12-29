package com.zembo.maskot;
import android.content.*; import org.json.*; import java.util.*;
/** Ayarlar, Zembo'nun not defteri (bellek) ve sohbet geçmişi. Hepsi yalnızca bu telefonda durur. */
final class Ayar {
  static SharedPreferences p;
  static void kur(Context c){ p=c.getSharedPreferences("zembo",0); /* 1.7: ses hızlandı, "yavaş telefon" kararı yeniden verilsin */ if(p.getInt("sesSur",0)<17) p.edit().putInt("sesSur",17).remove("sesYavas").apply(); }
  static String ad(){ return BuildConfig.AD; }
  static boolean ses(){ return p.getBoolean("ses",true); }
  static boolean konus(){ return p.getBoolean("konus",true); }
  static boolean acik(){ return p.getBoolean("acik",false); }
  /** Zembo hep küçük boy durur */
  static int boy(){ return 0; }
  static String tas(){ return p.getString("satTas","cburnett"); }
  /** Listede durmayan sabit sohbetler */
  private static boolean sabit(String k){ return k.equals(Claude.KID)||k.equals(Satranc.KID); }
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
  static void hepsiniUnut(){ SharedPreferences.Editor e=p.edit().remove("defter").remove("sohbet").remove("konular").remove("kid").remove("k_"+Claude.KID).remove("k_"+Satranc.KID).remove("cYeni"); for(String[] k:konular()) e.remove("k_"+k[0]).remove("a_"+k[0]); e.apply(); }

  /** Konuşmalar: dizin "konular" = [[kimlik, ad, son an], …] (en yenisi başta), iletiler "k_<kimlik>" = [[kim, yazı], …].
   *  kim: u çocuk, z Zembo, m Claude'a mektup, c Claude'dan mektup, h yanıt alınamadı (yapay zekâya gitmez). En çok 60 konuşma, konuşma başına 200 ileti. */
  static List<String[]> konular(){ List<String[]> l=oku("konular",3); if(l.isEmpty()&&p.contains("sohbet")){ List<String[]> e=oku("sohbet",2); if(!e.isEmpty()){ yaz2("k_ilk",e); l.add(new String[]{"ilk",baslik(e),Long.toString(System.currentTimeMillis())}); yaz2("konular",l); if(!p.contains("kid")) yaz("kid","ilk"); } p.edit().remove("sohbet").apply(); } return l; }
  private static List<String[]> oku(String k,int n){ List<String[]> l=new ArrayList<>(); try{ JSONArray a=new JSONArray(p.getString(k,"[]")); for(int i=0;i<a.length();i++){ JSONArray x=a.getJSONArray(i); String[] s=new String[n]; for(int j=0;j<n;j++) s[j]=x.getString(j); l.add(s); } }catch(JSONException e){} return l; }
  private static void yaz2(String k,List<String[]> l){ JSONArray a=new JSONArray(); for(String[] x:l) a.put(new JSONArray(Arrays.asList(x))); yaz(k,a.toString()); }
  private static String baslik(List<String[]> l){ for(String[] x:l) if(x[0].equals("u")||x[0].equals("m")) return kisa(x[1]); return "Yeni sohbet"; }
  private static String kisa(String t){ t=t.replaceAll("\\s+"," ").trim(); if(t.length()>34){ int b=t.lastIndexOf(' ',32); t=t.substring(0,b>14?b:32)+"…"; } return t.isEmpty()?"Yeni sohbet":t.substring(0,1).toUpperCase(Beyin.TR)+t.substring(1); }
  /** Açık konuşmanın kimliği; "" ise henüz bir şey yazılmamış yeni sohbet */
  static String simdi(){ String k=p.getString("kid",""); if(k.isEmpty()||sabit(k)) return k; for(String[] x:konular()) if(x[0].equals(k)) return k; return ""; }
  static void ac(String k){ yaz("kid",k); }
  static String hazir(){ konular(); String k=simdi(); if(!k.isEmpty()) return k; k=Long.toString(System.currentTimeMillis(),36); List<String[]> l=konular(); l.add(0,new String[]{k,"Yeni sohbet",Long.toString(System.currentTimeMillis())}); while(l.size()>60) p.edit().remove("k_"+l.remove(l.size()-1)[0]).apply(); yaz2("konular",l); ac(k); return k; }
  static List<String[]> sohbet(){ konular(); return sohbet(simdi()); }
  static List<String[]> sohbet(String k){ return k.isEmpty()?new ArrayList<>():oku("k_"+k,2); }
  static void ekle(String kim,String t){ ekle(hazir(),kim,t); }
  /** Bu arada silinen konuşmaya yazmaz */
  static void ekle(String k,String kim,String t){ if(sabit(k)){ List<String[]> c=sohbet(k); c.add(new String[]{kim,t}); while(c.size()>200) c.remove(0); yaz2("k_"+k,c); return; } List<String[]> l=konular(); String[] o=null; for(String[] x:l) if(x[0].equals(k)) o=x; if(o==null) return; List<String[]> s=sohbet(k); s.add(new String[]{kim,t}); if(o[1].equals("Yeni sohbet")) o[1]=baslik(s); while(s.size()>200) s.remove(0); yaz2("k_"+k,s); o[2]=Long.toString(System.currentTimeMillis()); l.remove(o); l.add(0,o); yaz2("konular",l); }
  /** Sohbetin adını yapay zekâ koyar. İlk iletilerde ve sonra ara ara istenir; elle değiştirilen ada dokunulmaz. null: isteme, "": daha adı yok */
  static String adIste(String k){ if(sabit(k)||p.getInt("a_"+k,0)==2) return null; int n=0; for(String[] x:sohbet(k)) if(x[0].equals("u")) n++; if(n>3&&n%6!=0&&p.getInt("a_"+k,0)==1) return null; if(p.getInt("a_"+k,0)==0) return ""; for(String[] x:konular()) if(x[0].equals(k)) return x[1]; return null; }
  static void otoAd(String k,String ad,boolean zeki){ ad=ad.replaceAll("[\"“”.]+"," ").replaceAll("\\s+"," ").trim(); if(ad.length()<2||p.getInt("a_"+k,0)==2) return; adYaz(k,kisa(ad)); if(zeki) yaz("a_"+k,1); }
  static void adla(String k,String ad){ if(ad.trim().isEmpty()) return; adYaz(k,ad); yaz("a_"+k,2); }
  private static void adYaz(String k,String ad){ ad=ad.trim(); if(ad.isEmpty()) return; List<String[]> l=konular(); for(String[] x:l) if(x[0].equals(k)) x[1]=ad.length()>40?ad.substring(0,40):ad; yaz2("konular",l); }
  static void sil(String k){ List<String[]> l=konular(); l.removeIf(x->x[0].equals(k)); yaz2("konular",l); p.edit().remove("k_"+k).remove("a_"+k).apply(); }
  /** Küçük pencere: son konuşmanın üstünden 6 saat geçtiyse yenisi başlar */
  static void tazele(boolean tam){ if(!tam&&sabit(simdi())) ac(""); List<String[]> l=konular(); String k=simdi(); for(String[] x:l) if(x[0].equals(k)&&System.currentTimeMillis()-Long.parseLong(x[2])>6*3600000L) ac(""); }

  static final int HAK=500; static String gun(){ Calendar c=Beyin.an(); return c.get(Calendar.YEAR)+"-"+c.get(Calendar.DAY_OF_YEAR); }
  /** Bugün kalan soru hakkı (gece yarısı yenilenir) */
  static int kalan(){ return p.getString("kalanGun","").equals(gun())?p.getInt("kalan",HAK):HAK; }
  static void kalan(int n){ yaz("kalan",Math.max(0,n)); yaz("kalanGun",gun()); }
  static int[] yer(String k){ String s=p.getString("yer_"+k,null); if(s==null) return null; String[] q=s.split(","); return new int[]{Integer.parseInt(q[0]),Integer.parseInt(q[1])}; }
}
