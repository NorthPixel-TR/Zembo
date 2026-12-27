package com.zembo.maskot;
import android.app.Activity; import android.content.res.Configuration; import android.view.*;
/** Gündüz (beyaz) ve gece (siyah) renkleri. Ayarlar'daki "Görünüm": 0 telefona uyar, 1 gündüz, 2 gece. */
final class Renk {
  static boolean GECE; static int ZEMIN,KART,DUGME,KUTU,HAP,CIZGI,YAZI,SOLUK,BALON,MEKTUP,UYARI,TAMAM,SIL,HAK; static final int MAVI=0xFF2F7BF0,TURUNCU=0xFFD97757;
  static boolean gece(Activity a){ int g=Ayar.p.getInt("gorunum",0); return g==2||(g==0&&(a.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES); }
  /** onCreate'in en başında çağrılır */
  static void kur(Activity a,boolean saydam){ boolean g=GECE=gece(a); a.setTheme(saydam?(g?R.style.Saydam:R.style.SaydamAcik):(g?R.style.Tema:R.style.TemaAcik));
    ZEMIN=g?0xFF0B0B0B:0xFFFCFCFC; KART=g?0xFF1A1A1A:0xFFFFFFFF; DUGME=g?0xFF2A2A2A:0xFFFFFFFF; KUTU=g?0xFF242424:0xFFFFFFFF; HAP=g?0xFF262626:0xFFF0F1F3; CIZGI=g?0xFF2E2E2E:0xFFE5E6E8; YAZI=g?0xFFF2F1EE:0xFF0D0D0D; SOLUK=g?0xFF9B9A97:0xFF6F7175; BALON=g?0xFF1C2D42:0xFFE6EEFC; MEKTUP=g?0xFF2B1F19:0xFFFFF1E9; UYARI=g?0xFFFFD76A:0xFF8A5A00; TAMAM=g?0xFF7BE3A4:0xFF15803D; SIL=g?0xFFFF9DA8:0xFFC4283C; HAK=g?0xFF13233D:0xFFE3F0FF; }
  static int hakYazi(){ return GECE?0xFF7FB0FF:0xFF1F66D6; }
  /** Açık zeminde durum çubuğu yazıları koyu olur */
  static int bayrak(){ return GECE?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|(android.os.Build.VERSION.SDK_INT>=26?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0); }
}
