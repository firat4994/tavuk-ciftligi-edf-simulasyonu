# Preemptive EDF & Laxity – Tavuk Çiftliği Simülasyonu

## Proje Bilgileri

- Üniversite: İstanbul Sabahattin Zaim Üniversitesi
- Bölüm: Bilgisayar Mühendisliği
- Ders: Gerçek Zamanlı Programlama
- Ders Kodu: BIM321-26-BIM
- Programlama Dili: Java
- Grafik Arayüzü: Java Swing

## Projenin Amacı

Bu proje, sınırlı kaynak kapasitesi altında gerçek zamanlı görev zamanlama algoritmalarının çalışma mantığını modellemek amacıyla geliştirilmiştir.

Sistemde 10 tavuk ve aynı anda en fazla 3 tavuğun yem yiyebildiği bir yemlik bulunmaktadır.

## Kullanılan Yöntemler

- Earliest Deadline First (EDF)
- Preemptive Scheduling
- Laxity (Esneklik Süresi)
- Multithreading
- ReentrantLock ve Condition
- Oransal tokluk hesaplaması
- Dinamik yemleme
- Thread senkronizasyonu

## Sistem Özellikleri

- 90 saniyelik gerçek zamanlı simülasyon
- Dinamik öncelik hesaplaması
- Kritik durumlarda yemlikten çıkarma
- Yeme ve tokluk göstergelerinin senkronizasyonu
- Açlıktan ölme sayacının yönetimi
- Zaman-doygunluk grafiği

## Deney Sonuçları

| Senaryo | İlk Sürümde Ölen | Son Sürümde Ölen |
|---|---:|---:|
| Normal veri seti | 3 | 0 |
| Zor veri seti | 6 | 0 |
| Çok zor veri seti | 7 | 1 |

Çok zor veri setinde hayatta kalma oranı %30'dan %90'a yükselmiştir.

## Kurulum ve Çalıştırma

Programın çalıştırılması için Java JDK kurulu olmalıdır.

1. GitHub üzerinden projeyi ZIP olarak indirin.
2. ZIP dosyasını bir klasöre çıkartın.
3. `CALISTIR.bat` dosyasını çalıştırın.
4. Açılan menüden deney numarasını seçin.

### Deney Seçenekleri

| Seçim | Veri seti | Canlı tavuk | Ölen tavuk | Başarı oranı |
|---|---|---|---|---|
| 1 | Normal | 10 | 0 | %100 |
| 2 | Zor | 10 | 0 | %100 |
| 3 | Çok zor | 9 | 1 | %90 |

Tablodaki sonuçlar, deney seçim menüsü eklenmeden önce gerçekleştirilen 90 saniyelik simülasyonlardan elde edilmiştir.

Her deney aynı EDF + Laxity algoritmasını kullanmaktadır. Yalnızca C, T ve S parametreleri değişmektedir.

### Manuel Çalıştırma

```bash
javac -encoding UTF-8 *.java
java Main
```

Simülasyon 90 saniye sürmektedir. Simülasyon sonunda tavukların doygunluk grafiği oluşturulmaktadır.

### Hızlı Test

```bash
java Main test
```

Hızlı test modu mevcuttur ancak güncellenen menülü sürümde henüz başarıyla doğrulanmamıştır.

## Geliştirme Süreci

Projenin ilk sürümünde klasik EDF algoritması kullanılmıştır. Geliştirme sürecinde oransal tokluk hesaplaması, dinamik yemleme, ölüm sayacının yenilenmesi ve Laxity tabanlı öncelik kontrolü sisteme dahil edilmiştir.

Bu geliştirmelerle gereksiz yemlik değişimlerinin ve tavuk kayıplarının azaltılması hedeflenmiştir.

## Sonuç

Proje; gerçek zamanlı zamanlama, eşzamanlılık, kritik alan yönetimi ve sınırlı kaynak paylaşımı kavramlarının uygulamalı olarak incelenmesini sağlamaktadır.

## Proje Raporu

[Proje raporunu görüntülemek için tıklayınız.](Tavuk_Ciftligi_Proje_Raporu.pdf)
