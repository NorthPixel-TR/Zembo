package com.zembo.maskot;
import android.Manifest; import android.app.Activity; import android.content.*; import android.content.pm.PackageManager; import android.graphics.*; import android.graphics.drawable.*; import android.os.*; import android.speech.*; import android.text.InputType; import android.view.*; import android.view.inputmethod.*; import android.widget.*; import java.util.*; import static com.zembo.maskot.Renk.*;
/** Altta açılan sohbet: yazarak ya da konuşarak. Zembo pencerenin üstünde durur. */
public class Sohbet extends Activity {
  final Handler h=new Handler(Looper.getMainLooper()); SahneView z; LinearLayout kutucuk; private ImageView gonD; private boolean dolu,gece; LinearLayout liste; ScrollView kay; EditText yazi; private SpeechRecognizer sr; private boolean dinliyor; boolean bekliyor; static boolean acik; private static Sohbet on; TextView son; private String hareket="dur"; private int adim,sira; float d;
  boolean tam(){ return false; }
  int dp(float x){ return Math.round(x*d); }
  static GradientDrawable kutu(int renk,int cizgi,float yari,int kal){ GradientDrawable g=new GradientDrawable(); g.setColor(renk); g.setCornerRadius(yari); if(kal>0) g.setStroke(kal,cizgi); return g; }
  @Override protected void onCreate(Bundle b){ Renk.kur(this,!tam()); gece=GECE; super.onCreate(b); d=getResources().getDisplayMetrics().density; setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC); Ayar.tazele(tam()); kur(); Konus.isin(this);
    h.post(tik); basla(getIntent()); }
  void kur(){
    FrameLayout kok=new FrameLayout(this); kok.setOnClickListener(x->finish()); kok.setFitsSystemWindows(true);
    LinearLayout dis=new LinearLayout(this); dis.setOrientation(LinearLayout.VERTICAL); dis.setGravity(Gravity.CENTER_HORIZONTAL); int en=Math.min(dp(620),getResources().getDisplayMetrics().widthPixels); kok.addView(dis,new FrameLayout.LayoutParams(en,-1,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL)); dis.setOnClickListener(x->finish());
    View bos=new View(this); dis.addView(bos,new LinearLayout.LayoutParams(1,0,.62f)); int o=Math.max(1,Kareler.olcek(this,0)); z=new SahneView(this,"dur",o); LinearLayout.LayoutParams zp=new LinearLayout.LayoutParams(-2,-2); zp.bottomMargin=-7*o; dis.addView(z,zp); z.setElevation(dp(8)); z.setOnClickListener(x->{ hareket("gul"); Ses.cal("gul",.6f); h.postDelayed(()->{ if(hareket.equals("gul")) hareket("dur"); },1500); });
    LinearLayout s=new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); GradientDrawable g=kutu(KART,CIZGI,0,dp(1)); g.setCornerRadii(new float[]{dp(26),dp(26),dp(26),dp(26),0,0,0,0}); s.setBackground(g); s.setPadding(dp(12),dp(14),dp(12),dp(10)); s.setClickable(true); dis.addView(s,new LinearLayout.LayoutParams(-1,0,1f));
    LinearLayout bas=new LinearLayout(this); bas.setGravity(Gravity.CENTER_VERTICAL); TextView gec=metin("Eski konuşmalar",15,SOLUK); gec.setPadding(dp(4),dp(6),dp(12),dp(6)); gec.setOnClickListener(x->{ startActivity(new Intent(this,Tam.class).putExtra("liste",true)); finish(); }); bas.addView(gec,new LinearLayout.LayoutParams(0,-2,1)); ImageView buy=ikon(R.drawable.i_buyut,YAZI,HAP,36,"Tam ekran"); buy.setOnClickListener(x->{ startActivity(new Intent(this,Tam.class).putExtra("yazi",yazi.getText().toString())); finish(); }); bas.addView(buy); s.addView(bas,new LinearLayout.LayoutParams(-1,-2));
    kay=new ScrollView(this); kay.setVerticalScrollBarEnabled(false); liste=new LinearLayout(this); liste.setOrientation(LinearLayout.VERTICAL); liste.setGravity(Gravity.BOTTOM); kay.setFillViewport(true); kay.addView(liste,new ViewGroup.LayoutParams(-1,-2)); s.addView(kay,new LinearLayout.LayoutParams(-1,0,1)); kay.addOnLayoutChangeListener((v,a,c,e,f,a1,c1,e1,f1)->{ if(f-c!=f1-c1) alta(); });
    HorizontalScrollView hs=new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false); LinearLayout cip=new LinearLayout(this); hs.addView(cip); for(String t:new String[]{"Saat kaç?","Satranç","Fıkra anlat","Claude","Canım sıkıldı","Uyku vakti"}){ TextView c=metin(t,14.5f,YAZI); c.setBackground(basili(HAP,kose(dp(20)))); c.setPadding(dp(14),dp(9),dp(14),dp(9)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.rightMargin=dp(8); cip.addView(c,p); c.setOnClickListener(x->{ if(t.equals("Claude")) claudeAc(); else if(t.equals("Satranç")) satrancAc(); else gonder(t); }); } LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(8); s.addView(hs,hp);
    LinearLayout alt=new LinearLayout(this); alt.setGravity(Gravity.CENTER_VERTICAL); LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2); ap.topMargin=dp(8); s.addView(alt,ap);
    girisKur(alt);
    setContentView(kok); getWindow().setStatusBarColor(0); getWindow().setNavigationBarColor(KART); if(!GECE&&Build.VERSION.SDK_INT>=26) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    List<String[]> g2=Ayar.sohbet(); for(String[] x:g2.subList(Math.max(0,g2.size()-24),g2.size())) satir(x[0],x[1]); if(g2.isEmpty()) satir(false,"Selam"+Beyin.lakap()+"! Ben Zembo. Bana yaz ya da mikrofona basıp konuş."); }
  // ---- Ortak parçalar (koyu, yuvarlak) ----
  Drawable basili(int renk,float[] y){ GradientDrawable g=new GradientDrawable(),m=new GradientDrawable(); g.setColor(renk); g.setCornerRadii(y); m.setColor(-1); m.setCornerRadii(y); return new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33888888),g,m); }
  static float[] kose(float y){ return new float[]{y,y,y,y,y,y,y,y}; }
  ImageView ikon(int res,int renk,int zemin,int boy,String ad){ ImageView v=new ImageView(this); v.setImageResource(res); v.setColorFilter(renk); int b=dp(boy),ic=Math.round(b*(boy<34?.17f:.23f)); v.setPadding(ic,ic,ic,ic); v.setBackground(basili(zemin,kose(b))); v.setContentDescription(ad); v.setLayoutParams(new LinearLayout.LayoutParams(b,b)); return v; }
  /** Yanıtların yazı tipi: gece tırnaklı, gündüz düz */
  static Typeface tip(){ return GECE?Typeface.SERIF:Typeface.DEFAULT; }
  /** Yazma kutusu: artı, yazı ve mavi düğme (boşken mikrofon, yazı varken gönder) */
  void girisKur(LinearLayout alt){ LinearLayout k=kutucuk=new LinearLayout(this); k.setGravity(Gravity.BOTTOM); k.setPadding(dp(6),dp(6),dp(6),dp(6)); alt.addView(k,new LinearLayout.LayoutParams(-1,-2)); kutuRengi(false);
    ImageView ar=ikon(R.drawable.i_arti,YAZI,0,42,"Hazır sorular"); k.addView(ar); ar.setOnClickListener(x->{ PopupMenu m=new PopupMenu(this,ar,Gravity.TOP); for(String t:new String[]{"Saat kaç?","Fıkra anlat","Bana bir bilmece sor","Bana kısa bir hikâye anlat","Uyku vakti"}) m.getMenu().add(t); m.setOnMenuItemClickListener(i->{ gonder(i.getTitle().toString()); return true; }); m.show(); });
    yazi=new EditText(this); yazi.setHint("Zembo'ya sor"); yazi.setHintTextColor(SOLUK); yazi.setTextColor(YAZI); yazi.setTextSize(17); yazi.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES|InputType.TYPE_TEXT_FLAG_AUTO_CORRECT); yazi.setHorizontallyScrolling(false); yazi.setMaxLines(5); yazi.setImeOptions(EditorInfo.IME_ACTION_SEND|EditorInfo.IME_FLAG_NO_EXTRACT_UI); yazi.setBackground(null); yazi.setGravity(Gravity.CENTER_VERTICAL); yazi.setMinHeight(dp(42)); yazi.setPadding(dp(6),dp(8),dp(8),dp(8)); yazi.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(600)}); yazi.setOnEditorActionListener((v,a,e)->{ if(a==EditorInfo.IME_ACTION_SEND||(e!=null&&e.getKeyCode()==KeyEvent.KEYCODE_ENTER&&e.getAction()==KeyEvent.ACTION_DOWN)){ gonder(yazi.getText().toString()); return true; } return false; }); k.addView(yazi,new LinearLayout.LayoutParams(0,-2,1));
    dolu=false; gonD=ikon(R.drawable.i_mik,0xFFFFFFFF,MAVI,42,"Konuş"); k.addView(gonD); gonD.setOnClickListener(x->{ if(dinliyor) dinleme(); else if(dolu) gonder(yazi.getText().toString()); else dinle(); });
    yazi.addTextChangedListener(new android.text.TextWatcher(){ public void beforeTextChanged(CharSequence c,int a,int b,int e){} public void onTextChanged(CharSequence c,int a,int b,int e){ dolu=c.toString().trim().length()>0; dugmeYaz(); } public void afterTextChanged(android.text.Editable e){} }); }
  private void dugmeYaz(){ gonD.setImageResource(dinliyor?R.drawable.i_dur:dolu?R.drawable.i_gonder:R.drawable.i_mik); gonD.setContentDescription(dinliyor?"Dinlemeyi durdur":dolu?"Gönder":"Konuş"); }
  void kutuRengi(boolean m){ kutucuk.setBackground(kutu(m?KUTU:KUTU,m?TURUNCU:CIZGI,dp(27),dp(1))); kutucuk.setElevation(GECE?0:dp(3)); }
  @Override public void onConfigurationChanged(android.content.res.Configuration c){ super.onConfigurationChanged(c); renkBak(); }
  boolean renkBak(){ if(Renk.gece(this)==gece) return false; recreate(); return true; }
  @Override protected void onNewIntent(Intent i){ super.onNewIntent(i); basla(i); }
  void basla(Intent i){ if(i.getBooleanExtra("ses",false)) h.postDelayed(this::dinle,450); else h.postDelayed(()->{ yazi.requestFocus(); ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(yazi,0); },300); }
  @Override protected void onResume(){ super.onResume(); on=this; acik=true; if(Zembo.ben!=null) Zembo.ben.sohbette(); }
  @Override protected void onStop(){ super.onStop(); if(on==this){ on=null; acik=false; } if(Zembo.ben!=null) Zembo.ben.sohbette(); dinleme(); if(!tam()&&!isFinishing()&&!isChangingConfigurations()&&!izinde) finish(); }
  @Override protected void onDestroy(){ h.removeCallbacksAndMessages(null); if(sr!=null){ sr.destroy(); sr=null; } super.onDestroy(); }
  @Override public void finish(){ super.finish(); if(!tam()) overridePendingTransition(0,android.R.anim.fade_out); }
  TextView metin(String t,float b,int renk){ TextView v=new TextView(this); v.setText(t); v.setTextSize(b); v.setTextColor(renk); return v; }
  TextView satir(boolean ben,String t){ TextView v=metin(t,17,YAZI); v.setLineSpacing(0,1.1f); v.setBackground(kutu(ben?BALON:HAP,0,dp(20),0)); v.setPadding(dp(16),dp(11),dp(16),dp(11)); if(!ben) v.setTypeface(tip()); v.setMaxWidth(Math.min(dp(470),getResources().getDisplayMetrics().widthPixels*78/100)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.gravity=ben?Gravity.END:Gravity.START; p.topMargin=dp(7); liste.addView(v,p); alta(); return v; }
  void satir(String k,String t){ satir(k.equals("u")||k.equals("m"),t); }
  void claudeAc(){ startActivity(new Intent(this,Tam.class).putExtra("claude",true)); if(!tam()) finish(); }
  void satrancAc(){ startActivity(new Intent(this,Tam.class).putExtra("satranc",true)); if(!tam()) finish(); }
  /** Zembo'nun kendiliğinden söylediği söz */
  void soyle(String t){ Ses.soyle(t); konusSure=Math.max(1500,t.length()*70L); hareket("konus"); }
  boolean konusuyor(){ return hareket.equals("konus"); }
  void ipucu(){ yazi.setHint("Zembo'ya sor"); }
  void alta(){ kay.post(()->kay.scrollTo(0,liste.getHeight())); }
  void hareket(String a){ hareket=a; adim=0; if(z==null) return; z.sahne(a); z.kare(0); }
  private final Runnable tik=new Runnable(){ public void run(){ adim++; int s=330; if(z==null){ h.postDelayed(this,400); return; } if(hareket.equals("dur")){ z.kare(adim%9==0?3:adim%2); s=adim%9==0?130:600; } else if(hareket.equals("konus")){ z.kare(Beyin.Z.nextInt(4)); s=190; if(!Ses.konusuyor()&&adim*190L>konusSure) hareket("dur"); } else { z.kare(adim); if(hareket.equals("gul")) s=130; } h.postDelayed(this,s); } }; private long konusSure;

  void gonder(String t){ t=t.trim(); if(t.isEmpty()||bekliyor) return; dinleme(); Ses.sus(); yazi.setText(""); satir(true,t); bekliyor=true; dusunuyor(); hareket("dusun"); sor(t); }
  /** Yanıt beklenirken görünen satır */
  void dusunuyor(){ son=satir(false,"…"); }
  void yanitla(String t,String is){ son.setText(t); alta(); }
  /** Konuşma değişince bekleyen yanıt bu ekrana yazılmaz, kendi konuşmasına kaydedilir */
  void degisti(){ sira++; bekliyor=false; Ses.sus(); dinleme(); hareket("dur"); } void gecGeldi(){}
  private void sor(String t){ final int sr0=sira; Beyin.Son s=c->{ if(sr0!=sira){ if(!isDestroyed()) gecGeldi(); return; } bekliyor=false; if(isDestroyed()) return; yanitla(c.soz,c.is); if("claude".equals(c.is)) h.postDelayed(this::claudeAc,900); if("satranc".equals(c.is)) h.postDelayed(this::satrancAc,900); boolean bitir=("saat".equals(c.is)&&!tam())||"uyku".equals(c.is)||"gizle".equals(c.is); if(bitir&&Zembo.ben!=null){ if(tam()) h.postDelayed(()->{ moveTaskToBack(true); Zembo.ben.yap(c); },1200); else { Zembo.ben.yap(c); finish(); } return; }
      if("gul".equals(c.is)) h.postDelayed(()->Ses.cal("gul",.5f),Math.max(3500,c.soz.length()*85L)); Ses.soyle(c.soz); konusSure=Math.max(1500,c.soz.length()*70L); hareket("konus");
      if(c.is!=null&&c.is.startsWith("ac:")){ boolean kisa=c.is.equals("ac:shorts"); Intent i=kisa?new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com/shorts")):getPackageManager().getLaunchIntentForPackage(c.is.substring(3)); if(kisa&&getPackageManager().getLaunchIntentForPackage("com.google.android.youtube")!=null) i.setPackage("com.google.android.youtube"); if(i!=null) h.postDelayed(()->{ try{ startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); if(!tam()) finish(); }catch(Exception e){} },1100); } }; Beyin.sor(this,t,s); }

  private boolean izinde;
  private void dinle(){ if(bekliyor) return; if(!SpeechRecognizer.isRecognitionAvailable(this)){ satir(false,"Bu telefonda ses tanıma yok. Klavyendeki mikrofona basıp söyleyebilirsin."); return; } if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){ izinde=true; requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},7); return; }
    Ses.sus(); if(sr==null){ sr=SpeechRecognizer.createSpeechRecognizer(this); sr.setRecognitionListener(new RecognitionListener(){
      public void onReadyForSpeech(Bundle b){ yazi.setHint("Dinliyorum, konuş…"); } public void onBeginningOfSpeech(){} public void onRmsChanged(float f){ gonD.setScaleX(1+Math.max(0,Math.min(10,f))*.018f); gonD.setScaleY(gonD.getScaleX()); } public void onBufferReceived(byte[] b){} public void onEndOfSpeech(){} public void onEvent(int i,Bundle b){}
      public void onPartialResults(Bundle b){ String t=ilk(b); if(t!=null&&dinliyor){ yazi.setText(t); yazi.setSelection(yazi.length()); } }
      public void onResults(Bundle b){ String t=ilk(b); bit(); if(t!=null) gonder(t); else satir(false,"Duyamadım, bir daha söyler misin?"); }
      public void onError(int k){ if(!dinliyor) return; bit(); satir(false,k==SpeechRecognizer.ERROR_NETWORK||k==SpeechRecognizer.ERROR_NETWORK_TIMEOUT?"Seni duymam için internet lazım. Yazarak da konuşabiliriz.":k==SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS?"Mikrofon iznim yok.":"Duyamadım, bir daha söyler misin?"); } }); }
    ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(yazi.getWindowToken(),0); dinliyor=true; hareket("dinle"); yazi.setText(""); dugmeYaz(); yazi.setHint("Hazırlanıyor…"); sr.startListening(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,"tr-TR").putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true).putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE,getPackageName())); }
  private static String ilk(Bundle b){ ArrayList<String> l=b==null?null:b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); return l==null||l.isEmpty()||l.get(0).trim().isEmpty()?null:l.get(0); }
  private void bit(){ dinliyor=false; ipucu(); gonD.setScaleX(1); gonD.setScaleY(1); dugmeYaz(); if(hareket.equals("dinle")) hareket("dur"); }
  void dinleme(){ if(dinliyor){ bit(); try{ sr.cancel(); }catch(Exception e){} } }
  @Override public void onRequestPermissionsResult(int k,String[] p,int[] r){ izinde=false; if(r.length>0&&r[0]==PackageManager.PERMISSION_GRANTED) dinle(); else satir(false,"Mikrofon izni olmadan duyamam. Yazarak konuşalım!"); }
}
