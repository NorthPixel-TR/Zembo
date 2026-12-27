# Zembo

Android ekranında gezen, konuşan piksel maskot.

**[Zembo.apk indir](https://github.com/NorthPixel-TR/Zembo/raw/main/Zembo.apk)** (Android 8 ve üstü)

- Bütün uygulamaların üstünde gezer, sürüklenir, dokununca yazarak ya da konuşarak sohbet eder.
- "Saat kaç" deyince saati avuçlarının üstünde gösterir.
- Video açılınca kanepe ve patlamış mısır, oyun açılınca televizyon ve konsol gelir.
- "Uyku vakti"nde yatağına girer, telefon açılınca uyanır.
- Sevdiğin şeyleri telefondaki not defterine yazar.
- "10 dakika sonra haber ver", "yarın 8'de ödevi hatırlat" deyince vakti gelince söyler ve bildirim gönderir (hatırlatmalar yalnızca telefonda durur).

Resimler `cizim/kareler.py`, sesler `cizim/sesler.py` ile üretildi.

## Derleme

`gizli.properties` dosyası (depoya konmaz): `BEYIN` sohbet sunucusunun adresi, `ANAHTAR` imza dosyası, `SIFRE` imza şifresi, `AD` ve `LAKAP` kime özel olduğu. Sonra `gradle assembleRelease`.

## Gizlilik

Ekrana yalnızca oyun açıkken bakar; görüntü telefonda okunur (ML Kit), kaydedilmez, gönderilmez. Sohbet yanıtları için yazılanlar ve not defteri sohbet sunucusuna gider, orada saklanmaz. Claude sohbetine yazılanlar ise sunucuda en çok 30 gün durur; yanıtları yapay zekâ Claude yazar, Zembo'yu yapan kişi de okuyabilir.
