package com.zembo.maskot;
import java.util.*; import java.util.regex.*;
/** Oyun ekranında okunan satırlardan ne olduğunu çıkarır: "hain", "gorevli", "kazandi", "kaybetti" ya da null. En büyük yazı kazanır. */
final class Yazi {
  private static final Pattern HAIN=Pattern.compile("[il1|í]mpost[eo]r|sahtekar|shapeshifter|phantom|viper|şekil değiştir"),GOREV=Pattern.compile("crewmate|crevvmate|mürettebat|murettebat|tayfa|engineer|scientist|guardian angel|noisemaker|tracker|detective|mühendis|bilim insanı"),
    KAZAN=Pattern.compile("victory|zafer|you w[io]n|kazandın|kazandik|kazandık|level complete|bölüm tamam|seviye tamam|stage clear|tebrikler|winner"),KAYIP=Pattern.compile("defeat|yenilgi|game over|oyun bitti|kaybettin|you lose|you died|öldün|yenildin");
  static String bul(String oyun,List<Object[]> l,int boy){ String en=null; int h=0; boolean au=oyun.equals("com.innersloth.spacemafia");
    for(Object[] x:l){ String t=((String)x[0]).toLowerCase(Beyin.TR).replace('ı','i').trim(); int b=(Integer)x[1]; if(b<boy*.045||b<=h||t.length()>40) continue; String n=null;
      if(au){ if(HAIN.matcher(t).find()) n="hain"; else if(GOREV.matcher(t).find()) n="gorevli"; }
      if(n==null){ if(KAZAN.matcher(t).find()||KAZAN.matcher(((String)x[0]).toLowerCase(Beyin.TR)).find()) n="kazandi"; else if(KAYIP.matcher(t).find()||KAYIP.matcher(((String)x[0]).toLowerCase(Beyin.TR)).find()) n="kaybetti"; }
      if(n!=null){ en=n; h=b; } }
    return en; }
}
