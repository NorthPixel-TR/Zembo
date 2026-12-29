# Zembo

Android ekranında gezen, konuşan piksel maskot.

**[Zembo.apk indir](https://github.com/NorthPixel-TR/Zembo/raw/main/Zembo.apk)** (Android 8 ve üstü)

- Bütün uygulamaların üstünde gezer, sürüklenir, dokununca yazarak ya da konuşarak sohbet eder.
- "Saat kaç" deyince saati avuçlarının üstünde gösterir.
- Video açılınca kanepe ve patlamış mısır, oyun açılınca televizyon ve konsol gelir.
- Hangi uygulamanın açık olduğunu 10 saniyede bir yoklar; "Hangi oyundayım?" deyince söyler.
- Sohbette satranç oynar: hamleyi gpt-oss (OpenAI'ın açık modeli) seçer, seviyesi oynayana göre ayarlanır. İki taş takımı var (önce Lichess'in Cburnett'i gelir, istenirse Staunty).
- Kaleme basınca o anki ekranı görür ve ona göre yanıt verir; Among Us'ta gidilecek yolu söyler (`Goz.bir`). Ayarlar'dan kapatılır.
- Kendini günceller (`Guncel.java`): yeni sürüm Wi-Fi'da iner, özeti tutarsa ekran kapanınca kurulur.
- İlk açılışta kendini sürprizle tanıtır (`Ilk.java`). Sürpriz bozulmasın diye kurulum penceresinde "Kadraj yeni sürüm" adı ve kara simge görünür; ana ekrana Zembo adı ve simgesiyle gelir, telefonun uygulama ayarlarında kurulum adı kalır.
- Kendi sesiyle konuşur. Ses telefonda üretilir, dosyası (138 MB) Wi-Fi'da bir kez iner.
- Sohbetlerin adını konusuna göre kendi koyar.
- "Uyku vakti"nde yatağına girer, telefon açılınca uyanır.
- Sevdiğin şeyleri telefondaki not defterine yazar.
- "10 dakika sonra haber ver", "yarın 8'de ödevi hatırlat" deyince vakti gelince söyler ve bildirim gönderir (hatırlatmalar yalnızca telefonda durur).

Resimler `cizim/kareler.py`, sesler `cizim/sesler.py` ile üretildi.

## Derleme

`gizli.properties` dosyası (depoya konmaz): `BEYIN` sohbet sunucusunun adresi, `ANAHTAR` imza dosyası, `SIFRE` imza şifresi, `AD` ve `LAKAP` kime özel olduğu. Ses için [sherpa-onnx 2.0.4](https://github.com/k2-fsa/sherpa-onnx/releases/tag/v2.0.4) AAR'ından `classes.jar` → `app/libs/sherpa-onnx-2.0.4.jar`, `jni/arm64-v8a` içindeki `libonnxruntime.so` ve `libsherpa-onnx-jni.so` → `app/src/main/jniLibs/arm64-v8a/`. Sonra `gradle assembleRelease`.

## Lisanslar

Satranç taşları: `lisans/taslar.txt`. Ses motoru: sherpa-onnx (Apache 2.0), ONNX Runtime (MIT). Ses modeli: [Supertonic 3](https://huggingface.co/Supertone/supertonic-3), Supertone (model OpenRAIL-M, kod MIT).

## Gizlilik

Ekrana yalnızca oyun açıkken bakar; görüntü telefonda okunur (ML Kit), kaydedilmez, gönderilmez. Açık uygulamanın yalnızca adı, satrançta da tahtanın durumu yapay zekâya gider. Sohbet yanıtları için yazılanlar ve not defteri sohbet sunucusuna gider, orada saklanmaz. Claude sohbetine yazılanlar ise sunucuda en çok 30 gün durur; yanıtları yapay zekâ Claude yazar, Zembo'yu yapan kişi de okuyabilir.
