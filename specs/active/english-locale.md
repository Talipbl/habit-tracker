# İngilizce ikinci dil

## Özet

Uygulama metinleri varsayılan olarak sistem diline göre seçilir: dil Türkçe ise Türkçe, değilse İngilizce. Ayarlar’da Sistem / Türkçe / English seçimi vardır. Onboarding sağ üstte tema uyumlu TR / EN değiştirici bulunur.

## Davranış

- Varsayılan kaynaklar İngilizcedir (`values/`). Türkçe metinler `values-tr/` altındadır.
- Dil tercihi cihaz-yereldir ve buluta senkronlanmaz. Varsayılan `Sistem`dir.
- Sistem seçiliyken sistem dili `tr` / `tr-*` ise Türkçe; diğer tüm dillerde İngilizce arayüz gösterilir.
- Ayarlar’dan Türkçe veya English seçilirse sistem dilinden bağımsız o dil kullanılır.
- Onboarding TR / EN değiştiricisi açık dil seçer; seçim Ayarlar’daki dil tercihiyle aynı kayda yazılır.
- Bugün tarihi, detay takvim ay adı ve gün kısaltmaları aynı kuralı izler; örneğin Almanca telefonda İngilizce ay adı kullanılır.
- Gün sayıları çoğul kaynaklarla yazılır (`1 day` / `2 days`; Türkçede `gün`).
- Uygulama içi yasal “son güncelleme” tarihi dile göre gelir. Genel web sayfası `?lang=tr` veya `?lang=en` ile açılır.
- Bildirim kanalı adı ve açıklaması locale değişince yenilenir.
- Android 13+ `localeConfig` desteklenen dilleri `en` ve `tr` olarak bildirir.

## Kapsam dışı

Play Store liste metinleri, `docs/` HTML sayfalarının yeniden yazılması, Google SDK ham hata iletilerinin yerelleştirilmesi.
