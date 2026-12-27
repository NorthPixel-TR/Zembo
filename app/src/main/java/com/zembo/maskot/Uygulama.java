package com.zembo.maskot;
public class Uygulama extends android.app.Application {
  @Override public void onCreate(){ super.onCreate(); Ayar.kur(this); Kareler.kur(this); Ses.kur(this); }
}
