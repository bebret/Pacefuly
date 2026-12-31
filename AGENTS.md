# AGENTS.md — Pacefuly

Panduan singkat untuk agent/model yang melanjutkan pekerjaan di repo ini.
Dokumen lengkap proyek: [`pacefuly-project.md`](./pacefuly-project.md). Daftar
pekerjaan berikutnya: [`TODO.md`](./TODO.md).

## Ringkasan proyek

- Aplikasi Android native: Kotlin, Jetpack Compose, Material 3, MVVM + UDF.
- Package `com.example.pacefuly` (masih `applicationId` contoh, belum ganti).
- Balas user dalam bahasa Indonesia; string UI di `res/values/strings.xml`.
- Backend AI terpisah (Node.js, repo `bebret/AI-Task-Breaker`), alamat lokal di
  `BuildConfig.TASK_BREAKER_BASE_URL` (`app/build.gradle.kts`, default
  `http://127.0.0.1:7860/`). Kalau backend mati, fitur AI harus gagal dengan
  pesan ramah, bukan crash.

## Build & verifikasi

- JDK ada di `.tools/jdk-21...` (atau JDK 17+ di mesin).
- `./gradlew.bat testDebugUnitTest lintDebug assembleDebug`
- Install ke emulator: `adb install -r app/build/outputs/apk/debug/app-debug.apk`
  (adb: `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`, AVD
  `Medium_Phone_API_37.0`). Verifikasi UI bisa lewat
  `adb shell uiautomator dump /sdcard/ui.xml`.
- Emulator tidak punya Play Store → `PremiumBilling` menampilkan pesan "Play
  Store tidak tersedia"; trial 7 hari tetap bisa dipakai.
- Preferensi app bisa dicek/diubah lewat
  `adb shell run-as com.example.pacefuly cat shared_prefs/<file>.xml`
  (`pacefuly_session`, `pacefuly_auth`, `pacefuly_premium`, dll).

## Konvensi kode

- Satu fitur = `feature/<nama>/` berisi `Screen` + `ViewModel` + `UiState` +
  `Event`; data di `feature/<nama>/data/`.
- Store lokal: `object` singleton + `SharedPreferences` + `StateFlow`, di-`init`
  di `MainActivity` (`ThemeStore`, `SessionStore`, `AuthStore`, `VaultStore`,
  `PremiumStore`, `CompanionStore`, `CustomAvatarStore`, `TaskPlanStore`,
  `FocusTimerStore`).
- Gaya UI: warna dari `core/designsystem` (`Ink`, `Muted`, `Lavender`,
  `CardBlue`, `CardPeach`, `FieldBackground`, `SurfaceElevated`, ...), kartu
  sudut 22dp, tombol `PrimaryButton`/`SecondaryButton`, teks bahasa Indonesia.
- Setiap fitur utama punya entry point eksplisit di Beranda (grid menu 2×2 di
  `HomeScreen`: AI Task Breaker, AI Companion, Dopamine Vault, Pacefuly
  Premium); Empathy & Focus di bottom bar.
- Jangan pernah edit/tulis file di `.commandcode/`; jangan commit `.commandcode/`
  (sudah di-`.gitignore`). Commit tanpa trailer `Co-authored-by`.

## Status fitur (per 31 Des 2026)

- **Dark mode** — `ThemeStore` + `DarkPacefulyPalette`, system bar ikut tema,
  toggle di Profil.
- **Freemium + Play Billing** (`feature/premium`, `billing-ktx` 8.3.0):
  - Paket: Free / Trial 7 hari sekali (`PremiumStore.startTrial`) / Premium
    (`PremiumBilling` → Google Play langganan).
  - Batas Free (`PremiumRules`): AI Task Breaker 5 aksi AI/hari (breakdown +
    sub-breakdown), Companion 20 pesan/hari, avatar kustom 1 seumur akun,
    Empathy AI terkunci. Trial & Premium tanpa batas.
  - Product ID langganan: `pacefuly_premium_monthly` — **belum didaftarkan di
    Play Console** (lihat TODO bagian 3).
  - Kuota dicek/consumed di ViewModel (AI: consume saat request sukses;
    Companion: consume saat kirim; avatar: consume saat generate sukses).
  - Paywall: error + tautan "Buka Premium" di Task Breaker, Companion, avatar;
    Empathy menampilkan layar terkunci. Entry: tile Beranda + baris Profil.
