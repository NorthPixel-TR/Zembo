package com.zembo.maskot;
import android.content.Context; import android.graphics.*; import android.text.*; import android.view.View;
/** Piksel köşeli konuşma balonu. Yazı harf harf gelir. Kuyruk, balonun altında kx noktasındadır. */
class BalonView extends View {
  final int o; int kx; private StaticLayout d; private final TextPaint t=new TextPaint(Paint.ANTI_ALIAS_FLAG); private final Paint p=new Paint(); private String y=""; int n; private final int enc;
  BalonView(Context c,int olcek,int enCok){ super(c); o=olcek; enc=enCok; float m=c.getResources().getDisplayMetrics().scaledDensity; t.setTextSize(16.5f*m); t.setTypeface(Typeface.create("sans-serif-medium",0)); t.setColor(0xFF10152E); }
  void yazi(String s){ y=s; n=s.length(); int w=Math.min(enc-12*o,(int)Math.ceil(Layout.getDesiredWidth(s,t))+2); d=StaticLayout.Builder.obtain(s,0,s.length(),t,Math.max(w,10*o)).setLineSpacing(0,1.08f).build(); n=0; requestLayout(); invalidate(); }
  boolean ilerle(int kac){ if(n>=y.length()) return false; n=Math.min(y.length(),n+kac); invalidate(); return n<y.length(); }
  int en(){ int w=0; for(int i=0;i<d.getLineCount();i++) w=Math.max(w,(int)Math.ceil(d.getLineWidth(i))); return w+12*o; }
  int boy(){ return d.getHeight()+8*o+5*o; }
  @Override protected void onMeasure(int a,int b){ setMeasuredDimension(en(),boy()); }
  private void kut(Canvas c,int x0,int y0,int x1,int y1,int renk){ p.setColor(renk); c.drawRect(x0,y0,x1,y1,p); }
  private void govde(Canvas c,int i,int renk,int w,int h){ // köşeleri iki basamaklı kutu
    kut(c,(i+3)*o,i*o,w-(i+3)*o,h-i*o,renk); kut(c,(i+1)*o,(i+1)*o,w-(i+1)*o,h-(i+1)*o,renk); kut(c,i*o,(i+3)*o,w-i*o,h-(i+3)*o,renk); }
  @Override protected void onDraw(Canvas c){ int w=getWidth(),h=getHeight()-5*o,K=0xFF0C1030,B=0xFFFFFFFF; int x=Math.max(8*o,Math.min(w-8*o,kx))/o*o;
    govde(c,0,K,w,h); govde(c,1,B,w,h); kut(c,2*o,h-3*o,w-3*o,h-2*o,0xFFD6E0FA); 
    for(int i=0;i<4;i++){ kut(c,x-(4-i)*o,h-o+i*o,x+(4-i)*o,h+i*o,K); if(i<3) kut(c,x-(3-i)*o,h-o+i*o,x+(3-i)*o,h+i*o,i==0?0xFFD6E0FA:B); } kut(c,x-o,h+3*o,x+o,h+4*o,K);
    c.save(); c.translate(6*o,4*o); c.clipRect(0,0,w,d.getHeight()); if(n>=y.length()) d.draw(c); else { SpannableString s=new SpannableString(y); s.setSpan(new android.text.style.ForegroundColorSpan(0),n,y.length(),0); StaticLayout.Builder.obtain(s,0,s.length(),t,d.getWidth()).setLineSpacing(0,1.08f).build().draw(c); } c.restore(); }
}
