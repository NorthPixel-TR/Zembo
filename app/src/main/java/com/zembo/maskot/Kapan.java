package com.zembo.maskot;
import android.app.*; import android.content.*; import android.os.*;
/** Uygulamadan çıkılıp dönüldüğünü anlar: dönünce ayarlar ya da eski konuşma değil, yeni sohbet açılır.
 *  Buradan açılan sayfalar (izin, fotoğraf), ekranın kapanması ve ekranın dönmesi çıkış sayılmaz. */
final class Kapan {
  private boolean disari,cikti;
  void acti(){ disari=true; }
  void durdu(Activity a){ PowerManager g=(PowerManager)a.getSystemService(Context.POWER_SERVICE); cikti=!disari&&!a.isFinishing()&&!a.isChangingConfigurations()&&g.isInteractive(); }
  void iptal(){ cikti=false; }
  boolean dondu(){ boolean c=cikti; cikti=disari=false; return c; }
}
