package com.zembo.maskot;
import android.accessibilityservice.AccessibilityService; import android.content.*; import android.content.pm.*; import android.graphics.*; import android.hardware.HardwareBuffer; import android.os.*; import android.view.Display; import android.view.accessibility.AccessibilityEvent; import android.view.inputmethod.*;
import com.google.mlkit.vision.common.InputImage; import com.google.mlkit.vision.text.*; import com.google.mlkit.vision.text.latin.TextRecognizerOptions; import java.util.*; import java.util.concurrent.*;
/** Hangi uygulamanın açık olduğunu bildirir. Yalnızca oyun açıkken ekrana bakar; görüntü telefonda okunur, saklanmaz, gönderilmez. */
public class Goz extends AccessibilityService {
  static Goz ben; private final Handler h=new Handler(Looper.getMainLooper()); private final ExecutorService is=Executors.newSingleThreadExecutor(); private TextRecognizer oku; private boolean mesgul; private String oyun; private final Set<String> yok=new HashSet<>();
  @Override protected void onServiceConnected(){ ben=this; for(InputMethodInfo i:((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).getInputMethodList()) yok.add(i.getPackageName()); yok.addAll(Arrays.asList("android","com.android.systemui",getPackageName(),"com.android.permissioncontroller","com.google.android.permissioncontroller","com.lbe.security.miui","com.miui.securitycore")); if(Ayar.acik()) Zembo.baslat(this,null); }
  @Override public boolean onUnbind(Intent i){ gunluk("ayrıldı"); if(ben==this) ben=null; oyun=null; return super.onUnbind(i); }
  @Override public void onInterrupt(){}
  @Override public void onAccessibilityEvent(AccessibilityEvent e){ ben=this; if(e.getPackageName()==null||Zembo.ben==null) return; String p=e.getPackageName().toString(),s=e.getClassName()==null?"":e.getClassName().toString().toLowerCase(Locale.ROOT);
    if((p.equals("com.android.systemui")||p.equals("android")||p.contains("miui"))&&(s.contains("globalaction")||s.contains("shutdowndialog")||s.contains("powermenu"))){ Zembo.ben.gucMenusu(); return; }
    if(yok.contains(p)) return; Zembo.ben.uygulama(p); }
  boolean gucAc(){ return performGlobalAction(GLOBAL_ACTION_POWER_DIALOG); }

  static boolean oyunMu(Context c,String p){ try{ ApplicationInfo a=c.getPackageManager().getApplicationInfo(p,0); return a.category==ApplicationInfo.CATEGORY_GAME||(a.flags&ApplicationInfo.FLAG_IS_GAME)!=0||p.equals("com.innersloth.spacemafia")||p.toLowerCase(Locale.ROOT).startsWith("com.earthkwak"); }catch(Exception e){ return false; } }
  /** Oyun boyunca ara ara ekrana bakar; oyun kapanınca kendiliğinden durur. */
  void izle(String p){ gunluk("izle "+p); oyun=p; h.removeCallbacks(bak); if(p!=null&&Build.VERSION.SDK_INT>=30) h.postDelayed(bak,2500); }
  private final Runnable bak=new Runnable(){ public void run(){ gunluk("bak "+oyun+" "+mesgul); if(oyun==null||Zembo.ben==null) return; boolean balon=Zembo.ben.balonVar(); h.postDelayed(this,balon?900:oyun.equals("com.innersloth.spacemafia")?2200:4500); if(mesgul||balon||!Zembo.ben.ekranAcik()||!Ayar.p.getBoolean("bak",true)) return; cek(); } };
  private static void gunluk(String t){ if(BuildConfig.BEYIN.startsWith("http:")) android.util.Log.i("ZemboGoz",t); }
  private void cek(){ if(Build.VERSION.SDK_INT<30) return; mesgul=true; final String o=oyun;
    try{ takeScreenshot(Display.DEFAULT_DISPLAY,is,new TakeScreenshotCallback(){
      @Override public void onSuccess(ScreenshotResult r){ Bitmap k=null; try(HardwareBuffer b=r.getHardwareBuffer()){ Bitmap d=Bitmap.wrapHardwareBuffer(b,r.getColorSpace()); if(d!=null){ Bitmap y=d.copy(Bitmap.Config.ARGB_8888,false); d.recycle(); float m=Math.min(1f,1100f/Math.max(y.getWidth(),y.getHeight())); k=Bitmap.createScaledBitmap(y,Math.round(y.getWidth()*m),Math.round(y.getHeight()*m),true); if(k!=y) y.recycle(); } }catch(Exception e){}
        if(k==null){ mesgul=false; return; } final Bitmap g=k; if(oku==null) oku=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        oku.process(InputImage.fromBitmap(g,0)).addOnFailureListener(e->gunluk("okuyamadı "+e)).addOnSuccessListener(t->{ gunluk(o+" "+g.getWidth()+"x"+g.getHeight()+" "+satirlar(t).stream().map(java.util.Arrays::toString).collect(java.util.stream.Collectors.joining("|"))); if(o.equals(oyun)&&Zembo.ben!=null) Zembo.ben.oyunYazisi(o,Yazi.bul(o,satirlar(t),Math.min(g.getWidth(),g.getHeight()))); }).addOnCompleteListener(x->{ g.recycle(); mesgul=false; }); }
      @Override public void onFailure(int k){ gunluk("çekemedi "+k); mesgul=false; } }); }catch(Exception e){ mesgul=false; } }
  private static List<Object[]> satirlar(Text t){ List<Object[]> l=new ArrayList<>(); for(Text.TextBlock b:t.getTextBlocks()) for(Text.Line s:b.getLines()) if(s.getBoundingBox()!=null) l.add(new Object[]{s.getText(),s.getBoundingBox().height()}); return l; }
}
