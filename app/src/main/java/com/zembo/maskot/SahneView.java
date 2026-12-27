package com.zembo.maskot;
import android.content.Context; import android.graphics.*; import android.view.View;
/** Bir sahnenin karelerini büyütülmüş piksellerle çizer; saat sahnesinde avuçların üstüne rakamları da koyar. */
class SahneView extends View {
  Kareler.Sahne s; int k,o; String saat; private final Rect r=new Rect(); private final Paint p=new Paint(); float opak=1;
  SahneView(Context c,String ad,int olcek){ super(c); s=Kareler.al(ad); o=olcek; p.setFilterBitmap(false); p.setAntiAlias(false); }
  void sahne(String ad){ if(!s.ad.equals(ad)){ s=Kareler.al(ad); k=0; requestLayout(); } invalidate(); }
  void olcek(int y){ if(o!=y){ o=y; requestLayout(); invalidate(); } }
  int en(){ return s.w*o; } int boy(){ return s.h*o; }
  void kare(int i){ i%=s.k.length; if(i!=k){ k=i; invalidate(); } }
  @Override protected void onMeasure(int a,int b){ setMeasuredDimension(en(),boy()); }
  @Override protected void onDraw(Canvas c){ if(k>=s.k.length) k=0; r.set(0,0,en(),boy()); p.setAlpha((int)(255*opak)); c.drawBitmap(s.k[k],null,r,p);
    if(saat!=null&&s.ad.equals("saat")){ int g=0; for(char q:saat.toCharArray()) g+=q==':'?4:11; g-=3; int x=s.rx-g/2,y=s.ry-(k==1?1:0);
      for(char q:saat.toCharArray()){ Bitmap b=Kareler.R.get(q); r.set((x-2)*o,(y-2)*o,(x-2+b.getWidth())*o,(y-2+b.getHeight())*o); c.drawBitmap(b,null,r,p); x+=q==':'?4:11; } } }
}
