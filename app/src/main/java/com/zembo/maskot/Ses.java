package com.zembo.maskot;
import android.content.Context; import android.media.*; import android.os.*; import android.speech.tts.*; import java.util.*;
/** Efektler (SoundPool) ve Zembo'nun sesi: kendi sesi (Konus) indiyse o, yoksa telefonun Türkçe okuyucusu (erkek sesi varsa o). Söylenen her şey balonda da yazar. */
final class Ses {
  private static SoundPool sp; private static final Map<String,Integer> N=new HashMap<>(); private static final Set<Integer> hazir=new HashSet<>(); private static TextToSpeech tts; static boolean okur; private static Context C;
  static final Handler H=new Handler(Looper.getMainLooper()); static Runnable bitince; private static int sira;
  private static final AudioAttributes AA=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
  static void kur(Context c){ C=c.getApplicationContext(); sp=new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(AA).build(); sp.setOnLoadCompleteListener((s,i,d)->hazir.add(i));
    int[] id={R.raw.puf,R.raw.dokun,R.raw.zipla,R.raw.selam,R.raw.ding,R.raw.gul,R.raw.esne,R.raw.horla,R.raw.citir,R.raw.konsol,R.raw.zafer,R.raw.tak,R.raw.gun,R.raw.ninni}; String[] a={"puf","dokun","zipla","selam","ding","gul","esne","horla","citir","konsol","zafer","tak","gun","ninni"};
    for(int i=0;i<a.length;i++) N.put(a[i],sp.load(C,id[i],1)); ttsKur(); }
  private static void ttsKur(){ try{ tts=new TextToSpeech(C,d->{ if(d!=TextToSpeech.SUCCESS) return; try{ int r=tts.setLanguage(new Locale("tr","TR")); okur=r>=TextToSpeech.LANG_AVAILABLE; erkek(); tts.setPitch(1.5f); tts.setSpeechRate(1.05f); tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANT).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()); }catch(Exception e){ okur=false; } }); }catch(Exception e){ okur=false; } }
  /** Google'ın Türkçe erkek seslerinden cihazda olanı seçer */
  private static void erkek(){ try{ for(String a:new String[]{"tr-tr-x-ama","tr-tr-x-tmc"}) for(Voice v:tts.getVoices()) if(v.getName().startsWith(a)&&!v.isNetworkConnectionRequired()&&!v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)){ tts.setVoice(v); return; } }catch(Exception e){} }
  static void cal(String ad){ cal(ad,.7f); }
  static void cal(String ad,float g){ if(!Ayar.ses()||sp==null) return; Integer i=N.get(ad); if(i!=null&&hazir.contains(i)) sp.play(i,g,g,1,0,1); }
  static boolean soyle(String t){ return Ayar.konus()&&oku(t); }
  static boolean oku(String t){ try{ if(tts!=null) tts.stop(); }catch(Exception e){} if(Konus.soyle(C,t)) return true; Konus.sus(); return yedek(t); }
  static boolean yedek(String t){ if(!okur||tts==null) return false; try{ return tts.speak(t.replaceAll("(?i)\\bshorts\\b","şorts").replace("Among Us","Amang As"),TextToSpeech.QUEUE_FLUSH,null,"z"+(++sira))==TextToSpeech.SUCCESS; }catch(Exception e){ return false; } }
  static boolean konusuyor(){ if(Konus.konusuyor()) return true; try{ return tts!=null&&tts.isSpeaking(); }catch(Exception e){ return false; } }
  static void sus(){ Konus.sus(); try{ if(tts!=null) tts.stop(); }catch(Exception e){} }
}
