package com.zembo.maskot;
import android.app.*; import android.content.*; import android.content.pm.*; import android.net.*; import android.os.*; import android.provider.Settings; import org.json.*; import java.io.*; import java.net.*; import java.security.*;
/** Zembo kendini günceller. Yeni sürüm Wi-Fi'da iner, özeti (sha256) tutarsa ekran kapanınca kurulur. "Yükleme izni" bir kez verildiyse Android 12 ve üstünde sormaz;
 *  öteki telefonlarda Ayarlar'daki düğmeyle kurulur. Android başka imzalı dosyayı zaten kabul etmez. */
public class Guncel extends BroadcastReceiver {
  private static final boolean YEREL=BuildConfig.BEYIN.startsWith("http:"); private static final String YER=YEREL?"http://10.0.2.2:8792/":"https://northpixel-tr.github.io/KadrajApp/",IS="com.zembo.maskot.KURULDU";
  private static final Handler h=new Handler(Looper.getMainLooper()); private static volatile boolean suruyor; static volatile int yuzde=-1; static volatile String hata=""; private static boolean elleKur; static Runnable degisti;
  private static void gunluk(String t){ if(YEREL) android.util.Log.i("ZemboGun",t); }
  private static File dosya(Context c){ return new File(c.getFilesDir(),"yeni.apk"); }
  /** Bu telefondakinden yeni bir sürüm biliniyor mu */
  static boolean var(){ return Ayar.p.getInt("gunV",0)>BuildConfig.VERSION_CODE; }
  /** Kendiliğinden kurulamıyor: izin yok, eski Android ya da telefon soruyor */
  static boolean elleLazim(Context c){ return var()&&(Build.VERSION.SDK_INT<31||!izin(c)||Ayar.p.getInt("gunSor",0)==Ayar.p.getInt("gunV",0)); }
  static String ad(){ return Ayar.p.getString("gunAd",""); }
  static boolean izin(Context c){ return c.getPackageManager().canRequestPackageInstalls(); }
  static boolean suruyor(){ return suruyor; }
  private static boolean indi(Context c){ return var()&&Ayar.p.getInt("gunIndi",0)==Ayar.p.getInt("gunV",0)&&dosya(c).exists(); }
  private static void haber(){ h.post(()->{ if(degisti!=null) degisti.run(); }); }

  /** Kendiliğinden: en sık 6 saatte bir sorar, yalnızca sınırsız ağda indirir */
  static void bak(Context c0){ final Context c=c0.getApplicationContext(); if(!var()&&dosya(c).exists()) dosya(c).delete(); long t=System.currentTimeMillis(),son=Ayar.p.getLong("gunBak",0); if(suruyor||(!YEREL&&t>=son&&t-son<6*3600000L)) return; is(c,false); }
  /** Ayarlar'daki düğme */
  static void elle(Context c0){ if(suruyor) return; elleKur=true; hata=""; is(c0.getApplicationContext(),true); }
  /** Ekran kapanınca: dosya hazırsa ve sormadan kurulabiliyorsa kurar */
  static void sessiz(Context c0){ final Context c=c0.getApplicationContext(); if(Build.VERSION.SDK_INT<31||suruyor||!izin(c)||!indi(c)||Ayar.p.getInt("gunSor",0)==Ayar.p.getInt("gunV",0)) return; suruyor=true; elleKur=false; new Thread(()->{ try{ kur(c); }catch(Exception e){ gunluk("kurulamadı "+e); } suruyor=false; }).start(); }

