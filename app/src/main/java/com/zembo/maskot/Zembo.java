package com.zembo.maskot;
import android.app.*; import android.content.*; import android.content.pm.*; import android.content.res.Configuration; import android.graphics.*; import android.os.*; import android.provider.Settings; import android.view.*; import android.widget.FrameLayout; import java.util.*;
/** Ekranda gezen Zembo. Kipler: serbest (gezer), sinema (video), oyun (konsol), uyku (yatak). ax, ay: ayaklarının bastığı nokta. */
public class Zembo extends Service {
  static Zembo ben; private WindowManager wm; private final Handler h=new Handler(Looper.getMainLooper()); private final Random z=Beyin.Z;
  private SahneView v; private WindowManager.LayoutParams lp; private int o,W,H,ax,ay; private String kip="serbest",anim="dur",paket=""; private boolean gozluk,gizli,ekran=true,uyanacak,sohbette,pufta; private int kare,adim; private long kapandi;
  private SahneView puf; private BalonView balon; private WindowManager.LayoutParams blp; private final List<View> dugme=new ArrayList<>(); private FrameLayout surpriz;

  static boolean izin(Context c){ return Settings.canDrawOverlays(c); }
  static void baslat(Context c,String is){ if(!izin(c)) return; try{ c.startForegroundService(new Intent(c,Zembo.class).putExtra("is",is)); }catch(Exception e){ android.util.Log.w("Zembo",e); } }
  @Override public IBinder onBind(Intent i){ return null; }
  @Override public void onCreate(){ super.onCreate(); ben=this; wm=(WindowManager)getSystemService(WINDOW_SERVICE); bildir(); olc(); int[] y=Ayar.yer("serbest"); ax=y!=null?y[0]*W/1000:W*3/4; ay=y!=null?y[1]*H/1000:H*86/100;
    IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF); f.addAction(Intent.ACTION_SCREEN_ON); f.addAction(Intent.ACTION_USER_PRESENT); f.addAction(Intent.ACTION_SHUTDOWN); registerReceiver(alici,f); h.postDelayed(()->Konus.indir(this,false),9000); h.postDelayed(()->Guncel.bak(this),20000); }
  @Override public int onStartCommand(Intent i,int a,int b){ bildir(); String is=i==null?null:i.getStringExtra("is"); if(!izin(this)){ stopSelf(); return START_NOT_STICKY; } Ayar.yaz("acik",true); boolean yeni=v==null;
    if("kapat".equals(is)){ Ayar.yaz("acik",false); stopSelf(); return START_NOT_STICKY; }
    if("gizle".equals(is)){ gizle(!gizli); return START_STICKY; } if(gizli&&is!=null) gizle(false);
    if("acilis".equals(is)){ uyanacak=true; if(!kilitli()) uyan(); else ekran=false; }
    else { ac(); if("saat".equals(is)) saat(); else if("uyku".equals(is)) uyku(); else if("surpriz".equals(is)) surpriz(); else if("selam".equals(is)||(yeni&&is==null&&i!=null)) h.postDelayed(()->{ Ses.cal("selam"); gecici("selam",2600,300); soyle("Selam"+Beyin.lakap()+"! Ben geldim!",true); },500); }
    return START_STICKY; }
  @Override public void onDestroy(){ h.removeCallbacksAndMessages(null); try{ unregisterReceiver(alici); }catch(Exception e){} balonKapat(); dugmeKapat(); sil(puf); sil(v); sil(surpriz); v=null; ben=null; super.onDestroy(); }
  private void sil(View w){ if(w!=null) try{ wm.removeView(w); }catch(Exception e){} }
  private boolean kilitli(){ return ((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked(); }
  boolean ekranAcik(){ return ekran; } boolean balonVar(){ return balon!=null; } String kip(){ return kip; } String anim(){ return anim; }

  private PendingIntent niyet(String is,int k){ return PendingIntent.getForegroundService(this,k,new Intent(this,Zembo.class).putExtra("is",is),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT); }
  private void bildir(){ NotificationManager n=getSystemService(NotificationManager.class); NotificationChannel k=new NotificationChannel("zembo","Zembo ekranda",NotificationManager.IMPORTANCE_LOW); k.setShowBadge(false); n.createNotificationChannel(k);
    Notification b=new Notification.Builder(this,"zembo").setSmallIcon(R.drawable.bildirim).setColor(0xFF5C8BFF).setContentTitle(gizli?"Zembo saklanıyor":"Zembo ekranda").setContentText("Dokun: ayarlar ve not defteri").setOngoing(true).setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Ana.class),PendingIntent.FLAG_IMMUTABLE))
      .addAction(new Notification.Action.Builder(null,"Saat kaç",niyet("saat",1)).build()).addAction(new Notification.Action.Builder(null,"Uyku vakti",niyet("uyku",2)).build()).addAction(new Notification.Action.Builder(null,gizli?"Çağır":"Gizle",niyet("gizle",3)).build()).build();
    if(Build.VERSION.SDK_INT>=34) startForeground(1,b,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE); else startForeground(1,b); }

  // ---- pencereler ----
  private void olc(){ if(Build.VERSION.SDK_INT>=30){ Rect r=wm.getMaximumWindowMetrics().getBounds(); W=r.width(); H=r.height(); } else { Point p=new Point(); wm.getDefaultDisplay().getRealSize(p); W=p.x; H=p.y; } o=Kareler.olcek(this,Ayar.boy()); }
  private int olcek(){ return kip.equals("oyun")?Math.max(1,o-1):o; }
  private WindowManager.LayoutParams pencere(int w,int b,boolean dokun){ WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,b,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS|(dokun?0:WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),PixelFormat.TRANSLUCENT); p.gravity=Gravity.TOP|Gravity.LEFT; if(Build.VERSION.SDK_INT>=28) p.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES; return p; }
  private boolean koy(View w,WindowManager.LayoutParams p){ try{ wm.addView(w,p); return true; }catch(Exception e){ return false; } }
  private void ac(){ if(v!=null||gizli) return; sohbette=Sohbet.acik||Ana.acik; olc(); v=new SahneView(this,anim,olcek()); lp=pencere(v.en(),v.boy(),true); v.setOnTouchListener(this::dokun); yer(); if(!koy(v,lp)){ v=null; return; } if(sohbette) v.setVisibility(View.GONE); dongu(); planla(); }
  private int us(){ return lp==null?0:lp.y; }
  /** Pencereyi ayak noktasına göre yerleştirir; geniş sahneler ekrandan taşmaz. */
  private void yer(){ if(v==null) return; int s=v.o; lp.width=v.en(); lp.height=v.boy(); lp.x=Math.max(0,Math.min(W-lp.width,ax-v.s.ax*s)); lp.y=Math.max(0,Math.min(H-lp.height,ay-v.s.ay*s)); if(v.isAttachedToWindow()) try{ wm.updateViewLayout(v,lp); }catch(Exception e){} }
  private void ciz(String a){ anim=a; kare=0; adim=0; if(v==null) return; v.saat=null; v.olcek(olcek()); v.sahne(a); v.kare(0); yer(); }

  // ---- hareket ----
  private String taban(){ switch(kip){ case "sinema": return gozluk?"sinemag":"sinema"; case "oyun": return "konsol"; case "uyku": return "uyu"; default: return "dur"; } }
  private static final int[] SIN={0,0,3,0,1,2,0,0,1,2,2,0,3,0},SMS={900,1300,140,1500,420,620,1400,800,420,520,520,1600,140,1100};
  private final Runnable tik=new Runnable(){ public void run(){ if(v==null||!ekran||sohbette) return; int s; adim++;
    switch(anim){ case "dur": if(kare==3||z.nextInt(6)>0){ kare=kare==0?1:0; s=620; } else { kare=3; s=130; } break;
      case "sinema": case "sinemag": { int i=adim%SIN.length; kare=SIN[i]; s=SMS[i]; if(kare==1&&z.nextInt(3)==0) Ses.cal("citir",.22f); break; }
      case "konsol": kare=adim%4; s=280; break; case "uyu": kare=adim%4; s=800; if(kare==1&&adim<34&&adim%8==1) Ses.cal("horla",.3f); break;
      case "yuru": case "yurul": kare=yolK%8; s=33; break; case "konus": kare=z.nextInt(4); s=190; break; case "gul": case "kahkaha": case "kahkahag": kare=adim%2; s=130; break; case "zipla": case "zafer": kare=adim%2; s=230; break; case "tut": kare=adim%2; s=170; break; case "esne": kare=adim<2?0:1+adim%2; s=430; break;
      default: kare=adim%v.s.k.length; s=330; }
    v.kare(kare); h.postDelayed(this,s); } };
  private void dongu(){ h.removeCallbacks(tik); h.postDelayed(tik,120); }
  private void oynat(String a){ ciz(a); dongu(); }
  private Runnable don; 
  /** a hareketini ms boyunca oynatır, sonra kipin kendi haline döner */
  private void gecici(String a,long ms,int yok){ dur(); oynat(a); don=()->{ don=null; oynat(taban()); planla(); }; h.postDelayed(don,ms); }
  private void dur(){ if(don!=null){ h.removeCallbacks(don); don=null; } h.removeCallbacks(yuru); h.removeCallbacks(plan); }
  /** Yürüyüş karesi zamana değil gidilen yola bağlı: bir turda (8 kare) gövde TUR piksel ilerler, basan ayak yerde kaymaz */
  private static final float TUR=4*6.4f*1.35f; private int yolK; private float yol; private int hedef; private final Runnable yuru=new Runnable(){ long son; public void run(){ if(v==null||!ekran||sohbette||!kip.equals("serbest")){ son=0; return; } long t=SystemClock.uptimeMillis(); float g=son==0||t-son>200?33:t-son; son=t; int d=Math.max(1,Math.round(getResources().getDisplayMetrics().density*.052f*g)); if(Math.abs(hedef-ax)<=d){ ax=hedef; yer(); son=0; oynat("dur"); planla(); return; } ax+=hedef>ax?d:-d; yol+=d; yolK=(int)(yol*8/(TUR*v.o)); yer(); h.postDelayed(this,30); } };
  private void yurut(int x){ int yari=40*v.o; hedef=Math.max(yari,Math.min(W-yari,x)); if(Math.abs(hedef-ax)<8*v.o){ planla(); return; } yol=0; yolK=0; oynat(hedef>ax?"yuru":"yurul"); h.post(yuru); }
  private long sonLaf=SystemClock.uptimeMillis();
  private void mektupBak(){ if(Claude.bekler()==0) return; Claude.bak(90000L,l->{ if(l.isEmpty()||v==null||!ekran||sohbette) return; Ses.cal("ding"); if(kip.equals("serbest")) gecici("zipla",1400,0); soyle("Claude cevap yazdı! Bana dokun, oku.",true); }); }
  private final Runnable plan=new Runnable(){ public void run(){ mektupBak(); if(v==null||!ekran||sohbette||gizli||balon!=null||pufta){ planla(); return; }
    if(kip.equals("serbest")){ int q=z.nextInt(100); long t=SystemClock.uptimeMillis(); if(t-sonLaf>(11+z.nextInt(8))*60000L){ sonLaf=t; soyle(laf(),false); } else if(q<58) yurut(ax+(z.nextBoolean()?1:-1)*(W*(15+z.nextInt(38))/100)); else if(q<72) gecici("dusun",2400,0); else if(q<82) gecici("zipla",1380,0); else if(q<91) gecici("selam",1900,0); else { Ses.cal("esne",.25f); gecici("esne",2300,0); } }
    else if(kip.equals("sinema")){ if(z.nextInt(3)==0){ gozluk=!gozluk; oynat(taban()); planla(); } else gul(); }
    else planla(); } };
  private void planla(){ h.removeCallbacks(plan); if(v==null||!ekran) return; int s=kip.equals("serbest")?8+z.nextInt(13):kip.equals("sinema")?38+z.nextInt(50):600; h.postDelayed(plan,s*1000L); }
  private String laf(){ List<String> d=Ayar.defter(); if(!d.isEmpty()&&z.nextInt(3)==0) for(String x:d) if(x.toLowerCase(Beyin.TR).startsWith("en sevdiği oyun ")) return x.substring(16)+" oynarsan beni de çağır, konsolum hazır!";
    String[] l={"Su içtin mi? Ben bulutum, bana hep su lazım!","Sıkılırsan bana dokun, fıkra anlatırım.","Az önce bir piksel gördüm, bana benziyordu.","Biraz gözlerini dinlendir istersen, pencereden uzağa bak.","Bugün en güzel ne oldu? Anlatsana!","Patlamış mısırım bitmek üzere, video açma bahanesi arıyorum.","Omuzların kambur olmasın, dik dur kaptan!","Burası çok geniş, bir tur atayım dedim."}; return l[z.nextInt(l.length)]; }
  private void gul(){ if(kip.equals("sinema")){ Ses.cal("gul",.6f); gecici(gozluk?"kahkahag":"kahkaha",1700,0); balonAc("HA HA HA!",1700); } else { Ses.cal("gul",.6f); if(kip.equals("serbest")) gecici("gul",1500,0); } }

  // ---- bulut: eşya gelirken ve giderken ----
  private void bulut(int merkezX,int merkezY,int en,Runnable orta){ sil(puf); int s=Math.max(olcek(),(int)Math.ceil(en*1.08/112)); puf=new SahneView(this,"puf",s); final SahneView p=puf; WindowManager.LayoutParams q=pencere(p.en(),p.boy(),false); q.x=merkezX-p.s.ax*s; q.y=merkezY-Math.round(p.s.h*.5f)*s; pufta=true; if(!koy(p,q)){ puf=null; pufta=false; orta.run(); return; } Ses.cal("puf",.6f);
    for(int i=0;i<5;i++){ final int k=i; h.postDelayed(()->{ p.kare(k); if(k==2) orta.run(); },i*95L); } h.postDelayed(()->{ sil(p); if(puf==p) puf=null; pufta=false; },5*95L+40); }
  private void kipDegis(String yeni,Runnable sonra){ dugmeKapat(); balonKapat(); dur(); Kareler.Sahne eski=Kareler.al(anim); String ek=kip; kip=yeni; String t=yeni.equals("oyun")?"tak":taban(); Kareler.Sahne n=Kareler.al(taban());
    if(!ek.equals(yeni)){ int[] y=Ayar.yer(yeni.equals("oyun")?paket:yeni); if(yeni.equals("oyun")||yeni.equals("sinema")||yeni.equals("uyku")){ if(!ek.equals("oyun")&&!ek.equals("sinema")&&!ek.equals("uyku")){ eskiX=ax; eskiY=ay; } if(y!=null){ ax=y[0]*W/1000; ay=y[1]*H/1000; } else if(yeni.equals("oyun")&&W>H){ ax=W/2+n.w*olcek()/4; ay=H*96/100; } } else if(eskiX>0){ ax=Math.min(eskiX,W); ay=Math.min(eskiY,H); eskiX=0; } }
    if(v==null){ ac(); if(sonra!=null) sonra.run(); return; }
    int s=olcek(); int sol=Math.max(0,Math.min(W-n.w*s,ax-n.ax*s)),ust=Math.max(0,Math.min(H-n.h*s,ay-n.ay*s)); bulut(sol+n.w*s/2,ust+n.h*s/2,Math.max(n.w*s,n.h*s*112/90),()->{ oynat(t); planla(); if(sonra!=null) sonra.run(); }); }
  private int eskiX,eskiY;

  // ---- konuşma ----
  void soyle(String t,boolean sesli){ if(v==null||!ekran) return; boolean s=sesli&&Ses.soyle(t); balonAc(t,Math.max(3600,1900+t.length()*(s?88:78))); if(kip.equals("serbest")&&!anim.equals("selam")&&!anim.equals("saat")&&!anim.equals("gul")&&!anim.equals("zipla")){ dur(); oynat("konus"); } }
  private final Runnable harf=new Runnable(){ public void run(){ if(balon!=null&&balon.ilerle(2)) h.postDelayed(this,34); } };
  private final Runnable balonBitti=new Runnable(){ public void run(){ if(Ses.konusuyor()&&balon!=null&&SystemClock.uptimeMillis()-balonAn<25000){ h.postDelayed(this,300); return; } balonKapat(); if(anim.equals("konus")){ oynat(taban()); } planla(); } }; private long balonAn;
  private void balonAc(String t,long ms){ balonKapat(); dugmeKapat(); if(v==null) return; int s=Math.max(2,Math.min(3,o)); balon=new BalonView(this,s,Math.min(W*88/100,Math.round(330*getResources().getDisplayMetrics().density))); balon.yazi(t); int bw=balon.en(),bh=balon.boy();
    int yk=v.s.ay*v.o; if(kip.equals("serbest")&&ay-yk-bh<0){ ay=Math.min(H,yk+bh); } yer(); int bas=basX(); blp=pencere(bw,bh,true); blp.x=Math.max(4,Math.min(W-bw-4,bas-bw/2)); blp.y=Math.max(0,basY()-bh+2*v.o); balon.kx=bas-blp.x; balon.setOnClickListener(q->{ Ses.sus(); h.removeCallbacks(balonBitti); balonKapat(); if(anim.equals("konus")) oynat(taban()); planla(); }); if(!koy(balon,blp)){ balon=null; return; } if(sohbette) balon.setVisibility(View.GONE); balonAn=SystemClock.uptimeMillis(); h.post(harf); h.postDelayed(balonBitti,ms); }
  private int basX(){ int s=v.o; return lp.x+(kip.equals("uyku")?54*s:v.s.ax*s); }
  private int basY(){ int s=v.o; return lp.y+(kip.equals("serbest")?Math.max(0,v.s.ay-91)*s:0); }
  void balonKapat(){ h.removeCallbacks(harf); h.removeCallbacks(balonBitti); if(balon!=null){ sil(balon); balon=null; } }

  // ---- dokunma ----
  private float ix,iy; private int bx,by; private boolean surukle; private long inis;
  private boolean dokun(View w,MotionEvent e){ switch(e.getActionMasked()){
    case MotionEvent.ACTION_DOWN: ix=e.getRawX(); iy=e.getRawY(); bx=ax; by=ay; surukle=false; inis=SystemClock.uptimeMillis(); return true;
    case MotionEvent.ACTION_MOVE: { float dx=e.getRawX()-ix,dy=e.getRawY()-iy; if(!surukle&&Math.hypot(dx,dy)>ViewConfiguration.get(this).getScaledTouchSlop()){ surukle=true; dugmeKapat(); balonKapat(); dur(); bx=lp.x+v.s.ax*v.o; by=lp.y+v.s.ay*v.o; if(kip.equals("serbest")){ oynat("tut"); Ses.cal("zipla",.4f); } } if(surukle){ ax=Math.max(20*v.o,Math.min(W-20*v.o,Math.round(bx+dx))); ay=Math.max(v.s.ay*v.o,Math.min(H,Math.round(by+dy))); yer(); } return true; }
    case MotionEvent.ACTION_CANCEL: case MotionEvent.ACTION_UP: if(surukle){ surukle=false; ax=lp.x+v.s.ax*v.o; ay=lp.y+v.s.ay*v.o; Ayar.yaz("yer_"+(kip.equals("oyun")?paket:kip),ax*1000/W+","+ay*1000/H); if(kip.equals("serbest")) gecici("zipla",700,0); else planla(); } else if(e.getActionMasked()==MotionEvent.ACTION_UP) dokundu(); return true; } return false; }
  private long sonDokun; private void dokundu(){ long t=SystemClock.uptimeMillis(); boolean cift=t-sonDokun<420; sonDokun=t; if(kip.equals("uyku")){ uyan(); return; } if(cift){ dugmeKapat(); gul(); balonAc("Hihihi, gıdıklanıyorum!",1700); return; } if(!dugme.isEmpty()){ dugmeKapat(); return; } Ses.cal("dokun"); balonKapat(); if(kip.equals("serbest")) gecici("zipla",460,0); dugmeAc(); }
  private void dugmeAc(){ Konus.isin(this); int s=Math.max(2,Math.round(getResources().getDisplayMetrics().density*50/33)),b=33*s,x=basX(),y=basY()-b-2*v.o; if(y<0) y=Math.min(H-b,lp.y+lp.height); String[] ad={"dyaz","dkonus"};
    for(int i=0;i<2;i++){ final boolean ses=i==1; SahneView d=new SahneView(this,ad[i],s); d.setContentDescription(ses?"Zembo ile konuş":"Zembo'ya yaz"); WindowManager.LayoutParams p=pencere(d.en(),d.boy(),true); int sol=Math.max(4,Math.min(W-2*b-3*s-4,x-b-s)); p.x=sol+i*(b+3*s); p.y=y; d.setOnClickListener(q->{ dugmeKapat(); Ses.cal("dokun"); sohbet(ses); }); if(koy(d,p)) dugme.add(d); } h.postDelayed(dugmeBitti,4500); }
  private final Runnable dugmeBitti=this::dugmeKapat; private void dugmeKapat(){ h.removeCallbacks(dugmeBitti); for(View d:dugme) sil(d); dugme.clear(); }
  private void sohbet(boolean ses){ if(Claude.yeni()){ startActivity(new Intent(this,Tam.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("claude",true)); return; } if(kip.equals("uyku")||aciliyor) return; aciliyor=true; h.postDelayed(()->Goz.bir(b->{ aciliyor=false; Sohbet.gorulen=b; startActivity(new Intent(this,Sohbet.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("ses",ses).putExtra("oyun",b==null||!oyunda()?"":paket)); }),90); } private boolean aciliyor;
  /** Sohbet penceresi açıkken Zembo orada durur, ekrandaki saklanır. */
  void sohbette(){ boolean a=Sohbet.acik||Ana.acik; if(sohbette==a) return; sohbette=a; if(v==null) return; balonKapat(); dugmeKapat(); v.setVisibility(a?View.GONE:View.VISIBLE); if(!a){ oynat(taban()); planla(); } else dur(); }
  void gizle(boolean g){ gizli=g; if(g){ dur(); balonKapat(); dugmeKapat(); sil(v); v=null; Ses.sus(); if(Goz.ben!=null) Goz.ben.izle(null); } else { kip="serbest"; anim="dur"; ac(); if(v!=null){ v.setVisibility(View.INVISIBLE); bulut(ax,ay-45*v.o,90*v.o,()->{ if(v!=null&&!sohbette) v.setVisibility(View.VISIBLE); }); } } bildir(); }
  void boyDegisti(){ olc(); if(v!=null){ v.olcek(olcek()); yer(); } }

  // ---- isteklere göre gösteriler ----
  void saat(){ if(v==null) ac(); if(v==null) return; String s=Beyin.saat(); boolean esya=!kip.equals("serbest"); Runnable g=()->{ dur(); ciz("saat"); v.saat=s; v.invalidate(); dongu(); Ses.cal("ding",.5f); soyle(Beyin.saatSoz(),true); don=()->{ don=null; if(esya) bulutla(()->oynat(taban())); else oynat(taban()); planla(); }; h.postDelayed(don,6500); }; if(esya) bulutla(g); else g.run(); }
  private void bulutla(Runnable r){ if(v==null){ return; } bulut(lp.x+lp.width/2,lp.y+lp.height/2,Math.max(lp.width,lp.height*112/90),r); }
  /** Vakti gelen hatırlatma: ekran açıksa balonla ve sesle söyler (bildirim ayrıca çıkar) */
  void hatirlat(String t){ if(v==null||!ekran||sohbette||pufta) return; Ses.cal("ding"); if(kip.equals("serbest")) gecici("zipla",1400,0); soyle(t,true); }
  void yap(Beyin.Cevap c){ if(c.is==null) return; if(c.is.equals("saat")) h.postDelayed(this::saat,250); else if(c.is.equals("uyku")) h.postDelayed(this::uyku,250); else if(c.is.equals("gizle")) h.postDelayed(()->gizle(true),900); }
  void uyku(){ if(v==null) ac(); if(v==null||kip.equals("uyku")) return; kipDegis("uyku",()->{ Ses.cal("ninni",.45f); h.postDelayed(()->{ if(kip.equals("uyku")) soyle("İyi geceler"+Beyin.lakap()+"! Tatlı rüyalar.",true); },500); h.postDelayed(()->{ if(kip.equals("uyku")&&ekran&&Goz.ben!=null) Goz.ben.gucAc(); },5200); }); }
  private long gucAn; void gucMenusu(){ if(gizli||sohbette||kip.equals("uyku")||v==null||SystemClock.uptimeMillis()-gucAn<1500) return; gucAn=SystemClock.uptimeMillis(); kipDegis("uyku",()->balonAc("İyi geceler"+Beyin.adli()+"!",2600)); h.postDelayed(kapanmadi,14000); }
  private final Runnable kapanmadi=()->{ if(kip.equals("uyku")&&ekran) uyan(); };
  void uyan(){ uyanacak=false; h.removeCallbacks(kapanmadi); if(gizli) return; ekran=true; if(v==null){ kip="uyku"; anim="uyu"; ac(); if(v==null) return; } if(!kip.equals("uyku")){ kip="uyku"; } balonKapat(); dugmeKapat(); dur(); ciz("uyu"); h.removeCallbacks(tik); h.postDelayed(()->{ if(!kip.equals("uyku")||v==null) return; ciz("uyan"); h.removeCallbacks(tik); h.postDelayed(()->{ if(v!=null&&anim.equals("uyan")){ v.kare(1); Ses.cal("esne",.4f); } },900); h.postDelayed(()->{ if(v!=null&&anim.equals("uyan")){ v.kare(2); Ses.cal("gun",.5f); String sl=Beyin.selam()+Beyin.lakap()+"!"; balonAc(sl,3000); Ses.soyle(sl); } },2300); h.postDelayed(()->{ if(kip.equals("uyku")){ String p=paket; paket=""; kipDegis("serbest",null); if(!p.isEmpty()) uygulama(p); } },5600); },1100); }

  // ---- telefonda olanlar ----
  private final BroadcastReceiver alici=new BroadcastReceiver(){ public void onReceive(Context c,Intent i){ switch(i.getAction()){
    case Intent.ACTION_SHUTDOWN: Ayar.yaz("uyudu",true); break;
    case Intent.ACTION_SCREEN_OFF: ekran=false; Guncel.bak(Zembo.this); h.postDelayed(()->{ if(!ekran) Guncel.sessiz(Zembo.this); },15000); kapandi=SystemClock.elapsedRealtime(); dur(); h.removeCallbacks(tik); balonKapat(); dugmeKapat(); Ses.sus(); if(kip.equals("uyku")) uyanacak=true; break;
    default: if(kilitli()) return; if(ekran) return; ekran=true; h.postDelayed(()->Konus.indir(Zembo.this,false),20000); if(Ayar.p.getBoolean("surpriz",false)){ Ayar.yaz("surpriz",false); uyanacak=false; kip="serbest"; h.postDelayed(Zembo.this::surpriz,700); return; } if(uyanacak||(kapandi>0&&SystemClock.elapsedRealtime()-kapandi>3*3600000L)) uyan(); else { oynat(taban()); planla(); h.postDelayed(Zembo.this::mektupBak,3000); } } } };
  private static final Set<String> VIDEO=new HashSet<>(Arrays.asList("com.zhiliaoapp.musically","com.zhiliaoapp.musically.go","com.ss.android.ugc.trill","com.ss.android.ugc.aweme","com.instagram.android","com.amazon.avod.thirdpartyclient","org.videolan.vlc","com.mxtech.videoplayer.ad","com.google.android.videos"));
  private static boolean video(String p){ return VIDEO.contains(p)||(p.contains("youtube")&&!p.contains("music"))||p.contains("netflix")||p.contains("disneyplus")||p.contains("tabii")||p.contains("exxen")||p.contains("blutv")||p.contains("twitch")||p.contains("puhutv"); }
  private final Runnable bakPaket=new Runnable(){ public void run(){ String p=paket; if(kip.equals("uyku")||gizli) return; if(v==null||sohbette||pufta||surpriz!=null){ h.postDelayed(this,700); return; } String y=video(p)?"sinema":Goz.oyunMu(Zembo.this,p)?"oyun":"serbest"; if(Goz.ben!=null) Goz.ben.izle(y.equals("oyun")?p:null); if(y.equals(kip)&&(!y.equals("oyun")||p.equals(sonOyun))) return; sonOyun=y.equals("oyun")?p:"";
    if(y.equals("sinema")){ gozluk=z.nextInt(3)==0; kipDegis(y,()->h.postDelayed(()->{ if(kip.equals("sinema")) soyle(sec("Oo video mu? Mısırım hazır!","Işıklar kapansın, film başlıyor!","Kay biraz, ben de izleyeceğim!","Mısır var, isteyen var mı?"),true); },700)); }
    else if(y.equals("oyun")) kipDegis(y,()->{ h.removeCallbacks(tik); for(int i=0;i<4;i++){ final int k=i; h.postDelayed(()->{ if(kip.equals("oyun")&&anim.equals("tak")){ v.kare(k); if(k==1||k==2) Ses.cal("tak",.5f); if(k==3) Ses.cal("konsol",.4f); } },k*620L); } h.postDelayed(()->{ if(kip.equals("oyun")&&anim.equals("tak")) bulutla(()->{ if(!kip.equals("oyun")) return; oynat("konsol"); planla(); h.postDelayed(()->{ if(kip.equals("oyun")) soyle(oyunSoz(p),true); },500); }); },2700); });
    else kipDegis("serbest",null); } }; private String sonOyun="";
  /** Önde duran uygulamanın adı; ana ekransa "", bilinmiyorsa null */
  String acikAd(){ if(paket.isEmpty()) return null; ResolveInfo r=getPackageManager().resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),PackageManager.MATCH_DEFAULT_ONLY); if(r!=null&&paket.equals(r.activityInfo.packageName)) return ""; try{ PackageManager pm=getPackageManager(); return pm.getApplicationLabel(pm.getApplicationInfo(paket,0)).toString(); }catch(Exception e){ return null; } }
  boolean oyunda(){ return !paket.isEmpty()&&Goz.oyunMu(this,paket); } boolean videoda(){ return video(paket); } String paket(){ return paket; }
  void oyunSay(boolean a){ Ayar.yaz("oyun_"+paket,a); h.removeCallbacks(bakPaket); h.postDelayed(bakPaket,900); }
  void uygulama(String p){ if(p.equals(paket)&&!kip.equals("uyku")){ String y=video(p)?"sinema":Goz.oyunMu(this,p)?"oyun":"serbest"; if(y.equals(kip)||gizli||(Build.VERSION.SDK_INT>=29&&h.hasCallbacks(bakPaket))) return; } paket=p; if(kip.equals("uyku")) return; h.removeCallbacks(bakPaket); h.postDelayed(bakPaket,900); }
  private String sec(String... l){ return l[z.nextInt(l.length)]; }
  private String oyunSoz(String p){ String q=p.toLowerCase(Locale.ROOT); if(q.equals("com.innersloth.spacemafia")) return "Oo Among Us! Bakalım bu sefer kimiz?"; if(q.startsWith("com.earthkwak")||q.contains("superbear")) return "Oo hadi ayıları kurtaralım!"; if(q.contains("minecraft")) return "Oo Minecraft! Elmas bulursak yarısı benim."; if(q.contains("roblox")) return "Oo Roblox! Bugün hangi dünyadayız?"; if(q.contains("brawlstars")) return "Oo Brawl Stars! Çalıların arkası benim."; if(q.contains("subwaysurf")) return "Koş koş koş! Arkanda polis var!";
    if(q.contains("clash")) return "Oo savaş zamanı! Kuleler bende."; if(q.contains("pubg")||q.contains("tencent.ig")||q.contains("freefire")) return "Ben arkanı kollarım, sen önüne bak!"; if(q.contains("chess")||q.contains("satranc")) return "Oo satranç! Şah mat edelim onları."; String ad=""; try{ PackageManager pm=getPackageManager(); ad=pm.getApplicationLabel(pm.getApplicationInfo(p,0)).toString(); }catch(Exception e){} return ad.isEmpty()||ad.length()>24?"Oo oyun vakti! Konsolum hazır.":sec("Oo "+ad+"! Hadi oynayalım.","Konsolu bağladım, "+ad+" başlasın!"); }
  private String sonYazi; private long sonYaziAn;
  void oyunYazisi(String p,String n){ long t=SystemClock.uptimeMillis(); if(n==null){ if(t-sonYaziAn>9000) sonYazi=null; return; } if(n.equals(sonYazi)){ sonYaziAn=t; return; } sonYazi=n; sonYaziAn=t; if(!kip.equals("oyun")||v==null||!anim.equals("konsol")) return;
    switch(n){ case "hain": soyle("Oo hadi adamları yenelim!",true); break; case "gorevli": soyle("Oo hadi görevlerimizi yapalım!",true); break; case "kazandi": Ses.cal("zafer",.5f); gecici("zafer",3200,0); soyle(sec("Kazandık! Harikasın"+Beyin.lakap()+"!","Oley! Biz bir numarayız!"),true); break; case "kaybetti": soyle(sec("Olsun, bir dahakine alırız!","Şanssızlık! Hadi bir daha."),true); } }
  @Override public void onConfigurationChanged(Configuration c){ super.onConfigurationChanged(c); int w=W,b=H; h.postDelayed(()->{ olc(); if(w==W&&b==H) return; ax=ax*W/Math.max(1,w); ay=ay*H/Math.max(1,b); balonKapat(); dugmeKapat(); if(kip.equals("oyun")&&Ayar.yer(paket)==null){ ax=W/2; ay=H*96/100; } if(v!=null){ v.olcek(olcek()); yer(); } },250); }

  // ---- ilk karşılaşma sürprizi ----
  void surpriz(){ if(surpriz!=null) return; olc(); dur(); balonKapat(); dugmeKapat(); sil(v); v=null; ekran=true; kip="serbest"; anim="dur"; final FrameLayout f=new FrameLayout(this); surpriz=f; f.setBackgroundColor(0xFF080A18); f.setAlpha(0); WindowManager.LayoutParams p=pencere(W,H,true); if(!koy(f,p)){ surpriz=null; ac(); return; }
    final int s=Math.max(2,Math.min(W/110,H/170)); final SahneView m=new SahneView(this,"dur",s),b=new SahneView(this,"puf",s*2); final int cx=W/2,yer=H*66/100; m.setVisibility(View.INVISIBLE); f.addView(m,new FrameLayout.LayoutParams(-2,-2)); f.addView(b,new FrameLayout.LayoutParams(-2,-2)); b.setVisibility(View.INVISIBLE); b.setX(cx-b.s.ax*s*2); b.setY(yer-45*s-b.s.h*s); f.animate().alpha(1).setDuration(1300);
    final BalonView[] y={null}; final Runnable[] oyn={null}; final String[] a={"dur"}; final int[] k={0}; oyn[0]=()->{ if(surpriz!=f) return; k[0]++; m.kare(a[0].equals("dur")?k[0]%2:k[0]); h.postDelayed(oyn[0],a[0].equals("zipla")?230:a[0].equals("konus")?190:330); };
    java.util.function.Consumer<String> an=q->{ a[0]=q; k[0]=0; m.sahne(q); m.setX(cx-m.s.ax*s); m.setY(yer-m.s.ay*s); }; an.accept("tut");
    java.util.function.Consumer<String> de=t->{ if(y[0]!=null) f.removeView(y[0]); if(t==null){ y[0]=null; return; } BalonView q=new BalonView(this,Math.max(3,o),W*90/100); q.yazi(t); q.kx=q.en()/2; q.setX(cx-q.en()/2f); q.setY(Math.max(0,yer-92*s-q.boy())); f.addView(q,new FrameLayout.LayoutParams(-2,-2)); y[0]=q; Runnable hr=new Runnable(){ public void run(){ if(q.ilerle(1)) h.postDelayed(this,38); } }; h.post(hr); Ses.soyle(t); };
    long t=1900; for(int i=0;i<5;i++){ final int q=i; h.postDelayed(()->{ b.setVisibility(View.VISIBLE); b.kare(q); if(q==0) Ses.cal("puf",1); if(q==2){ m.setVisibility(View.VISIBLE); oyn[0].run(); } },t+i*130L); } h.postDelayed(()->b.setVisibility(View.GONE),t+680);
    h.postDelayed(()->{ an.accept("zipla"); Ses.cal("zipla"); },t+1300); h.postDelayed(()->{ an.accept("selam"); Ses.cal("selam"); de.accept("Selam"+Beyin.adli()+"!"); },t+2300); h.postDelayed(()->{ an.accept("konus"); de.accept("Ben Zembo! Beni sana özel yaptılar."); },t+5000); h.postDelayed(()->de.accept("Artık telefonunda yaşıyorum. Bana dokun, konuşalım!"),t+9000);
    h.postDelayed(()->{ an.accept("zipla"); de.accept(null); Ses.cal("gun"); f.animate().alpha(0).setDuration(900).withEndAction(()->{ sil(f); surpriz=null; ax=W*3/4; ay=H*86/100; ac(); if(v!=null){ v.setVisibility(View.INVISIBLE); bulut(ax,ay-45*v.o,90*v.o,()->{ if(v!=null&&!sohbette) v.setVisibility(View.VISIBLE); }); } }); },t+14200); }
}
