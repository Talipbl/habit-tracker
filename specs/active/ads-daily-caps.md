# Günlük reklam tavanları (AdMob)

## Yerleşimler

| Yer | Format | Günlük tavan |
|-----|--------|--------------|
| Uygulama açılışı | App Open Ad | 1 |
| Seri kurtarma mini oyun yolu | Interstitial | 2 |

## Kurallar

- Açılış reklamı yalnızca soğuk start / process sonrası ilk `MainActivity`’de; onboarding tamamlanmadan gösterilmez.
- Warm resume’da App Open tekrar gösterilmez.
- Interstitial yalnızca mini oyun yoluna girişte (`startGames`); aynı oturumdaki 2.–3. oyunda yok.
- Jetonla kurtarma yolunda reklam yok.
- Yükleme veya gösterim başarısızsa akış bloklanmaz (fail-open).
- Günlük sayaç yalnızca başarılı gösterim sonrası artar.

## Teknik not

- **debug:** Google örnek App ID + test unit ID’leri (`buildTypes.debug`).
- **release:** AdMob hesap App ID + App Open / Interstitial unit ID’leri (`buildTypes.release`).
- Manifest App ID: `${admobAppId}` placeholder.
