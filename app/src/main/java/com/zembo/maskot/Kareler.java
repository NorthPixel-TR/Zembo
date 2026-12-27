package com.zembo.maskot;
import android.content.Context; import android.graphics.*; import java.io.*; import java.util.*;
/** Piksel kareler (assets/kare). liste.txt: ad, kare sayısı, en, boy, ayak x, ayak y, rakam x, rakam y */
final class Kareler {
  static final class Sahne { String ad; Bitmap[] k; int w,h,ax,ay,rx,ry; }
  static final Map<String,Sahne> S=new HashMap<>(); static final Map<Character,Bitmap> R=new HashMap<>();
  private static Bitmap oku(Context c,String ad)throws IOException{ BitmapFactory.Options o=new BitmapFactory.Options(); o.inScaled=false; try(InputStream i=c.getAssets().open("kare/"+ad+".png")){ return BitmapFactory.decodeStream(i,null,o); } }
  static void kur(Context c){ try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getAssets().open("kare/liste.txt")))){ String l; while((l=r.readLine())!=null){ if(l.isEmpty()) continue; String[] q=l.split(" "); Sahne s=new Sahne(); s.ad=q[0]; int n=Integer.parseInt(q[1]); s.w=Integer.parseInt(q[2]); s.h=Integer.parseInt(q[3]); s.ax=Integer.parseInt(q[4]); s.ay=Integer.parseInt(q[5]); s.rx=Integer.parseInt(q[6]); s.ry=Integer.parseInt(q[7]); s.k=new Bitmap[n]; for(int i=0;i<n;i++) s.k[i]=oku(c,s.ad+"_"+i); S.put(s.ad,s); }
      for(char x='0';x<='9';x++) R.put(x,oku(c,"r_"+x)); R.put(':',oku(c,"r_iki")); }catch(IOException e){ throw new RuntimeException(e); } }
  static Sahne al(String ad){ return S.get(ad); }
  /** Bir pikselin ekranda kaç nokta olacağı: ekrana göre 1-6 */
  static int olcek(Context c,int boy){ float d=c.getResources().getDisplayMetrics().density; android.content.res.Configuration g=c.getResources().getConfiguration(); float k=(boy==0?.8f:boy==2?1.55f:1.12f)*(g.smallestScreenWidthDp>=600?1.3f:1f); return Math.max(1,Math.min(8,Math.round(d*k))); }
}
