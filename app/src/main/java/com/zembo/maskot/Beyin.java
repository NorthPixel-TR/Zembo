package com.zembo.maskot;
import android.content.*; import android.content.pm.*; import android.os.*; import org.json.*; import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.util.*; import java.util.regex.*;
/** Zembo ne diyecek? Saat, tarih, fıkra, unutma ve uygulama açma telefonda çözülür; geri kalanı sunucudaki yapay zekâya sorulur. */
final class Beyin {
  static final Locale TR=new Locale("tr","TR"); static final TimeZone TZ=TimeZone.getTimeZone("Europe/Istanbul"); static final Random Z=new Random();
  /** is: null (yalnızca söz), "saat", "uyku", "ac:<paket>", "gul", "gizle" */
  static final class Cevap { final String soz,is; Cevap(String s,String i){ soz=s; is=i; } }
  interface Son { void gel(Cevap c); }
  static final String[] FIKRA={
    "Bulut okula neden geç kalmış? Hava durumuna bakmış, kendini görüp dalmış!",
    "Matematik kitabı neden üzgünmüş? Çünkü bir sürü problemi varmış!",
    "Öğretmen sormuş: En hızlı hayvan hangisi? Ali demiş ki: Bizim salyangoz! Dün aradım, çoktan gitmişti.",
    "İki domates yolda yürüyormuş. Biri ezilmiş. Öbürü demiş ki: Hadi ketçap, yetiş bana!",
    "Balıklar neden bilgisayar kullanamaz? Çünkü internete yakalanmaktan korkarlar!",
    "Hangi kuş konuşmayı hiç bırakmaz? Laf ebesi papağan! Benim gibi yani.",
    "Dişçi sormuş: Dişini fırçalıyor musun? Çocuk demiş ki: Evet, geçen bayram da fırçaladım!",
    "Zembo kanepeye neden iki kişilik oturur? Biri kendisi, biri patlamış mısırı!",
    "Kardan adam sabah ne yer? Buz gibi süt ve kar gevreği!",
    "Temel uyurken gözlük takmış. Neden diye sormuşlar. Rüyaları bulanık görüyordum demiş!",
    "Kalem silgiye ne demiş? Sen de hep benim hatalarımı arıyorsun!",
    "Hayalet asansöre neden binmez? Zaten ruhu yükseliyor!",
    "Bir gün sıfır, sekizi görmüş: Kemerin çok yakışmış demiş!",
    "Televizyon neden hasta olmuş? Kanaldan kanala gezip üşütmüş!",
    "Robotun en sevdiği yemek ne? Çipli patates!",
    "Muz doktora neden gitmiş? Kendini hiç iyi soyulmuş hissetmiyormuş!",
    "Bulutlar para biriktirir mi? Biriktirir ama hep yağmur gibi harcarlar!",
    "Tavşan markete girmiş, havuç var mı demiş. Kasiyer: Yok. Tavşan: O zaman ben ne arıyorum burada?",
    "Saat neden sınıftan atılmış? Çok tik tak yapmış!",
    "Köpekbalığı okulda hangi dersi sever? Yüz-me!" };
  private static int sonF=-1;
  static String fikra(){ int i; do i=Z.nextInt(FIKRA.length); while(i==sonF); sonF=i; return FIKRA[i]; }

