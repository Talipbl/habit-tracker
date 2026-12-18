# İlk açılış onboarding

## Özet

Uygulama ilk kez açıldığında (veya `onboarding_completed` bayrağı yokken) 3 sayfalık tanıtım + Google giriş / üyeliksiz devam seçenekleri gösterilir. Tamamlanınca bayrak yerel DataStore’a yazılır; sonraki açılışlarda Today açılır.

## Davranış

- Giriş zorunlu değildir (ADR 0002).
- Üyeliksiz devam: Firebase anonymous yok; yalnızca bayrak set + Today.
- Google başarı: bayrak set + reconcile + Today.
- Google hata: bayrak yazılmaz; kullanıcı onboarding’de kalır, hata mesajı gösterilir.
- `onboarding_completed` cihaz-yereldir; Firestore prefs senkronuna dahil değildir.
- Ayarlar’daki Google giriş aynı kalır.

## Sayfalar

1. Günlük takip
2. Seri ve hatırlatıcılar
3. İsteğe bağlı yedekleme + CTA’lar

## Kapsam dışı

Zorunlu giriş, anonymous auth, onboarding’i Ayarlar’dan yeniden açma.
