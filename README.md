<p align="center">
  <img src="res/app_logo_512.png" alt="Alışkanlık Takibi Logo" width="96" />
</p>

<h1 align="center">Alışkanlık Takibi (Habit Tracker)</h1>

<p align="center">
  Kotlin ve Jetpack Compose ile geliştirilmiş, varsayılan olarak çevrimdışı çalışan (offline-first) ve isteğe bağlı Google/Firestore senkronizasyonu sunan modern bir Android alışkanlık takip uygulaması.
</p>

---

## Ekran Görüntüleri

<table>
  <tr>
    <td align="center">
      <img src="screenshots/01-onboarding.jpg" width="190" alt="Karşılama" /><br />
      <sub>Karşılama</sub>
    </td>
    <td align="center">
      <img src="screenshots/02-onboarding-sync.jpg" width="190" alt="Bulut Yedekleme" /><br />
      <sub>Bulut Yedekleme</sub>
    </td>
    <td align="center">
      <img src="screenshots/03-today.png" width="190" alt="Bugün" /><br />
      <sub>Bugün</sub>
    </td>
    <td align="center">
      <img src="screenshots/04-new-habit.png" width="190" alt="Yeni Alışkanlık" /><br />
      <sub>Yeni Alışkanlık</sub>
    </td>
  </tr>
</table>

<table>
  <tr>
    <td align="center">
      <img src="screenshots/05-trophy-celebration.jpg" width="190" alt="Kupa Kutlaması" /><br />
      <sub>Kupa Kutlaması</sub>
    </td>
    <td align="center">
      <img src="screenshots/06-achievements.jpg" width="190" alt="Başarılar" /><br />
      <sub>Başarılar</sub>
    </td>
    <td align="center">
      <img src="screenshots/07-settings.png" width="190" alt="Ayarlar" /><br />
      <sub>Ayarlar</sub>
    </td>
  </tr>
</table>

## Özellikler

- **Günlük Takip ve Seri (Streak):** Alışkanlık oluşturma, düzenleme, arşivleme, günlük check-in, aylık takvim ve 7/30 gün tamamlanma oranları.
- **Başarılar ve Kupalar:** İlerlemeye göre açılan kupalar, kutlama animasyonları ve seri kurtarma (streak rescue) jetonları.
- **Hatırlatıcılar:** Alışkanlık bazlı yerel bildirimler, özelleştirilebilir bildirim sesi ve akşam seri hatırlatıcısı.
- **Kişiselleştirme:** Açık / Koyu / Sistem teması, haftanın ilk günü seçimi ve uygulama içi Türkçe / English dil desteği.
- **Çevrimdışı Öncelikli Mimari:** Tüm veriler varsayılan olarak cihazda (Room + DataStore) tutulur; isteğe bağlı olarak Google ile giriş yapılıp Firestore üzerinden cihazlar arası senkronize edilebilir.

## Teknoloji Yığını

- **Dil & Arayüz:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Mimari & DI:** MVVM, Hilt, Coroutines & Flow
- **Yerel Veri:** Room, Jetpack DataStore
- **İsteğe Bağlı Bulut:** Firebase Authentication (Credential Manager / Google Sign-In), Cloud Firestore

## Kurulum ve Derleme

**Gereksinimler:** Android Studio Ladybug+ (veya JDK 17–21) · `minSdk 26` · `compileSdk 35`

```bash
# Debug APK derleme
./gradlew :app:assembleDebug

# Birim testlerini çalıştırma
./gradlew :app:testDebugUnitTest
```

> **Not:** Uygulama varsayılan olarak çevrimdışı çalışır ve ek yapılandırma olmadan derlenebilir. İsteğe bağlı Google giriş ve Firestore senkronizasyonunu etkinleştirmek için kendi Firebase projenizden alacağınız `google-services.json` dosyasını `app/` dizinine yerleştirebilirsiniz (örnek şablon: `app/google-services.json.example`).
