# AGENTS.md — Project Rules

> Habit Tracker — Kotlin/Compose alışkanlık uygulaması (varsayılan offline; isteğe bağlı Google/Firestore senkron). Hedef: ROADMAP MVP.

**Language: chat=tr · docs=tr** — kod tanımlayıcıları, dal adları ve commit mesajları İngilizce (`docs/conventions.md`).

## Kurallar

1. Mimari, domain, git, test ve güvenlik `docs/` altındadır; ajan işe başlamadan ilgili dosyayı okur.
2. Doğrulama sözleşmesi `./scripts/check`’tir. Tam kanıt full koşudur; iç döngü `./scripts/check --fast` olabilir.
3. Testleri zayıflatmak, silmek veya skip etmek yasaktır.
4. `specs/done/` gönderilmiş kayıttır; düzenlenmez. Davranış değişecekse yeni spec `specs/active/` altına yazılır.
5. Belirsizlikte varsayma; sor ve önerinle gerekçeni söyle.

## Nerede

| What | Where |
|---|---|
| Architecture · domain · conventions | `docs/architecture.md` · `docs/domain.md` · `docs/conventions.md` |
| Testing · security · git | `docs/testing.md` · `docs/security.md` · `docs/git.md` |
| ADRs | `project-docs/adr/` |
| Public web (GitHub Pages) | `docs/` (yalnızca herkese açık sayfalar) |
| Roadmap | `docs/ROADMAP.md` |
| Specs & plans | `specs/active/` · `specs/plans/` · `specs/done/` · `specs/backlog.md` |
| Verification | `scripts/check` |
| Yeni özellik akışı | Agent’da `/new-feature` (analiz → plan onayı → TDD → test maddeleri onayı → 1 dal + commit + push) |