  private static void is(Context c,boolean elle){ suruyor=true; yuzde=-1; haber(); new Thread(()->{ try{ sor(); if(var()){ boolean ag=!((ConnectivityManager)c.getSystemService(Context.CONNECTIVITY_SERVICE)).isActiveNetworkMetered(); if(!indi(c)&&(elle||ag)) indir(c); if(elle) kur(c); } }catch(Exception e){ gunluk("olmadı "+e); if(elle) hata="Şu an olmadı. İnterneti kontrol edip yeniden dene."; } suruyor=false; yuzde=-1; haber(); }).start(); }
  private static HttpURLConnection ac(String u) throws IOException{ HttpURLConnection b=(HttpURLConnection)new URL(YER+u).openConnection(); b.setConnectTimeout(15000); b.setReadTimeout(30000); if(b.getResponseCode()!=200) throw new IOException("http "+b.getResponseCode()); return b; }
  private static void sor() throws Exception{ HttpURLConnection b=ac("kadraj-yeni.json?t="+System.currentTimeMillis()/60000); ByteArrayOutputStream o=new ByteArrayOutputStream(); try(InputStream g=b.getInputStream()){ byte[] p=new byte[2048]; int n; while((n=g.read(p))>0&&o.size()<8192) o.write(p,0,n); } JSONObject j=new JSONObject(o.toString("UTF-8")); Ayar.p.edit().putInt("gunV",j.getInt("v")).putString("gunAd",j.optString("ad")).putString("gunOz",j.getString("oz")).putLong("gunBak",System.currentTimeMillis()).apply(); gunluk("sürüm "+j); }
  private static void indir(Context c) throws Exception{ int v=Ayar.p.getInt("gunV",0); String oz=Ayar.p.getString("gunOz",""); File y=new File(c.getFilesDir(),"yeni.parca"); HttpURLConnection b=ac("kadraj-yeni.apk?v="+v); long top=b.getContentLengthLong(),al=0; MessageDigest m=MessageDigest.getInstance("SHA-256");
    try(InputStream g=b.getInputStream(); OutputStream o=new FileOutputStream(y)){ byte[] p=new byte[65536]; int n; while((n=g.read(p))>0){ o.write(p,0,n); m.update(p,0,n); al+=n; if(al>200L<<20) throw new IOException("büyük"); if(top>0){ int q=(int)(al*100/top); if(q!=yuzde){ yuzde=q; if(q%3==0) haber(); } } } }
    StringBuilder s=new StringBuilder(); for(byte x:m.digest()) s.append(String.format("%02x",x)); if(!oz.equals(s.toString())){ y.delete(); throw new IOException("özet tutmadı"); } if(!y.renameTo(dosya(c))) throw new IOException("ad"); Ayar.yaz("gunIndi",v); gunluk("indi "+v); }
  private static void kur(Context c) throws Exception{ PackageInstaller k=c.getPackageManager().getPackageInstaller(); for(PackageInstaller.SessionInfo x:k.getMySessions()) try{ k.abandonSession(x.getSessionId()); }catch(Exception e){} PackageInstaller.SessionParams p=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL); p.setAppPackageName(c.getPackageName()); File f=dosya(c); p.setSize(f.length()); if(Build.VERSION.SDK_INT>=31) p.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED);
    int no=k.createSession(p); try(PackageInstaller.Session s=k.openSession(no)){ try(InputStream g=new FileInputStream(f); OutputStream o=s.openWrite("zembo",0,f.length())){ byte[] b=new byte[65536]; int n; while((n=g.read(b))>0) o.write(b,0,n); s.fsync(o); }
      s.commit(PendingIntent.getBroadcast(c,31,new Intent(c,Guncel.class).setAction(IS),PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0)).getIntentSender()); } gunluk("kuruluyor"); }

  @Override public void onReceive(Context c,Intent i){ if(!IS.equals(i.getAction())) return; int d=i.getIntExtra(PackageInstaller.EXTRA_STATUS,-99); gunluk("sonuç "+d+" "+i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)); if(d==PackageInstaller.STATUS_SUCCESS) return;
    if(d==PackageInstaller.STATUS_PENDING_USER_ACTION){ if(elleKur&&Ana.acik){ Intent s=i.getParcelableExtra(Intent.EXTRA_INTENT); if(s!=null) try{ c.startActivity(s.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }catch(Exception e){ hata="Kurulum penceresi açılamadı."; } } else Ayar.yaz("gunSor",Ayar.p.getInt("gunV",0)); /* bu telefon sormadan kurmuyor: düğme beklesin */ }
    else if(d!=PackageInstaller.STATUS_FAILURE_ABORTED){ if(elleKur) hata="Kurulamadı. Yeniden dene."; else Ayar.yaz("gunSor",Ayar.p.getInt("gunV",0)); } haber(); }
}
