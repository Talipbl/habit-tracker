# ADR 0002 — İsteğe bağlı Firebase Auth + Firestore senkron

## Durum

Kabul edildi.

## Bağlam

Uygulama cihaz-içi (Room + DataStore) başladı. Kullanıcı Google hesabı ile yedekleme ve çok cihaz senkronu istiyor; giriş zorunlu olmamalı.

## Karar

- Firebase Authentication (Google Sign-In) + Cloud Firestore.
- Room yerel kaynak olarak kalır (UI, hatırlatıcılar, offline).
- Giriş isteğe bağlı; çıkışta yerel veri korunur.
- Çapraz cihaz kimliği için `syncId` (UUID); çakışmada LWW (`updatedAtEpochMs`); silmeler soft-delete.

## Sonuçlar

- `google-services.json` geliştirici makinesinde gerekir (gitignore).
- Ağ ve Firebase bağımlılığı eklenir; birim testler fake arayüzlerle Firebase’siz kalır.
- Ürün metni “yalnızca cihazda”dan “varsayılan yerel, isteğe bağlı bulut”a güncellenir.
