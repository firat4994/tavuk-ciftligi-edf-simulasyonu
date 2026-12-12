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

Bilgisayarınızda Java JDK kurulu olmalıdır.

Windows ortamında CALISTIR.bat dosyasını çalıştırarak simülasyonu başlatabilirsiniz.

Manuel derleme ve çalıştırma komutları:

    javac -encoding UTF-8 *.java
    java Main

Hızlı simülasyon testi için TEST.bat dosyası kullanılabilir.

## Geliştirme Süreci

Projenin ilk sürümünde klasik EDF algoritması kullanılmıştır. Geliştirme sürecinde oransal tokluk hesaplaması, dinamik yemleme, ölüm sayacının yenilenmesi ve Laxity tabanlı öncelik kontrolü sisteme dahil edilmiştir.

Bu geliştirmelerle gereksiz yemlik değişimlerinin ve tavuk kayıplarının azaltılması hedeflenmiştir.

## Sonuç

Proje; gerçek zamanlı zamanlama, eşzamanlılık, kritik alan yönetimi ve sınırlı kaynak paylaşımı kavramlarının uygulamalı olarak incelenmesini sağlamaktadır.
