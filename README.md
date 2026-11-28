# 🎵 Kibidify

> **Spotify'a aşırı hafif, minimal depolama tüketen, tamamen özelleştirilebilir ve akıllı öneri motoruna sahip modern bir alternatif.**

---

## ✨ Özellikler

- 🪶 **Aşırı Hafif & Düşük Depolama (Ultra-Lightweight):**
  - Spotify'ın 200MB+ APK'sı ve gigabaytlarca önbellek şişkinliğine karşı **5-7 MB APK** boyutu ve **50MB ile sınırlandırılmış akıllı önbellek**.
  - Saf ses akışı (**Opus 160kbps / AAC**), video yüklemesi yok, veri tasarrufu maksimum.
- 🎨 **Tamamen Özelleştirilebilir Arayüz (Customizable UI):**
  - **4 Farklı Çalıcı Düzeni:**
    1. *Modern Kart Görünümü:* Şık Spotify tarzı kapak ve kontroller.
    2. *Zen / Minimalist:* Sıfır dikkat dağınıklığı, sadece müzik ve tipografi.
    3. *Retro Plak (Vinyl):* Dönen nostaljik plak animasyonu.
    4. *Karaoke Sözler (Lyrics):* Kayan ve tıklanabilir senkronize şarkı sözleri.
  - **Dinamik Renk Motoru:** Şarkı kapağından otomatik renk paleti çıkarma (Monet), AMOLED Saf Siyah, Cyberpunk Neon, Gün Batımı Amber vb.
- 📻 **Kişisel Akıllı Radyo (Autoplay Engine):**
  - Şarkı bittiğinde müzik durmaz. Dinleme zevkine ve atlama (skip) geçmişine göre sıradaki şarkıyı yapay zeka algoritması gibi telefon içinde seçip kesintisiz çalar.
- 🎙️ **Senkronize Şarkı Sözleri:**
  - LRCLIB açık kaynak kütüphanesi ile anlık kayan sözler.
- 📱 **Arka Planda Çalma & Kilit Ekranı:**
  - Android Media3 & MediaSessionService ile ekran kapalıyken bile kesintisiz oynatma ve kilit ekranı bildirim kontrolleri.

---

## 🛠️ Mimari & Teknoloji

- **Dil:** Kotlin (1.9.24)
- **UI:** Jetpack Compose + Material 3 + AndroidX Palette
- **Ses Motoru:** AndroidX Media3 (ExoPlayer - Audio Core Only, ProGuard/R8 Full Mode)
- **API:** Multi-instance Piped API (YouTube Music audio stream extractor)
- **Şarkı Sözü:** LRCLIB Synced Lyrics API
- **Görsel & Önbellek:** Coil ImageLoader + LRU Disk/Memory Cache

---

## 📦 APK Çıkarma (Build)

### Yöntem 1: GitHub Actions (En Kolay & Tek Tıkla)
Proje kökünde `.github/workflows/build-apk.yml` dosyası hazırdır. Bu repoyu GitHub'a yüklediğinde GitHub Actions otomatik olarak APK'yı derler ve **Releases / Artifacts** kısmından telefonuna indirip hemen kurabilirsin.

### Yöntem 2: Android Studio ile
1. Android Studio'yu aç ve `D:\Codes\Vibe Coding\Kibidify` klasörünü seç.
2. Gradle senkronizasyonu tamamlandığında üst menüden:
   **Build > Build Bundle(s) / APK(s) > Build APK(s)**
3. `app/build/outputs/apk/release/app-release.apk` dosyasını telefonuna atıp kur!

### Yöntem 3: Konsoldan
`build_apk.bat` dosyasını çalıştırarak doğrudan derleme başlatabilirsin.
