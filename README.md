# Pil Tasarruf Yap

Tek dokunuşla acil pil tasarrufu. Büyük anahtarı aç, telefon onlarca ayarı birden kısar. Kapat, her şey olduğu gibi geri gelir.

Samsung Galaxy A35 (One UI) için yazıldı. Diğer Android 8+ cihazlarda da çalışır, ancak bazı satırlar cihaza göre etki etmeyebilir.

## Ne yapar

Anahtar açılınca şu ayarlar uygulanır:

| Ayar | Değer |
| --- | --- |
| Hareket yumuşaklığı | Standart (60 Hz) |
| Karanlık mod | Açık |
| Uyarlanabilir parlaklık | Kapalı, parlaklık kısık |
| Always On Display | Kapalı |
| Titreşim ve dokunma geri bildirimi | Kapalı |
| Konum | Kapalı |
| Wi-Fi ve Bluetooth taraması | Kapalı |
| Animasyonlar | Kapalı |
| Dokunma, tuş ve şarj sesleri | Kapalı |
| Çözünürlük | HD+ (ekranın 2/3'ü) |
| Güç tasarrufu modu | Açık |

Uçak modu, Wi-Fi, Bluetooth, 5G ve veri tasarrufu gibi uygulamanın kendi başına değiştiremediği ayarlar listede kısayol olarak durur. Satıra dokunmak ilgili ayar sayfasını açar.

## Geri alma

Her ayarın eski değeri uygulamadan önce kaydedilir. Anahtar kapanınca hepsi tek tek yazılır ve yazılan değerin gerçekten tuttuğu kontrol edilir. Geri alınamayan bir şey kalırsa ekranda eksik sayısı görünür ve uygulama bir sonraki açılışta tekrar dener.

## Otomatik çalışma

- Anahtar açılıp kapanırken telefon kısa titrer.
- Pil yüzde 5'e düşünce ve şarj olmuyorsa tasarruf kendiliğinden açılır. Elle kapatırsan pil yüzde 5'in üstüne çıkana kadar tekrar açılmaz.
- Bunun için arka planda küçük bir izleme servisi çalışır. Telefon yeniden başlayınca servis kendi kendine geri gelir.
- Tasarruf açılınca Vekil adlı eşlik eden uygulama durdurulur, kapanınca önceden açıksa yeniden başlatılır. Vekil yüklü değilse bu adım sessizce atlanır.

## Kurulum

Gereksinimler: JDK 21, Android SDK, USB hata ayıklama açık bir telefon.

```
gradle assembleDebug
.\install.ps1
```

`install.ps1` uygulamayı kurar ve iki izni adb ile verir:

```
adb shell pm grant com.pilapk android.permission.WRITE_SECURE_SETTINGS
adb shell appops set com.pilapk WRITE_SETTINGS allow
```

Bu izinler olmadan Secure ve Global ayarları yazılamaz. Bildirim izni de verilmelidir, aksi halde izleme servisinin bildirimi görünmez.

## Yapı

- `MainActivity`: arayüz, tamamı kodla çizilir, XML yerleşim yok.
- `Saver`: ayarları uygulayan ve geri alan ortak mantık.
- `PilService`: pili izleyen ön plan servisi.
- `BootReceiver`: açılışta servisi başlatır.

Ek kütüphane yoktur, AndroidX kullanılmaz.