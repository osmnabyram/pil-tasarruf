<p align="center">
  <img src="docs/banner.svg" alt="Pil Tasarruf" width="900">
</p>

<p align="center">
  Tek dokunuşla acil pil tasarrufu. Büyük anahtarı aç, telefon onlarca ayarı birden kısar. Kapat, her şey olduğu gibi geri gelir.
</p>

<p align="center">
  <img src="docs/ekran.png" alt="Ana ekran" width="300">
</p>

Samsung Galaxy A35 (One UI) için yazıldı. Android 8 ve üstündeki diğer cihazlarda da çalışır, ancak bazı satırlar cihaza göre etki etmeyebilir.

## Nasıl çalışır

```mermaid
flowchart LR
    A([Anahtar]) -->|aç| B[Eski değerleri kaydet]
    B --> C[Ayarları kıs]
    C --> D[Vekil'i durdur]
    D --> E[Titret]
    E --> F((Tasarruf açık))
    F -->|kapat| G[Kayıtlı değerleri yaz]
    G --> H{Hepsi tuttu mu?}
    H -->|evet| I[Vekil açıksa geri başlat]
    H -->|hayır| J[Eksik sayısını göster, sonraki açılışta tekrar dene]
    I --> K[Titret]
    K --> L((Normal))
```

Pil yüzde 7'ye düşünce aynı akış kendiliğinden başlar:

```mermaid
flowchart LR
    S[15 dakikada bir kontrol] --> Q{Yüzde 7 veya altı ve şarj yok?}
    Q -->|evet| R{Daha önce tetiklendi mi?}
    Q -->|hayır| S
    R -->|hayır| T[Tasarrufu aç]
    R -->|evet| S
    T --> S
```

Şarj takılınca tasarruf en geç bir sonraki kontrolde kapanır. Kendiliğinden açıldıysa pil yüzde 7'nin üstüne çıkınca da kapanır. Şarjdayken elle açarsan açık kalır.

Elle kapatırsan pil yüzde 7'nin üstüne çıkana ya da şarj takılana kadar tekrar açılmaz.

## Ne kısar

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

## Geri alma güvencesi

Her ayarın eski değeri uygulamadan önce kaydedilir. Anahtar kapanınca hepsi tek tek yazılır ve yazılan değerin gerçekten tuttuğu okunarak doğrulanır. Geri alınamayan bir şey kalırsa ekranda eksik sayısı görünür ve uygulama bir sonraki açılışta tekrar dener. Ekran zaman aşımı gibi kullanıcının hiç değişmesini istemeyeceği ayarlara dokunulmaz.

## Vekil entegrasyonu

Tasarruf açılınca Vekil adlı eşlik eden uygulama durdurulur. Kapanınca, tasarruf onu kendisi durdurduysa yeniden başlatılır. Vekil yüklü değilse bu adım sessizce atlanır. İletişim imza düzeyinde bir izinle korunur, yani yalnızca aynı anahtarla imzalı uygulamalar tetikleyebilir.

## Kurulum

Hazır APK için [Releases](https://github.com/osmnabyram/pil-tasarruf/releases/latest) sayfasından PilTasarruf.apk dosyasını indir. Android 8 (API 26) ve üstündeki tüm cihazlarda kurulur, her işlemci mimarisini destekler. Kurduktan sonra aşağıdaki iki adb iznini bir kez vermek gerekir.

Kaynaktan derlemek için:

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

Bu izinler olmadan Secure ve Global ayarları yazılamaz. Pil yüzde 7'de otomatik açılmanın çalışması için uygulamayı Samsung pil ayarlarında kısıtlanmamış yapmak gerekebilir.

## Yapı

| Dosya | Görevi |
| --- | --- |
| `MainActivity` | Arayüz, tamamı kodla çizilir, XML yerleşim yok |
| `Saver` | Ayarları uygulayan ve geri alan ortak mantık |
| `PilService` | Yaklaşık 15 dakikada bir pile bakan kısa iş (sürekli açık kalmaz) |
| `BootReceiver` | Açılışta ve güncellemede kontrolü kurar |

Ek kütüphane yoktur, AndroidX kullanılmaz.