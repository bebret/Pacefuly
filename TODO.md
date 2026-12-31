# Daftar Pekerjaan Selanjutnya

Status per 30 Des 2026. Urutan mengikuti prioritas: fungsional → integrasi → rilis → kualitas.

## 1. Fungsional

- [ ] **Auth asli** — login/register/lupa password lokal sudah jalan (akun tersimpan di perangkat, password di-hash PBKDF2 + salt via `AuthRepository`/`AuthStore`); sisa: Google Sign-In (nanti saat migrasi ke Firebase) dan penyimpanan sesi terenkripsi.
  - [x] Putuskan: Firebase Auth / backend sendiri, atau eksplisit lokal-saja untuk MVP. → **Lokal-saja dulu**; antarmuka `AuthRepository` (register/login/reset) disiapkan supaya gampang ditukar ke Firebase/backend.
  - [ ] Google Sign-In — ditunda sampai migrasi auth; tombol Google & "Continue with Apple" sudah dihapus dari layar Login supaya tidak ada tombol mati.
  - [x] Alur lupa password — dialog reset lokal di layar Login (email + password baru), mengganti hash akun di perangkat.
  - [x] Simpan & pakai pilihan "ramah sensorik" dari layar Register — tersimpan di `SessionStore`, dipakai sebagai default Focus Room (getaran sesi selesai mati) dan indikator mengetik Companion tanpa animasi berkedip.
  - [ ] Ganti `SessionStore` (SharedPreferences biasa) ke DataStore terenkripsi / EncryptedSharedPreferences.
- [x] **Focus timer aman di background** — `FocusTimerService` (foreground service tipe `specialUse` + notifikasi tenang tanpa suara dengan chronometer) berjalan selama sesi; `FocusTimerStore` menyimpan sesi Running/Paused; `FocusViewModel` memulihkan timer setelah proses mati dari `endAtMillis` (sesi yang selesai saat app ditutup langsung dituntaskan + diberi reward). Izin `POST_NOTIFICATIONS` diminta saat mulai; pause/reset/complete menghentikan service.
- [ ] **Empathy AI** — implementasi on-device:
  - [ ] CameraX + MediaPipe Face Landmarker, frame rate rendah.
  - [ ] Layar consent opt-in eksplisit; tidak ada frame yang diunggah/disimpan.
  - [ ] Sinyal tegang → tawarkan istirahat 5 menit atau pecah tugas lagi.
  - [ ] Disclaimer non-medis.
- [x] **Onboarding** — `OnboardingScreen` tampil sekali sebelum Splash/Beranda: maskot, ringkasan 3 fitur, dan opsi ramah sensorik yang langsung tersimpan ke `SessionStore` (flag `onboarding_seen`).
- [x] **Dark mode** — `ThemeStore` + `DarkPacefulyPalette` di `Color.kt`, `PacefulyTheme(darkTheme)`, system bar ikut tema, dan toggle di Profil.
- [ ] **Shared Desk** (Tahap 3) — ruang 2D kehadiran tanpa kamera/suara/chat.
- [x] **Freemium + Play Billing** (Tahap 3) — paket Free vs Premium (kuota AI Task Breaker 5 aksi/hari, Companion 20 pesan/hari, avatar kustom 1, Empathy AI terkunci), masa coba gratis 7 hari, langganan bulanan via Google Play Billing (`PremiumStore`, `PremiumBilling`, layar Premium, kartu di Beranda & Profil). Sisa integrasi: daftarkan produk langganan di Play Console (lihat bagian 3).

## 2. Backend & integrasi

Repo backend: [bebret/AI-Task-Breaker](https://github.com/bebret/AI-Task-Breaker).

- [ ] Deploy backend ke hosting HTTPS (Hugging Face Spaces Docker / Cloud Run / VPS).
- [ ] Ganti `TASK_BREAKER_BASE_URL` dari `http://127.0.0.1:7860/` ke URL produksi; batasi cleartext `localhost` hanya untuk debug.
- [ ] Kuota/rate limit per pengguna untuk mencegah penyalahgunaan API key LLM. (Kuota harian Free/Premium sudah ada di klien lewat `PremiumStore`; rate limit di sisi server belum.)
- [ ] Moderasi konten AI + mekanisme lapor konten di dalam aplikasi (wajib Play).
- [ ] Penanganan topik krisis pada chat companion (arahkan ke bantuan profesional).

## 3. Kesiapan rilis Play Store

- [ ] Ganti `applicationId` `com.example.pacefuly` ke ID final (mis. `com.pacefuly.app`).
- [ ] Release signing config + keystore (keystore tidak ikut di-commit), aktifkan Play App Signing.
- [ ] Daftarkan produk langganan Premium di Play Console: product ID `pacefuly_premium_monthly` (subscription, base plan bulanan), lalu uji pembelian di internal testing dengan akun lisensi.
- [ ] URL kebijakan privasi publik.
- [ ] Formulir Data safety (akun, konten chat, data kamera bila relevan).
- [ ] Content rating & target audience (remaja/dewasa, bukan anak-anak).
- [ ] Tautan/opsi hapus akun (in-app sudah ada; tambahkan tautan web jika diperlukan).
- [ ] Deklarasi konten AI generatif.
- [ ] Deklarasi aplikasi kesehatan/kesejahteraan mental + disclaimer.
- [ ] Justifikasi izin sensitif: kamera (saat Empathy AI aktif), `RECORD_AUDIO` (sudah ada), tipe foreground service (`specialUse` untuk `FocusTimerService`, perlu penjelasan di Play Console), `POST_NOTIFICATIONS`, alarm tepat waktu bila dipakai.
- [x] Dukungan predictive back — `android:enableOnBackInvokedCallback="true"` di manifest; navigasi pakai Navigation Compose + `BackHandler`, tanpa `onBackPressed`.
- [ ] Aset toko: ikon launcher final (sekarang masih bawaan template), feature graphic, screenshot, deskripsi, kategori.
- [ ] Closed testing 12 tester selama 14 hari (untuk akun Google Play personal baru) — mulai rekrut seawal mungkin.

## 4. Kualitas & repositori

- [x] Unit test `TaskBreakerViewModel` & `FocusViewModel` (JUnit + MockK + Turbine + kotlinx-coroutines-test): `TaskBreakerViewModelTest` (9) dan `FocusViewModelTest` (9) — total 36 test lolos. `FocusViewModel` sekarang menerima `FocusSessionStore` & `FocusTimerController` (implementasi aslinya tetap default) supaya bisa diuji.
- [x] GitHub Actions CI: `.github/workflows/ci.yml` menjalankan `./gradlew testDebugUnitTest lintDebug assembleDebug` (JDK 21 + Android SDK, upload laporan test).
- [x] Keep rules R8 untuk build release (`app/src/main/keepRules/rules.keep`): aturan kotlinx.serialization + Retrofit/OkHttp; `assembleRelease` lolos.
- [ ] Review `EmpathyScreen` copy saat fitur kamera sudah ada (sekarang menulis "versi ini masih manual").
