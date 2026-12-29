package com.zembo.maskot;
import android.app.Activity; import android.graphics.Color; import android.media.*; import android.os.*; import android.view.*; import android.widget.*;
/** Uygulama ilk kez açılınca: kara ekran, bulut patlar, Zembo kendini tanıtır. Zembo'nun ses dosyası (138 MB) daha inmediği için sözleri uygulamanın içinde kayıtlı (res/raw/ilk1-4). */
final class Ilk extends FrameLayout {
  private final Handler h=new Handler(Looper.getMainLooper()); private MediaPlayer mp; private BalonView balon; private SahneView m,puf; private String anim="tut"; private int kare,s,cx,yer; private boolean bitti; private final Runnable son; private final Activity a;
  Ilk(Activity a,Runnable son){ super(a); this.a=a; this.son=son; setBackgroundColor(0xFF000000); setKeepScreenOn(true); }
  @Override protected void onSizeChanged(int w,int b,int ew,int eb){ if(m==null){ post(this::basla); return; } if(w!=ew||b!=eb) post(this::yerles); }
  private void olc(){ int W=getWidth(),H=getHeight(); s=Math.max(2,Math.min(W/110,H/170)); cx=W/2; yer=H*68/100; }
  private void yerles(){ olc(); m.olcek(s); puf.olcek(s*2); m.setX(cx-m.s.ax*s); m.setY(yer-m.s.ay*s); puf.setX(cx-puf.s.ax*s*2); puf.setY(yer-45*s-puf.s.h*s); if(balon!=null){ balon.setX(cx-balon.en()/2f); balon.setY(Math.max(0,yer-92*s-balon.boy())); } }
  private void basla(){ if(getWidth()==0||m!=null) return; olc(); m=new SahneView(a,"dur",s); puf=new SahneView(a,"puf",s*2); m.setVisibility(INVISIBLE); puf.setVisibility(INVISIBLE); addView(m,new LayoutParams(-2,-2)); addView(puf,new LayoutParams(-2,-2)); yerles(); oynat("tut");
    long t=1100; for(int i=0;i<5;i++){ final int q=i; h.postDelayed(()->{ puf.setVisibility(VISIBLE); puf.kare(q); if(q==0) Ses.cal("puf",1); if(q==2){ m.setVisibility(VISIBLE); tik.run(); } },t+i*130L); }
    h.postDelayed(()->puf.setVisibility(GONE),t+680); h.postDelayed(()->{ oynat("zipla"); Ses.cal("zipla"); },t+900);
    h.postDelayed(()->soz(0),t+1700); }
  private final Runnable tik=new Runnable(){ public void run(){ kare++; m.kare(anim.equals("dur")?kare%2:kare); h.postDelayed(this,anim.equals("zipla")?230:anim.equals("konus")?190:330); } };
  private void oynat(String q){ anim=q; kare=0; m.sahne(q); m.setX(cx-m.s.ax*s); m.setY(yer-m.s.ay*s); }
  private void soz(int i){ if(bitti) return; int[] R4={R.raw.ilk1,R.raw.ilk2,R.raw.ilk3,R.raw.ilk4}; String[] S={"Selam"+Beyin.adli()+"! Ben Zembo!","Kadraj falan değilim, kandırdım seni! Beni sana özel yaptılar.","Artık senin arkadaşınım. Ekranında gezeceğim, oyunlarına bakacağım, satranç da oynarız!","Ama önce birkaç izin lazım. Onları aç, hemen geleyim!"};
    if(balon!=null) removeView(balon); balon=null; if(i==4){ bitir(); return; }
    oynat(i==0?"selam":i==1?"gul":"konus"); final BalonView q=new BalonView(a,Math.max(3,Kareler.olcek(a,0)),Math.min(getWidth()*90/100,(int)(460*getResources().getDisplayMetrics().density))); q.yazi(S[i]); q.kx=q.en()/2; q.setX(cx-q.en()/2f); q.setY(Math.max(0,yer-92*s-q.boy())); addView(q,new LayoutParams(-2,-2)); balon=q; h.post(new Runnable(){ public void run(){ if(q.ilerle(1)) h.postDelayed(this,42); } });
    long sure=1200+S[i].length()*62L; try{ sus(); mp=MediaPlayer.create(a,R4[i]); if(mp!=null){ sure=Math.max(mp.getDuration()+650L,S[i].length()*42L+900); mp.start(); } }catch(Exception e){} h.postDelayed(()->soz(i+1),sure); }
  private void bitir(){ if(bitti) return; bitti=true; oynat("zipla"); Ses.cal("gun"); animate().alpha(0).setDuration(700).withEndAction(()->{ kapat(); son.run(); }); }
  private void sus(){ if(mp!=null) try{ mp.release(); }catch(Exception e){} mp=null; }
  void kapat(){ bitti=true; h.removeCallbacksAndMessages(null); sus(); if(getParent()!=null) ((ViewGroup)getParent()).removeView(this); }
}
