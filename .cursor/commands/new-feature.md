# /new-feature

Kullanıcı mesajındaki isteği **tek bir geliştirme konusu** olarak ele al. Chat Türkçe. Kod tanımlayıcıları, dal adı ve commit mesajı İngilizce. `AGENTS.md` ve `.cursor/rules/` (conventional commits/branches) bağlayıcıdır.

Argüman yoksa konuyu sor; belirsizlikte varsayma.

Bu komut **iki ayrı onay** ister. Onay yoksa bir sonraki faza geçme.

---

## Faz 0 — Durum

- `git status` / mevcut dal: kirli, konu dışı değişiklik varsa dur; kullanıcıya söyle.
- `main` dışında bir daldaysan ve o dal başka bir konuya aitse, bu işi o dalda sürdürme.
- İlgili `docs/`, `specs/active/`, `specs/done/` dosyalarını oku. `specs/done/` düzenlenmez.

## Faz 1 — Kod tabanı analizi + plan (onay 1)

Kod yazma, dal açma, commit/push yok.

1. İstekle ilgili katmanları tara (domain, data, UI, bildirim, testler).
2. Plan üret (CreatePlan / Plan modu tercih). Planda:
   - mevcut davranış ve boşluk
   - yaklaşım ve dokunulacak dosyalar
   - TDD sırası (önce hangi testler)
   - önerilen dal adı: `feature/<short-name>` | `fix/<short-name>` | … (bir konu, kısa kebab-case)
   - önerilen conventional commit konusu
3. Kullanıcıdan **plan onayı** bekle. Red/düzeltmede planı güncelle; onaylanmadan Faz 2’ye geçme.

## Faz 2 — Test bazlı geliştirme

Plan onayından sonra uygula. Hâlâ **commit/push ve konu dalı yok** (çalışma ağacında kal).

1. Kırmızı test: yeni/değişen davranışı önce testle; testler zayıflatılmaz, silinmez, skip edilmez.
2. Yeşil: en az kodla geçir.
3. Gerekirse refactor; testler yeşil kalsın.
4. Doğrulama: `./scripts/check` varsa full (iç döngü `--fast` olabilir). Yoksa `./gradlew.bat :app:testDebugUnitTest` (JDK 21; Android Studio JBR 25 kullanma).
5. Konu dışı dosyalara dokunma.

Bitince kullanıcıya **temel test maddeleri** ver (Türkçe kontrol listesi): mutlu yol, boş/izin/hata, regresyon. Cihaz/emülatör maddelerini ayır. Otomatik testin kapsamadığı UI/OS davranışını yaz.

**Onay 2:** kullanıcı maddeleri doğrulamadan (veya “atlan, git’e geç” demeden) Faz 3’e geçme.

## Faz 3 — Dal + commit + push (onay 2 sonrası)

Konu başına **tam olarak bir dal**. Aynı dalda ikinci konu yok. `main`’e commit/push yok. Force-push yok. Hook atlama yok.

1. `feature/<short-name>` (veya plandaki type) yoksa oluştur; varsa yalnızca bu konunun dosyaları olsun.
2. İlgili dosyaları stage et; secret/build artefaktı ekleme.
3. Conventional Commit, emir kipinde, İngilizce: `feat(scope): …` / `fix(scope): …`
4. `git push -u origin HEAD`
5. Dal URL’sini ve commit özetini kullanıcıya yaz. PR isteme — istenmedikçe `gh pr create` yok.

---

## Yapma

- Plansız veya onaysız uygulama
- Test maddeleri onayından önce commit/push
- Bir dalda birden fazla konu
- Mevcut yeşil testleri kırmak, skip etmek, iddiayı yumuşatmak
- `main` üzerinde özellik geliştirmek ve oraya push
