package com.zembo.maskot;
import android.animation.*; import android.content.Context; import android.graphics.*; import android.view.*; import java.io.*; import java.util.*;
/** Satranç tahtası: dokun-dokun ya da sürükle. Çizim ve dokunma burada, kurallar Satr'da. */
final class Tahta extends View {
  interface Oyna { void oyna(int kare,int hedef); }
  private static final Map<String,Bitmap> TAS=new HashMap<>();
  static Bitmap tas(Context c,String set,int t){ String k=set+"/"+(t>0?"w":"b")+" PNBRQK".charAt(Math.abs(t)); Bitmap b=TAS.get(k); if(b==null) try(InputStream i=c.getAssets().open("tas/"+k+".webp")){ b=BitmapFactory.decodeStream(i); TAS.put(k,b); }catch(IOException e){ throw new RuntimeException(e); } return b; }
  static final int ACIK=0xFFEBECD0,KOYU=0xFF779556;
  Satr s; boolean ters,sira; Oyna oyna; int enCok; private int sec=-1,sb=-1,sh=-1,ipk=-1,iph=-1; private Set<Integer> hedef=new HashSet<>(); private int suruk=-1; private float px,py,ix,iy; private boolean secili; private int ank=-1; private float an; private int anT,yenen; private ValueAnimator va;
  private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG); private final RectF r=new RectF(); private final Path kirp=new Path(); private final float d;
  Tahta(Context c){ super(c); d=getResources().getDisplayMetrics().density; setContentDescription("Satranç tahtası"); }
  @Override protected void onMeasure(int a,int b){ int w=MeasureSpec.getSize(a),h=MeasureSpec.getMode(b)==MeasureSpec.UNSPECIFIED?w:MeasureSpec.getSize(b); int k=Math.min(w,Math.max(Math.round(150*d),Math.min(h-Math.round(100*d),enCok>0?enCok:Math.round(h*.6f)))); k-=k%8; setMeasuredDimension(k,k); }
  @Override protected void onSizeChanged(int w,int h,int a,int b){ kirp.reset(); kirp.addRoundRect(0,0,w,h,10*d,10*d,Path.Direction.CW); }
  void konum(Satr y,int kare,int gelen){ birak(); ipk=iph=-1; if(va!=null) va.cancel(); s=y; sb=kare; sh=gelen; invalidate(); }
  private void birak(){ sec=-1; suruk=-1; hedef.clear(); }
  void ipucu(int h){ birak(); ipk=h&63; iph=h>>6&63; invalidate(); }
  /** Taşı kaydırır. once: hamleden önce hedefte duran taş */
  void kaydir(int kare,int gelen,int once,Runnable bit){ if(va!=null) va.cancel(); ank=gelen; anT=kare; yenen=once; an=0; va=ValueAnimator.ofFloat(0,1); va.setDuration(230); va.setInterpolator(new android.view.animation.DecelerateInterpolator(1.4f)); va.addUpdateListener(q->{ an=(float)q.getAnimatedValue(); invalidate(); }); va.addListener(new AnimatorListenerAdapter(){ public void onAnimationEnd(Animator q){ ank=-1; invalidate(); if(bit!=null) bit.run(); } }); va.start(); }
  private float xi(int k){ int x=k%8; return (ters?7-x:x)*getWidth()/8f; } private float yi(int k){ int y=k/8; return (ters?7-y:y)*getHeight()/8f; }
  private void kareCiz(Canvas c,int k,int renk){ float b=getWidth()/8f; p.setColor(renk); c.drawRect(xi(k),yi(k),xi(k)+b,yi(k)+b,p); }
  private void tasCiz(Canvas c,int t,float x,float y,float b,int al){ p.setColor(0xFF000000); p.setAlpha(al); r.set(x,y,x+b,y+b); c.drawBitmap(tas(getContext(),Ayar.tas(),t),null,r,p); p.setAlpha(255); }
  @Override protected void onDraw(Canvas c){ if(s==null) return; float b=getWidth()/8f; c.save(); c.clipPath(kirp); for(int k=0;k<64;k++) kareCiz(c,k,(k%8+k/8)%2==0?ACIK:KOYU); if(sb>=0){ kareCiz(c,sb,0x80F5E642); kareCiz(c,sh,0x99F5E642); } if(ipk>=0){ kareCiz(c,ipk,0x992F7BF0); kareCiz(c,iph,0xBB2F7BF0); } if(sec>=0) kareCiz(c,sec,0x99F5E642);
    if(s.cekili()&&ank<0){ int k=s.sah(s.beyaz); p.setShader(new RadialGradient(xi(k)+b/2,yi(k)+b/2,b*.62f,new int[]{0xFFFF2A2A,0xCCE00000,0x00B00000},new float[]{0,.4f,1},Shader.TileMode.CLAMP)); p.setColor(-1); c.drawRect(xi(k),yi(k),xi(k)+b,yi(k)+b,p); p.setShader(null); }
    p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextSize(b*.19f); for(int i=0;i<8;i++){ int kx=ters?7-i:i,ky=ters?i:7-i; p.setColor((i+7)%2==0?KOYU:ACIK); p.setTextAlign(Paint.Align.RIGHT); c.drawText(""+(char)('a'+kx),(i+1)*b-b*.06f,8*b-b*.07f,p); p.setColor(i%2==0?KOYU:ACIK); p.setTextAlign(Paint.Align.LEFT); c.drawText(""+(ky+1),b*.05f,i*b+b*.2f,p); }
    for(int k=0;k<64;k++) if(s.b[k]!=0&&k!=ank) tasCiz(c,s.b[k],xi(k),yi(k),b,k==suruk?70:255);
    for(int k:hedef){ float x=xi(k)+b/2,y=yi(k)+b/2; p.setColor(0x38000000); if(s.b[k]==0) c.drawCircle(x,y,b*.16f,p); else { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(b*.085f); c.drawCircle(x,y,b*.45f,p); p.setStyle(Paint.Style.FILL); } }
    if(ank>=0){ if(yenen!=0&&an<.8f) tasCiz(c,yenen,xi(ank),yi(ank),b,255); tasCiz(c,s.b[ank],xi(anT)+(xi(ank)-xi(anT))*an,yi(anT)+(yi(ank)-yi(anT))*an,b,255); }
    if(suruk>=0&&s.b[suruk]!=0){ float g=b*1.5f; tasCiz(c,s.b[suruk],px-g/2,py-g*.72f,g,255); } c.restore(); }
  private int kareBul(float x,float y){ int a=(int)Math.floor(x*8/getWidth()),b=(int)Math.floor(y*8/getHeight()); if(a<0||a>7||b<0||b>7) return -1; return ters?(7-b)*8+7-a:b*8+a; }
  private void sec(int k){ sec=k; ipk=iph=-1; hedef.clear(); for(int h:s.olur()) if((h&63)==k) hedef.add(h>>6&63); }
  @Override public boolean onTouchEvent(MotionEvent e){ if(s==null||!sira||ank>=0) return true; int k=kareBul(e.getX(),e.getY()); switch(e.getActionMasked()){
      case MotionEvent.ACTION_DOWN: if(k<0) return true; if(sec>=0&&hedef.contains(k)){ int q=sec; birak(); invalidate(); oyna.oyna(q,k); return true; } if(s.b[k]!=0&&(s.b[k]>0)==s.beyaz){ secili=sec==k; sec(k); suruk=k; ix=px=e.getX(); iy=py=e.getY(); suruk=-1; aday=k; } else { birak(); aday=-1; } invalidate(); return true;
      case MotionEvent.ACTION_MOVE: if(aday<0) return true; px=e.getX(); py=e.getY(); if(suruk<0&&Math.hypot(px-ix,py-iy)>8*d) suruk=aday; invalidate(); return true;
      case MotionEvent.ACTION_UP: if(aday<0) return true; if(suruk>=0){ int q=suruk; suruk=-1; if(k>=0&&hedef.contains(k)){ birak(); surukle=true; oyna.oyna(q,k); surukle=false; } } else if(secili) birak(); aday=-1; invalidate(); return true;
      case MotionEvent.ACTION_CANCEL: suruk=-1; aday=-1; invalidate(); } return true; }
  private int aday=-1; boolean surukle;
}
