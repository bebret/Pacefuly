# Pacefuly

> Teman produktivitas yang mengerti ritme-mu.

Aplikasi Android native (Kotlin, Jetpack Compose, MVVM) untuk membantu pengguna
yang mengalami *task paralysis* memecah tugas jadi langkah kecil, fokus dengan
tenang, dan merayakan progres tanpa hukuman.

Dokumen lengkap proyek: [`pacefuly-project.md`](./pacefuly-project.md).

## Fitur saat ini

- Splash, onboarding, Login, Register, dan profil (akun & sesi tersimpan lokal di perangkat)
- **AI Task Breaker** — pecah tugas jadi micro-step, input teks & suara, pecah sub-langkah
- **Focus Room** — timer 15/25/50/kustom berbasis timestamp, tetap jalan di background (foreground service + notifikasi tenang), animasi lembut, getaran halus, ambient sound offline (hujan, angin, kafe)
- **Dopamine Vault** — XP, level, koleksi item, no-shame system & welcome back
- **AI Companion** — chat streaming, avatar preset, generator avatar kustom
- **Freemium + Play Billing** — paket Free vs Premium, masa coba gratis 7 hari, langganan bulanan lewat Google Play Billing

## Backend

Fitur AI memakai backend terpisah: [bebret/AI-Task-Breaker](https://github.com/bebret/AI-Task-Breaker)
(Node.js + Express). Untuk pengembangan lokal, jalankan backend di port `7860`
lalu arahkan `TASK_BREAKER_BASE_URL` di [`app/build.gradle.kts`](./app/build.gradle.kts)
ke alamat tersebut (default `http://127.0.0.1:7860/`, bisa lewat `adb reverse`).

## Menjalankan

```bash
./gradlew assembleDebug
./gradlew installDebug
```

Prasyarat: JDK 17+ (repo menyertakan `.tools/jdk-21`), Android SDK, dan Android Studio.

## Struktur

```
app/src/main/java/com/example/pacefuly/
├── core/designsystem     # tema, warna, tipografi, komponen
├── core/session          # SessionStore (preferensi sesi lokal)
├── feature/auth          # splash, login, register
├── feature/home          # beranda
├── feature/taskbreaker   # AI Task Breaker + focus per-step
├── feature/focus         # Focus Room + ambient sound
├── feature/vault         # Dopamine Vault, reward, welcome back
├── feature/companion     # AI Companion chat + avatar
├── feature/empathy       # Empathy AI (check-in manual, terkunci di paket Free)
├── feature/premium       # Freemium: paket Free/Trial/Premium, kuota, Play Billing
├── feature/profile       # profil & hapus akun
└── navigation            # route, bottom bar, transisi
```
