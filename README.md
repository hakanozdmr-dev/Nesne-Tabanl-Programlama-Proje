# Akıllı Saksı Otomasyonu (7'den 70'e Tarım)

Nesne Tabanlı Programlama dersi kapsamında Java Swing kullanılarak geliştirilmiş masaüstü akıllı saksı ve bitki takip sistemidir.

## Proje Özellikleri

- **Nesne Yönelimli Mimari:** `Bitki` soyut (`abstract`) sınıfından türeyen `Sukulent`, `TropikalBitki` ve `CicekliBitki` alt sınıfları ile türe özel nem/sıcaklık eşik analizi ve sulama miktarı hesaplama.
- **Canlı Saksı Kartları:** Bitki türüne ve duruma (`İDEAL`, `DON RİSKİ`, `SU İSTİYOR`, `AŞIRI NEM`) göre görsel durum gösterimi, hızlı sulama (`Sula`) ve sıcaklık (`-2°` / `+2°`) kontrolü.
- **Detay ve Geçmiş Takibi:** Saksı kartına tıklandığında açılan detay penceresinde son nem ölçümleri grafiği ve manuel veri güncelleme.
- **Simülasyon ve Kayıtlar:** 5 saniyede bir çalışan canlı buharlaşma simülasyonu, yeni saksı ekleme, manuel sensör verisi test ekranı ve sistem kayıtları (log) penceresi.
- **Hata Yönetimi:** Geçersiz sayısal girişler ve sınır dışı değerler (`Nem %0–%100`, `Sıcaklık -20°C – 60°C`) için `try-catch` ve doğrulama kontrolleri.

## Klasör Yapısı

- `Nesne Tabanlı Programlama/AkilliSaksiOtomasyonu/src/` — Java kaynak kodları
- `Nesne Tabanlı Programlama/AkilliSaksiOtomasyonu/test/` — Birim testleri (`BitkiTest.java`)

## Derleme ve Çalıştırma

Komutları `Nesne Tabanlı Programlama/AkilliSaksiOtomasyonu` klasörü içinde çalıştırın:

```powershell
# Kaynak kodları derleme
javac -encoding UTF-8 -d out/production/AkilliSaksiOtomasyonu src/*.java

# Uygulamayı başlatma
java -cp out/production/AkilliSaksiOtomasyonu AkilliSaksiUygulamasi

# Birim testlerini derleme ve çalıştırma
javac -encoding UTF-8 -cp out/production/AkilliSaksiOtomasyonu -d out/test test/BitkiTest.java
java -cp "out/production/AkilliSaksiOtomasyonu;out/test" BitkiTest
```
