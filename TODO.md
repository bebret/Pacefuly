# Daftar Pekerjaan Selanjutnya

Status per 30 Des 2026. Urutan mengikuti prioritas: fungsional → integrasi → rilis → kualitas.

## 1. Fungsional

- [ ] **Auth asli** — `LoginViewModel`/`RegisterViewModel` saat ini hanya dummy: submit langsung `onSignedIn()`, tombol Google/Apple dan "Lupa password" belum berfungsi.
  - [ ] Putuskan: Firebase Auth / backend sendiri, atau eksplisit lokal-saja untuk MVP.
  - [ ] Google Sign-In (dan hapus tombol "Continue with Apple" yang tidak relevan di Android).
  - [ ] Alur lupa password.
  - [ ] Simpan & pakai pilihan "ramah sensorik" dari layar Register (sekarang hanya state UI).
  - [ ] Ganti `SessionStore` (SharedPreferences biasa) ke DataStore terenkripsi / EncryptedSharedPreferences.
- [ ] **Focus timer aman di background** — tambah foreground service + notifikasi (tipe `mediaPlayback`/timer), pulihkan state timer setelah proses mati. Saat ini timer hanya berbasis timestamp di `FocusViewModel`.
- [ ] **Empathy AI** — implementasi on-device:
  - [ ] CameraX + MediaPipe Face Landmarker, frame rate rendah.
  - [ ] Layar consent opt-in eksplisit; tidak ada frame yang diunggah/disimpan.
  - [ ] Sinyal tegang → tawarkan istirahat 5 menit atau pecah tugas lagi.
  - [ ] Disclaimer non-medis.
- [ ] **Onboarding** — layar awal termasuk opsi ramah sensorik (sesuai kebutuhan fungsional).
- [ ] **Dark mode** — `PacefulyTheme` masih `lightColorScheme` saja; ada referensi desain dark mode di `AI Chat Companion Dark Mode.png` dan `Color.kt`.
- [ ] **Shared Desk** (Tahap 3) — ruang 2D kehadiran tanpa kamera/suara/chat.
- [ ] **Freemium + Play Billing** (Tahap 3) — langganan, free trial, batas fitur Free vs Premium.

## 2. Backend & integrasi

Repo backend: [bebret/AI-Task-Breaker](https://github.com/bebret/AI-Task-Breaker).

- [ ] Deploy backend ke hosting HTTPS (Hugging Face Spaces Docker / Cloud Run / VPS).
- [ ] Ganti `TASK_BREAKER_BASE_URL` dari `http://127.0.0.1:7860/` ke URL produksi; batasi cleartext `localhost` hanya untuk debug.
- [ ] Kuota/rate limit per pengguna untuk mencegah penyalahgunaan API key LLM.
- [ ] Moderasi konten AI + mekanisme lapor konten di dalam aplikasi (wajib Play).
- [ ] Penanganan topik krisis pada chat companion (arahkan ke bantuan profesional).

## 3. Kesiapan rilis Play Store

- [ ] Ganti `applicationId` `com.example.pacefuly` ke ID final (mis. `com.pacefuly.app`).
- [ ] Release signing config + keystore (keystore tidak ikut di-commit), aktifkan Play App Signing.
- [ ] URL kebijakan privasi publik.
- [ ] Formulir Data safety (akun, konten chat, data kamera bila relevan).
- [ ] Content rating & target audience (remaja/dewasa, bukan anak-anak).
- [ ] Tautan/opsi hapus akun (in-app sudah ada; tambahkan tautan web jika diperlukan).
- [ ] Deklarasi konten AI generatif.
- [ ] Deklarasi aplikasi kesehatan/kesejahteraan mental + disclaimer.
- [ ] Justifikasi izin sensitif: kamera (saat Empathy AI aktif), `RECORD_AUDIO` (sudah ada), tipe foreground service, alarm tepat waktu bila dipakai.
- [ ] Dukungan predictive back (`android:enableOnBackInvokedCallback`), hindari `onBackPressed`.
- [ ] Aset toko: ikon launcher final (sekarang masih bawaan template), feature graphic, screenshot, deskripsi, kategori.
- [ ] Closed testing 12 tester selama 14 hari (untuk akun Google Play personal baru) — mulai rekrut seawal mungkin.

## 4. Kualitas & repositori

- [ ] Unit test untuk `TaskBreakerViewModel` dan `FocusViewModel` (JUnit, MockK, Turbine).
- [ ] GitHub Actions CI: `./gradlew testDebugUnitTest lintDebug assembleDebug`.
- [ ] Cek keep rules R8 untuk build release (`app/src/main/keepRules/rules.keep`).
- [ ] Review `EmpathyScreen` copy saat fitur kamera sudah ada (sekarang menulis "versi ini masih manual").