  private static final String[] BIR={"","bir","iki","üç","dört","beş","altı","yedi","sekiz","dokuz"},ON={"","on","yirmi","otuz","kırk","elli"};
  static String sayi(int n){ if(n==0) return "sıfır"; return (ON[n/10]+" "+BIR[n%10]).trim(); }
  static Calendar an(){ return Calendar.getInstance(TZ); }
  static String saat(){ Calendar c=an(); return String.format(Locale.ROOT,"%02d:%02d",c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE)); }
  static String saatSoz(){ Calendar c=an(); int d=c.get(Calendar.MINUTE); return "Saat "+sayi(c.get(Calendar.HOUR_OF_DAY))+(d==0?"!":(d<10?" sıfır ":" ")+sayi(d)+"!"); }
  static String selam(){ int h=an().get(Calendar.HOUR_OF_DAY); return h>=5&&h<11?"Günaydın":h>=18&&h<22?"İyi akşamlar":h>=22||h<5?"Bu saatte mi uyandık":"Selam"; }

  private static boolean var(String t,String r){ return Pattern.compile(r).matcher(t).find(); }
  /** Telefonda yanıtlanabiliyorsa yanıt, yoksa null */
  static Cevap yerel(Context c,String ham){
    String t=" "+ham.toLowerCase(TR).replaceAll("[?!.,’']"," ").replaceAll("\\s+"," ").trim()+" "; int uz=t.trim().split(" ").length;
    if(uz<=16){ String ht=Hatir.yanit(c,ham); if(ht!=null) return new Cevap(ht,null); }
    if(uz<=9&&!var(t," (oynayalım|oynayayım|oynasam|oynasak|öner|önerirsin|sen(in)?) ")&&(var(t," (hangi|ne|kaçıncı) (oyun|uygulama|app)\\S*| ne (oynu|oynuo|izli|izlio)\\S*(m|k|z) | (neredeyim|nerdeyim|nerdeyiz|neredeyiz) | ne yapıyorum | ekran(ım|ımız|)da (ne|hangi)| (oynadığım|oynadığımız|açık olan) (oyun|uygulama)"))){ Zembo b=Zembo.ben; if(Goz.ben==null) return new Cevap("Onu göremiyorum! Ayarlarımdan Uygulamaları tanısın iznini açarsan hemen anlarım.",null); String a=b==null?null:b.acikAd(); if(a==null) return new Cevap("Daha bakamadım, bir oyun aç da göreyim!",null); if(a.isEmpty()) return new Cevap("Şu an ana ekrandayız, hiçbir şey açık değil.",null);
      return new Cevap(b.videoda()?"Şu an "+a+" açık, beraber izliyoruz! Mısırım hazır.":b.oyunda()?"Şu an "+a+" oynuyoruz! Konsolum elimde.":"Şu an "+a+" açık."+(Build.VERSION.SDK_INT>=30&&Ayar.p.getBoolean("kalemBak",true)?" İçine bakmamı istersen ekrandaki bana dokun, kaleme bas!":""),null); }
    if(uz<=7&&var(t," (satranç|satranc|santranç|santranc)(a|ta|tan|ı|i)? ")&&(uz<=2||var(t," (oyna\\S*|aç\\S*|gel|yapalım|var mısın|kur\\S*) "))&&!var(t," (nasıl|nedir|ne|kim|öğret\\S*) ")&&!Ayar.simdi().equals(Satranc.KID)) return new Cevap("Oley, satranç! Tahtayı kuruyorum.","satranc");
    if(uz<=6&&var(t," (bu|burası|bu da|bu bir|bu ?da bir) .{0,8}oyun(dur|du|)? ")&&!var(t," (ne|mı|mi|mu|mü|nasıl|çok|güzel|kötü|hangi) ")&&Zembo.ben!=null&&Zembo.ben.acikAd()!=null&&!Zembo.ben.acikAd().isEmpty()){ boolean d=!var(t," değil "); Zembo.ben.oyunSay(d); return new Cevap(d?Zembo.ben.acikAd()+" demek oyunmuş! Aklıma yazdım, konsolumu getiriyorum.":"Tamam, "+Zembo.ben.acikAd()+" oyun değilmiş.",null); }
    if(uz<=6&&var(t," (saat|sat) (kaç|kac|ne)| saati (söyle|göster|soyle|goster)| kaç saat| saat $")&&!var(t,"kaç saat (sür|uyu|var|kal)")) return new Cevap(saatSoz(),"saat");
    if(uz<=6&&var(t," (bugün|bugun) (günlerden|gunlerden|ayın|ayin|hangi|ne günü)| (hangi gün|günlerden ne|tarih ne|ayın kaçı|ayin kaci) ")){ java.text.SimpleDateFormat f=new java.text.SimpleDateFormat("d MMMM EEEE",TR); f.setTimeZone(TZ); return new Cevap("Bugün "+f.format(new Date())+"!",null); }
    if(uz<=6&&var(t," (fıkra|fikra|espri|şaka yap|saka yap|güldür|guldur)")&&!var(t,"sen(in)? |anlatayım|anlatim")) return new Cevap(fikra(),"gul");
    if(uz<=5&&var(t," (her ?şeyi|hepsini|beni|bildiklerini) unut | (hafızanı|hafizani|belleğini|bellegini|defterini) sil ")){ Ayar.hepsiniUnut(); return new Cevap("Puf! Defterimi sildim, hepsini unuttum. Yeniden tanışalım mı?",null); }
    if(uz<=5&&var(t," claude.{0,4} (mektup|yaz|mesaj|aç|ac|konuş|konus|sor|bağla|bagla|çağır|cagir)")) return new Cevap("Tamam, seni Claude'a götürüyorum!","claude");
    if(uz<=5&&var(t," (uyku vakti|hadi uyu|git uyu|uyu artık|uyu artik|iyi geceler|yat uyu)|^ (uyu|yat) ")) return new Cevap("İyi geceler"+adli()+"! Tatlı rüyalar.","uyku");
    if(uz<=3&&var(t," (gizlen|saklan|kaybol|git başka)")) return new Cevap("Tamam, saklanıyorum. Bildirimden çağırırsın!","gizle");
    if(uz<=6&&var(t," shorts?.{0,14} (aç|ac|izle|gir|bak|açar|açsana|acsana|izleyelim|izlesek|izleyek|bakalım|girelim) ")) return new Cevap("Shorts açılıyor! Mısırımı kapıp geliyorum.","ac:shorts");
    Matcher m=Pattern.compile("^ (.{2,30}?)(?: (?:yi|yı|yu|yü|i|ı|u|ü|ı))? (?:aç|ac|açar mısın|acar misin|açsana|acsana)(?: (?:da |ve )?(?:video |film |oyun |müzik |muzik |şarkı )?(?:izle|oyna|dinle)(?:yelim|yalım|yek|yak|sek|sak)?)? $").matcher(t);
    if(m.find()){ String[] u=uygulama(c,m.group(1)); if(u!=null) return new Cevap("Tamamdır, "+u[1]+" açılıyor!","ac:"+u[0]); }
    return null; }
  /** Zembo'nun uydurduğu takma adlardan biri; üçte birinde kendi adı */
  static String lakap(){ String[] l=BuildConfig.LAKAP.split(","); return BuildConfig.LAKAP.isEmpty()||Z.nextInt(3)==0?adli():" "+l[Z.nextInt(l.length)].trim(); }
  static String adli(){ return Ayar.ad().isEmpty()?"":" "+Ayar.ad(); }
  private static String sade(String s){ return s.toLowerCase(TR).replace('ı','i').replace('ş','s').replace('ç','c').replace('ğ','g').replace('ü','u').replace('ö','o').replaceAll("[^a-z0-9]",""); }
  static String[] uygulama(Context c,String ad){ String a=sade(ad); if(a.length()<2) return null; PackageManager pm=c.getPackageManager(); String[] e=null;
    for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){ String l=r.loadLabel(pm).toString(),s=sade(l); if(s.isEmpty()) continue;
      if(s.equals(a)) return new String[]{r.activityInfo.packageName,l}; if(a.length()>=4&&(s.startsWith(a)||(a.startsWith(s)&&s.length()>=4&&a.length()-s.length()<=3))) e=new String[]{r.activityInfo.packageName,l}; }
    return e; }

  /** Telefonda yanıtlanan ilk söz için sohbet adı */
  private static String konu(String t,Cevap y){ String i=y.is==null?"":y.is; return i.equals("saat")?"Saat kaç":i.equals("gul")?"Fıkralar":i.equals("uyku")?"Uyku vakti":i.startsWith("ac:")?"Uygulama açma":Zaman.ister(Zaman.duz(t))||t.toLowerCase(TR).contains("hatırlat")?"Hatırlatmalar":y.soz.startsWith("Şu an ")?"Ne açık":""; }
  /** Yanıtı arka planda alır, ana iş parçacığında verir. Çocuğun yazdığı ve defterdeki notlar sunucuya gider; kaydedilmez. */
  static boolean ekranla(String t){ return var(" "+t.toLowerCase(TR).replaceAll("[?!.,’']"," ").replaceAll("\\s+"," ")+" ","ekran|görüyo|görebil|görsen|görüncü|nere(y|d|m)|burada ne|burda ne| bak |ne yap(alım|ayım|acağız|cam|im|ıyorum)|hangi görev|görevim"); }
  static void sor(Context c,String t,Son son){ sor(c,t,null,son); }
  /** resim: çocuk kaleme bastığında çekilen ekran (JPEG); yalnızca o soruyla birlikte gider, saklanmaz */
  static void sor(Context c,String t,final byte[] resim,Son son){ Cevap y0=yerel(c,t); final Cevap y=resim!=null&&y0!=null&&y0.is==null&&(y0.soz.startsWith("Şu an ")||y0.soz.startsWith("Daha bakamadım")||y0.soz.startsWith("Onu göremiyorum"))?null:y0; if(y==null) Konus.dusun(c,resim!=null); final String kid=y!=null&&y.soz.startsWith("Puf! Defterimi")?Ayar.simdi():Ayar.hazir(); if(y!=null){ if(!kid.isEmpty()){ boolean ilk=Ayar.sohbet(kid).isEmpty(); Ayar.ekle(kid,"u",t); Ayar.ekle(kid,"z",y.soz); if(ilk) Ayar.otoAd(kid,konu(t,y),false); } son.gel(y); return; }
    List<String[]> g=Ayar.sohbet(kid); Ayar.ekle(kid,"u",t); final String ad=Ayar.ad(),bas=Ayar.adIste(kid); final List<String> d=Ayar.defter(); final Zembo zb=Zembo.ben; final String ua=zb==null||Goz.ben==null?null:zb.acikAd(),uyg=ua==null||ua.isEmpty()?"":ua+(zb.oyunda()?" (oyun)":zb.videoda()?" (video)":"");
    new Thread(()->{ String soz; boolean kayit=true;
      try{ JSONArray h=new JSONArray(); for(String[] x:g.subList(Math.max(0,g.size()-10),g.size())) if(x[0].equals("u")||x[0].equals("z")) h.put(new JSONObject().put("role",x[0].equals("u")?"user":"assistant").put("content",x[1])); h.put(new JSONObject().put("role","user").put("content",t));
        JSONObject b=new JSONObject().put("ad",ad).put("lakap",BuildConfig.LAKAP).put("tam",c instanceof Tam?1:0).put("bellek",new JSONArray(d)).put("h",h).put("uyg",uyg); if(kid.equals(Satranc.KID)) b.put("sat",Satranc.anlatim()); if(bas!=null) b.put("bas",bas); if(resim!=null) b.put("res",android.util.Base64.encodeToString(resim,android.util.Base64.NO_WRAP)); final long an0=SystemClock.elapsedRealtime();
        HttpURLConnection k=(HttpURLConnection)new URL(BuildConfig.BEYIN).openConnection(); k.setConnectTimeout(9000); k.setReadTimeout(30000); k.setRequestMethod("POST"); k.setDoOutput(true); k.setRequestProperty("content-type","application/json"); try(OutputStream o=k.getOutputStream()){ o.write(b.toString().getBytes(StandardCharsets.UTF_8)); }
        int s=k.getResponseCode(); if(s==429){ Ayar.kalan(0); soz="Bugün çok konuştuk, çenem yoruldu! Yarın yine sohbet ederiz. Ama fıkra ve saat hâlâ bende."; kayit=false; }
        else if(s!=200) throw new IOException("http "+s);
        else { ByteArrayOutputStream o=new ByteArrayOutputStream(); try(InputStream i=k.getInputStream()){ byte[] q=new byte[4096]; int n; while((n=i.read(q))>0) o.write(q,0,n); } JSONObject c2=new JSONObject(new String(o.toByteArray(),StandardCharsets.UTF_8)); soz=c2.getString("y"); Ayar.yaz("olcY",(int)(SystemClock.elapsedRealtime()-an0)); String yb=c2.optString("bas",""); if(!yb.isEmpty()) new Handler(Looper.getMainLooper()).post(()->Ayar.otoAd(kid,yb,true)); if(c2.has("kalan")) Ayar.kalan(c2.getInt("kalan")); }
      }catch(UnknownHostException|ConnectException e){ soz="İnternet yok galiba, aklım bulutlarda kaldı! Saat ve fıkra sorabilirsin."; kayit=false; }
      catch(Exception e){ soz="Kafam biraz dumanlandı. Bir daha söyler misin?"; kayit=false; }
      Matcher m=Pattern.compile("\\[\\s*HATIRLA\\s*:?\\s*([^\\]]+)\\]").matcher(soz); while(m.find()) Ayar.hatirla(m.group(1)); soz=m.replaceAll("").trim(); if(soz.isEmpty()) soz="Bunu defterime yazdım!";
      final String S=soz; final boolean K=kayit; new Handler(Looper.getMainLooper()).post(()->{ Ayar.ekle(kid,K?"z":"h",S); son.gel(new Cevap(S,null)); });
    }).start(); }
}