- **Auth lokal (MVP)** (`feature/auth/data`):
  - `AuthStore` (`pacefuly_auth` prefs) menyimpan `LocalAccount` (email,
    displayName, salt, passwordHash). Password di-hash PBKDF2-HmacSHA1 100k +
    salt acak (`PasswordHasher`), tanpa plaintext.
  - `AuthRepository.register/login/resetPassword` → `AuthOutcome`; sengaja
    sederhana supaya gampang ditukar ke Firebase/backend nanti.
  - Register menolak email duplikat; Login validasi password; "Lupa password?"
    = dialog reset lokal (email + password baru) di `LoginScreen`.
  - Tombol Google & Apple sudah dihapus (Google Sign-In ditunda sampai migrasi
    Firebase). Hapus akun ikut `AuthStore.clear()`; sign out menyimpan akun.
  - Catatan: sesi lama yang dibuat sebelum fitur ini tidak punya akun lokal,
    jadi setelah keluar harus daftar akun baru.
- **Preferensi ramah sensorik** — checkbox di Register disimpan di
  `SessionStore.sensoryFriendly()` (default `true`); dipakai untuk default
  Focus Room (`hapticOnEnd = !sensoryFriendly`) dan indikator mengetik
  Companion tanpa animasi berkedip.
- **Onboarding** (`feature/onboarding`) — layar sambutan sekali tampil sebelum
  Splash/Beranda (flag `SessionStore.onboardingSeen()` / `markOnboardingSeen`),
  berisi maskot, ringkasan fitur, dan opsi ramah sensorik yang langsung
  tersimpan lewat `SessionStore.setSensoryFriendly()`.
- **Focus timer di background** (`feature/focus`) — `FocusTimerService`
  foreground service tipe `specialUse` (`FOREGROUND_SERVICE`,
  `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS`) dengan notifikasi
  senyap + chronometer countdown; `FocusTimerStore` (`pacefuly_focus`) menyimpan
  sesi Running/Paused di `endAtMillis`. `FocusViewModel` jadi `AndroidViewModel`
  dan memulihkan sesi saat dibuat (sisa waktu dihitung dari jam dinding; sesi
  yang sudah habis saat app mati langsung `complete()` + reward). Izin
  notifikasi diminta dari `FocusScreen` saat Start/Resume.
- **Beranda dirapikan** — background `bg_watercolor` ikut scroll (tinggi 620dp)
  lalu di-fade gradient ke `PurpleBackground` (alpha 0.12 di dark mode), header +
  bintang (tombol 48dp buka Dopamine Vault), grid menu 2×2 (`MenuTile`), kartu
  afirmasi pakai `Row` dengan emblem hati di kanan (tanpa gambar pohon).
- **Unit test** (36 test; JUnit + MockK + Turbine + coroutines-test):
  `PremiumRulesTest`, `PasswordHasherTest`, `VaultRulesTest` (existing),
  `TaskBreakerViewModelTest`, `FocusViewModelTest`. `FocusViewModel` menerima
  `FocusSessionStore` & `FocusTimerController` (default implementasi asli)
  supaya bisa diuji dengan fake; `testOptions.unitTests.isReturnDefaultValues = true`.

## Verifikasi yang sudah dilakukan (emulator)

- Freemium: trial 7 hari aktif, batas Free muncul di Task Breaker (kuota habis),
  Companion, avatar, Empathy terkunci; tautan "Buka Premium" ke layar Premium;
  pesan Play Store tidak tersedia.
- Auth: register (hash+salt tersimpan), login password salah (error), reset
  password (info sukses), login password baru, register email duplikat (error),
  hapus akun membersihkan `pacefuly_auth`.
- Ramah sensorik: default getaran Focus mati; register dengan opsi dimatikan →
  `sensory_friendly=false` dan getaran jadi default on.
- Beranda: grid menu, tile navigasi, kartu afirmasi tidak overlap.
- Onboarding: tampil sekali saat pertama buka, opsi ramah sensorik tersimpan.
- Unit test: `./gradlew testDebugUnitTest` → 36 test lolos (termasuk
  TaskBreakerViewModel & FocusViewModel).
- Focus timer: service foreground + notifikasi muncul saat mulai; pause
  menghentikan service; force-stop lalu buka app memulihkan sesi Running
  (sisa waktu dari `endAtMillis`); sesi yang habis saat app mati langsung
  selesai + reward dan `pacefuly_focus` dibersihkan.

## Berikutnya (lihat TODO.md untuk detail)

- Empathy AI on-device (CameraX + MediaPipe, opt-in, tanpa simpan frame).
- Shared Desk, deploy backend HTTPS + URL produksi, rate limit server,
  moderasi & alur krisis.
- Google Sign-In via Firebase + penyimpanan sesi terenkripsi.
- Kesiapan Play Store: produk langganan di Play Console, `applicationId` final,
  signing, privacy policy, Data safety, content rating, aset toko, closed
  testing. CI (`.github/workflows/ci.yml`), predictive back, keep rules R8, dan
  unit test ViewModel sudah ada.
