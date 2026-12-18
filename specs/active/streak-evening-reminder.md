# Gün sonu seri kaybetme hatırlatması

Ayarlar’da aç/kapa ve saat (varsayılan açık, 21:00).

Alarm günde bir kez tetiklenir. Bildirim yalnızca bugün planlı, aktif, tamamlanmamış ve `currentStreak > 0` alışkanlıklar için tek özet olarak gider. Liste boşsa bildirim yok; alarm yine yarın aynı saate kurulur.

Kanal: `streak_evening`. Boot ve uygulama açılışında yeniden planlanır.
