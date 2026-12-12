# OKULUM

Mehmet Cengiz Akdağ tarafından geliştirilen, çocukların öğrenmesini oyunlaştırılmış etkinliklerle destekleyen Android uygulaması.

## Uygulama bölümleri
- 20 kısa okuma metni; kolay, orta ve ileri seviyeler, anlama soruları.
- Türkçe TTS seslendirme; ses hızı ve metin boyutu ayarı; renkli hece görünümü.
- 50 bilgi sorusu: Türkçe, matematik, fen, İngilizce, dikkat ve temel İslami bilgiler.
- Okul öncesi: renkler, şekiller, sayılar, günlük yaşam ve öz bakım etkinlikleri.
- Bilim ve keşif: bitkiler, uzay, su, ses, geri dönüşüm ve güvenli gözlem etkinlikleri.
- İngilizce kelimeler ve kısa günlük ifadeler.
- BİLSEM zihin atölyesi: örüntü, dikkat, sınıflandırma ve akıl yürütme.
- Hafıza eşleştirme oyunu ve mini görevler.
- Değerler ve İslami eğitim.
- Ebeveyn paneli, çocuk adı ve yerel gelişim göstergeleri.
- Cihazda saklanan ilerleme, yıldızlar ve paylaşılabilir metin raporu.

## Teknik
- Kotlin + Jetpack Compose
- Yerel içerik ve SharedPreferences; Firebase veya üyelik zorunluluğu yoktur.
- Android telefon ve Android TV/Leanback başlatıcı kategorisi.
- GitHub Actions ile debug APK derlemesi.

## Sınırlamalar
İlerleme ve raporlar bu cihazda tutulur; cihazlar arasında bulut eşitlemesi yoktur. Seslendirme Android cihazın Türkçe TTS motoruna bağlıdır. Bu sürüm debug APK'dır; mağaza dağıtımı için imzalı release yapılandırması ve gerçek cihaz kabul testleri ayrıca yapılmalıdır.
