package com.zembo.maskot;
import java.util.*; import java.util.regex.*;
/** "10 dakika sonra haber ver", "yarın 8'de ödevi hatırlat" gibi sözlerden zamanı ve notu çıkarır. Android'e bağlı değildir (JVM'de denenir). */
final class Zaman {
  long an; String not=""; boolean uyandir,sure; private Zaman(){}
  private static final Locale TR=new Locale("tr","TR"); private static final Map<String,Integer> S=new HashMap<>(),E=new HashMap<>();
  static { String[] e={"bire","ikiye","üçe","dörde","beşe","altıya","yediye","sekize","dokuza","ona"}; for(int i=0;i<10;i++) E.put(e[i],i+1); String[] b={"sıfır","bir","iki","üç","dört","beş","altı","yedi","sekiz","dokuz","on","on bir","on iki"}; for(int i=0;i<=10;i++) S.put(b[i],i); String[] o={"yirmi","otuz","kırk","elli"}; for(int i=0;i<4;i++) S.put(o[i],20+10*i); }
  static String duz(String s){ return " "+s.toLowerCase(TR).replaceAll("[?!.,’'\"]"," ").replaceAll("\\s+"," ").replace("hatirla","hatırla").replace("sayac","sayaç").replace("uyandir","uyandır").replace("yarin","yarın").trim()+" "; }
  static boolean ister(String t){ return Pattern.compile(" (hatırlat(ır mısın|ırmısın|sana|ıver)?|hatirlat|haber ver(ir misin|sene)?|sayaç|sayac|süre tut|sure tut|alarm|zamanlayıcı|zamanlayici|uyandır(ır mısın|sana)?|uyandir) ").matcher(t).find(); }
  /** Yazıyla sayıları rakama çevirir: "yirmi beş dakika" -> "25 dakika", "yedi buçukta" -> "7 buçukta", "sekizde" -> "8 de" */
  private static String rakam(String t){ StringBuilder o=new StringBuilder(" "); int top=-1; boolean onluk=false; for(String w:t.trim().split(" ")){ Integer n=S.get(w); String ek=""; if(n==null&&top<0&&o.toString().endsWith(" saat ")&&E.containsKey(w)){ o.append(E.get(w)).append(" e "); continue; }
      if(n==null){ Matcher m=Pattern.compile("(.+?)(de|da|te|ta)").matcher(w); if(m.matches()&&S.containsKey(m.group(1))&&(top>=0||o.toString().matches(".* (saat|sabah|akşam|aksam|gece|yarın|yarin|öğlen|oglen) ")||S.get(m.group(1))>=3&&S.get(m.group(1))!=10)){ n=S.get(m.group(1)); ek=m.group(2); } }
      if(n!=null){ if(onluk&&n>0&&n<10) top+=n; else { if(top>=0) o.append(top).append(' '); top=n; } onluk=n>=10&&n%10==0; if(!ek.isEmpty()){ o.append(top).append(' ').append(ek).append(' '); top=-1; onluk=false; } continue; }
      if(top>=0){ o.append(top).append(' '); top=-1; } onluk=false; o.append(w).append(' '); } if(top>=0) o.append(top).append(' '); return o.toString(); }
  /** Zaman yoksa null */
  static Zaman coz(String ham,Calendar simdi){ String t=duz(ham); if(!ister(t)) return null; t=rakam(t).replaceAll(" (\\d{1,2})(de|da|te|ta|ye|ya|e|a) "," $1 $2 "); Zaman z=new Zaman(); z.uyandir=t.contains(" uyandır")||t.contains(" uyandir");
    Matcher m=Pattern.compile(" (?:(\\d{1,4})( buçuk| bucuk)?|(yarım|yarim)) (saniye|sn|dakika|dakka|dk|saat)(?:ya|ye|lik|lık|a|e)?(?= )(?! kaç)").matcher(t); long ms=0; StringBuffer k=new StringBuffer();
    while(m.find()){ String b=m.group(4); double n=m.group(3)!=null?.5:Integer.parseInt(m.group(1))+(m.group(2)!=null?.5:0); ms+=(long)(n*(b.startsWith("s")&&!b.equals("saat")?1000:b.equals("saat")?3600000:60000)); m.appendReplacement(k," "); } m.appendTail(k);
    if(ms>0){ if(ms>7*864e5) return null; z.sure=true; z.an=simdi.getTimeInMillis()+ms; t=k.toString(); }
    else { m=Pattern.compile(" (saat )?(\\d{1,2})(?:[: ](\\d{2}))?( buçuk\\S*| bucuk\\S*)?( de| da| te| ta| ye| ya| e| a)?(?= )").matcher(t); boolean bul=false; int h=0,d=0;
      while(m.find()) if(m.group(1)!=null||m.group(3)!=null||m.group(4)!=null||m.group(5)!=null||t.substring(0,m.start()).matches(".* (sabah|akşam|aksam|gece|öğlen|öğle|oglen|ogle|yarın)")){ h=Integer.parseInt(m.group(2)); d=m.group(3)!=null?Integer.parseInt(m.group(3)):m.group(4)!=null?30:0; if(h>24||d>59) continue; bul=true; t=t.substring(0,m.start())+" "+t.substring(m.end()); break; }
      if(!bul) return null; boolean yarin=t.matches(".* (yarın|yarin) .*"),sabah=t.contains(" sabah"),ogle=t.matches(".* (öğle|ögle|ogle).*"),aksam=t.matches(".* (akşam|aksam|gece|ikindi).*"),gece=t.contains(" gece");
      if(h==24) h=0; Calendar c=(Calendar)simdi.clone(); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0); c.set(Calendar.MINUTE,d); if(yarin) c.add(Calendar.DAY_OF_MONTH,1);
      if(h<=12&&(aksam||ogle)){ if(h==12) h=gece?0:12; else if(!(gece&&h<6)) h+=12; } else if(yarin&&!sabah&&h>0&&h<6) h+=12;
      c.set(Calendar.HOUR_OF_DAY,h); boolean belli=h==12||yarin||sabah||aksam||ogle||h>12||h==0;
      if(!belli&&c.compareTo(simdi)<=0){ c.set(Calendar.HOUR_OF_DAY,h==12?0:h+12); if(h==12) c.add(Calendar.DAY_OF_MONTH,1); } while(c.compareTo(simdi)<=0){ if(!belli) c.set(Calendar.HOUR_OF_DAY,h); c.add(Calendar.DAY_OF_MONTH,1); } z.an=c.getTimeInMillis(); }
    t=t.replaceAll(" (hatırlat\\S*( mısın)?|hatirlat\\S*|haber ver\\S*( misin)?|sayaç|sayac|süre tut|sure tut|alarm\\S*|zamanlayıcı|zamanlayici|uyandır\\S*( mısın)?|uyandir\\S*)(?= )"," "); for(int i=0;i<2;i++) t=t.replaceAll(" (zembo|bana|beni|lütfen|lutfen|sonra\\S*|içinde|icinde|kur\\S*|yarın|yarin|sabah\\S*|akşam\\S*|aksam\\S*|gece|öğlen\\S*|öğle\\S*|bugün|bugun|diye|hadi|bir|tane|tam|de|da)(?= )"," ");
    t=t.replaceAll("\\s+"," ").trim(); if(t.length()>90) t=t.substring(0,90).trim(); z.not=t; return z; }
}
