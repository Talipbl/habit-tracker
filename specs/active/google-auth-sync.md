# İsteğe bağlı Google giriş + Firestore senkron

## Özet

Hesap zorunlu değildir. Uygulama giriş olmadan yerel (Room + DataStore) çalışır. Kullanıcı Ayarlar’dan Google ile giriş yaparsa alışkanlıklar, loglar ve tercih özeti Firestore’a senkronlanır. Çıkışta yerel veri silinmez; senkron durur.

## Hesap

- Giriş: Ayarlar → Google ile giriş (Firebase Auth + Credential Manager).
- Çıkış: Auth oturumu kapanır; Room/DataStore aynen kalır.
- Today / Habits vb. ekranlarda giriş zorunluluğu yok.

## Senkron

- Yerel kaynak: Room (`habits`, `habit_logs`) + DataStore özeti.
- Uzak: `users/{uid}/habits/{syncId}`, `users/{uid}/logs/{syncId}`, `users/{uid}/prefs/app`.
- Çakışma: `updatedAtEpochMs` last-write-wins; eşitlikte soft-delete üstün.
- Log birleşimi: `(habitSyncId, dateEpochDay)` tek kayıt.
- Silme: soft-delete (`isDeleted`); sorgular silinmemişleri gösterir.
- Ağ hatası: yerel kullanım devam; Ayarlar’da son durum/hata metni.

## Tetikleyiciler

1. Başarılı giriş sonrası tam reconcile (pull → merge → yaz → push).
2. Oturum açıkken uygulama açılışında reconcile.
3. Oturum açıkken yerel habit/log/prefs yazımından sonra push isteği.

## Kapsam dışı

Zorunlu giriş, özel REST backend, manuel conflict UI, çok hesap birleştirme sihirbazı.
