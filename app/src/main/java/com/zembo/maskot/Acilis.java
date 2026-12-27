package com.zembo.maskot;
import android.content.*;
/** Telefon açılınca Zembo da uyanır. */
public class Acilis extends BroadcastReceiver { @Override public void onReceive(Context c,Intent i){ if(Ayar.acik()) Zembo.baslat(c,"android.intent.action.MY_PACKAGE_REPLACED".equals(i.getAction())?null:"acilis"); } }
