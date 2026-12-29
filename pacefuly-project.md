# Pacefuly — Project Document

> Teman produktivitas yang mengerti ritme-mu.
> Aplikasi mobile Android (Kotlin, arsitektur MVVM) untuk membantu pengguna yang mengalami task paralysis. Target akhir: dipublikasikan di Google Play Store.

Desain: https://www.figma.com/design/U6NNRBBu4EBHpJa63Zgvd9/Pacefuly

---

## 1. Tujuan

- **Tujuan produk:** mengurangi rasa kewalahan saat menghadapi tugas besar lewat micro-step, fokus yang ramah sensorik, dan apresiasi tanpa hukuman.
- **Tujuan proyek:** merilis aplikasi ke Google Play Store (production).
- **Platform:** Android (native Kotlin). iOS bukan target saat ini (opsi masa depan: Kotlin Multiplatform).

## 2. Fitur

| # | Fitur | Prioritas |
|---|---|---|
| 1 | Auth (email, Google), onboarding, opsi ramah sensorik | MVP |
| 2 | AI Task Breaker (teks, opsional suara) | MVP |
| 3 | Sensory-Friendly Focus Timer (+ ambient sound) | MVP |
| 4 | Dopamine Vault, Reward, No-Shame System | MVP |
| 5 | AI Companion (chat + avatar preset) | Tahap 2 |
| 6 | Custom Companion / avatar generator + galeri | Tahap 2 |
| 7 | Ambient Shared Desk (presence) | Tahap 3 |
| 8 | Freemium + Free Trial (Play Billing) | Tahap 3 |
| 9 | Empathy AI / Emotional Mirror (kamera, on-device) | Tahap 4 (prototipe dulu) |

## 3. Kebutuhan Fungsional (ringkas)

**Auth & profil**
- Daftar/login email-password dan Google Sign-In.
- Simpan nama panggilan dan preferensi ramah sensorik.
- Hapus akun dari dalam aplikasi (wajib untuk Play Store, lihat bagian 6).

**Task Breaker**
- Input tugas bahasa sehari-hari, output berupa daftar micro-step (judul + estimasi menit).
- Centang step memicu reward; ada aksi "pecah lagi".
- Task dan progres tersimpan lokal (Room), sinkron ke cloud opsional.

**Focus Timer**
- Durasi 15/25/50 menit; berjalan benar saat layar mati atau app di background.
- Akhir sesi tanpa alarm keras: transisi warna, animasi, getaran halus.
- Ambient sound (hujan, angin, kafe) tersedia offline.

**Vault & No-Shame**
- XP per step selesai; koleksi karakter, item, banner, frame.
- Tidak ada streak hangus atau penalti; layar "welcome back" yang ramah saat pengguna lama tidak membuka app.

**Companion**
- Chat dengan persona companion, respons streaming, riwayat tersimpan.
- Custom avatar dari prompt, galeri pribadi, hapus/ganti kapan saja.
- Check-in lembut saat sesi fokus panjang.

**Shared Desk**
- Ruang 2D bergaya lo-fi/pixel; menampilkan kehadiran pengguna lain tanpa kamera, suara, atau chat.

**Empathy AI**
- Opt-in eksplisit; deteksi dilakukan di perangkat; tidak ada frame yang diunggah atau disimpan.
- Saat sinyal tegang terdeteksi: tawarkan istirahat 5 menit atau pecah tugas lagi.
- Tersedia sebagai fitur premium dengan free trial 1 minggu.

## 4. Kebutuhan Non-Fungsional

- **Privasi:** minimisasi data, persetujuan eksplisit untuk kamera, kebijakan privasi publik, kepatuhan UU PDP Indonesia (data wajah termasuk data biometrik).
- **Keamanan:** API key LLM/image generation hanya di backend; HTTPS; token auth di EncryptedSharedPreferences/DataStore terenkripsi.
- **Performa & baterai:** analisis kamera dengan frame rate rendah; timer berbasis timestamp.
- **Aksesibilitas:** mode ramah sensorik (kontras lembut, animasi dapat dikurangi), dukungan dark mode, ukuran teks dinamis, content description.
- **Keamanan konten AI:** moderasi prompt dan hasil gambar, penanganan topik krisis pada chat companion (arahkan ke bantuan profesional), tidak mengklaim diagnosis medis.
- **Offline:** task, timer, vault, dan ambient sound harus berfungsi tanpa internet; fitur AI butuh koneksi.

## 5. Arsitektur

**Pola:** MVVM dengan aliran data satu arah (UDF).

```
UI (Jetpack Compose)  →  ViewModel (UiState: StateFlow, Event)  →  Repository (interface)  →  Data source (Room / DataStore / Remote API)
```

- Satu layar = `Screen` + `ViewModel` + `UiState` + `Event`.
- Struktur paket per fitur: `feature/taskbreaker`, `feature/focus`, `feature/companion`, `feature/vault`, `feature/empathy`, `core/*`.
- Isolasi modul Empathy AI (`CameraAnalyzer` mengeluarkan `Flow<StressSignal>` agar model ML bisa diganti).
- Pemetaan lengkap layar Figma ke ViewModel/Repository ada di dokumen terpisah (hasil diskusi).

## 6. Persyaratan Rilis di Google Play

> Hasil pengecekan per 21 Nov 2026. Selalu verifikasi ulang di Play Console dan Play Console Help sebelum submit.

**Akun & proses**
- Akun Google Play Developer (biaya pendaftaran satu kali) beserta verifikasi identitas.
- **Akun personal yang dibuat setelah 13 Nov 2023:** wajib closed test dengan minimal **12 tester yang opt-in terus-menerus selama 14 hari** sebelum bisa mengajukan akses production. Internal testing dan open testing tidak dihitung. Rekrut lebih dari 12 tester untuk mengantisipasi yang keluar. Estimasi realistis untuk rilis pertama: sekitar 3 minggu.
- Akun organisasi tidak terkena aturan 12 tester, tetapi butuh verifikasi bisnis (misalnya nomor D-U-N-S) yang bisa memakan waktu lama.

**Teknis**
- **Target API level 36 (Android 16)** wajib untuk aplikasi baru dan update sejak 31 Agu 2026. Perhatikan perubahan perilaku Android 16, termasuk predictive back (jangan bergantung pada `onBackPressed`).
- Unggah dalam format **Android App Bundle (.aab)**, gunakan **Play App Signing**.
- Gunakan versi Android Studio, AGP, dan Compose BOM stabil terbaru yang kompatibel dengan compileSdk yang disyaratkan.

**Kebijakan & deklarasi di Play Console** (verifikasi detail terkini sebelum submit)
- URL **kebijakan privasi** yang dapat diakses publik.
- Formulir **Data safety**: wajib mengungkap data yang dikumpulkan (akun, konten chat, data wajah/kamera bila relevan, identifier).
- **Content rating** dan **target audience** (hindari menargetkan anak-anak; aplikasi ini ditujukan untuk remaja/dewasa).
- **Penghapusan akun:** karena ada pembuatan akun, sediakan opsi hapus akun dalam aplikasi dan tautan web untuk permintaan penghapusan.
- **Konten AI generatif:** sediakan mekanisme pelaporan konten AI di dalam aplikasi dan pastikan ada moderasi.
- **Aplikasi kesehatan/kesejahteraan mental:** isi deklarasi terkait; hindari klaim diagnosis atau pengobatan, tampilkan disclaimer.
- **Izin sensitif:** kamera (jelaskan kegunaan), foreground service (deklarasikan tipe, misalnya `camera`, `mediaPlayback`), alarm tepat waktu (`SCHEDULE_EXACT_ALARM` butuh justifikasi; `USE_EXACT_ALARM` hanya untuk aplikasi alarm/kalender).
- **Pembayaran:** produk digital (premium/langganan) wajib memakai **Google Play Billing**.
- Aset toko: ikon, feature graphic, screenshot, deskripsi, kategori.

## 7. Framework & Library yang Dapat Digunakan

**Inti Android**
| Kebutuhan | Pilihan |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigasi | Navigation Compose |
| State/Async | ViewModel, StateFlow, Kotlin Coroutines/Flow |
| Dependency injection | Hilt (alternatif: Koin) |
| Penyimpanan lokal | Room, DataStore |
| Tugas latar | WorkManager, foreground service |

**Jaringan & backend**
| Kebutuhan | Pilihan |
|---|---|
| HTTP client | Retrofit + OkHttp, atau Ktor Client |
| Serialisasi | kotlinx.serialization (atau Moshi) |
| Backend proxy AI | Ktor, Spring Boot (Kotlin), atau Node.js; deploy ke Cloud Run / VPS / container |
| Auth & data (opsi cepat) | Firebase Authentication, Firestore/Realtime Database, Cloud Storage; alternatif Supabase |
| Presence realtime | Firebase Realtime Database, Supabase Realtime, atau WebSocket (Ktor) |
| Penyimpanan gambar | Firebase Storage / S3-compatible storage |

**AI**
| Kebutuhan | Pilihan |
|---|---|
| Task breaker & chat companion | API LLM (mis. Claude API, Gemini, atau OpenAI) lewat backend, output terstruktur JSON |
| Generator avatar | API image generation (lewat backend) + filter moderasi |
| Input suara | `SpeechRecognizer` (Android) |
| Empathy AI | CameraX + MediaPipe Face Landmarker (on-device); ML Kit Face Detection sebagai pelengkap |

**Media & visual**
| Kebutuhan | Pilihan |
|---|---|
| Animasi reward | Lottie (lottie-compose) |
| Audio ambient | Media3 (ExoPlayer) |
| Gambar | Coil |
| Dunia 2D Shared Desk | Compose Canvas + sprite sheet (alternatif: libGDX, hanya jika perlu game-like) |
| Haptic | `VibrationEffect` / `HapticFeedback` |

**Monetisasi & kualitas**
| Kebutuhan | Pilihan |
|---|---|
| Langganan | Google Play Billing Library (opsional RevenueCat) |
| Crash & analytics | Firebase Crashlytics, Firebase Analytics (perhatikan Data safety) |
| Testing | JUnit, MockK, Turbine (Flow), Compose UI Test |
| CI/CD | GitHub Actions, Fastlane (opsional) |
| Distribusi beta | Play Console closed testing, Firebase App Distribution |

## 8. Roadmap

1. **Fondasi:** setup proyek, tema/design system dari Figma, navigasi, Auth.
2. **MVP:** Task Breaker, Focus Timer, Reward/Vault/No-Shame.
3. **Closed testing:** rilis build ke closed testing sedini mungkin untuk memulai hitungan 14 hari (jika akun personal baru).
4. **Tahap 2:** Companion chat, avatar preset, lalu custom avatar generator.
5. **Tahap 3:** Shared Desk sederhana, Freemium + Billing.
6. **Tahap 4:** prototipe Empathy AI, evaluasi akurasi, baterai, dan privasi sebelum rilis.
7. **Persiapan rilis:** kebijakan privasi, Data safety, content rating, aset toko, pengajuan akses production.

## 9. Risiko Utama

| Risiko | Mitigasi |
|---|---|
| Akurasi deteksi emosi wajah rendah dan berpotensi bias | Opt-in, tombol manual "aku kewalahan", sinyal perilaku sebagai pendamping, hindari klaim medis |
| Kamera tidak bisa jalan di background (Android 11+) | Desain notifikasi empati hanya saat app terlihat/foreground |
| Biaya API LLM dan gambar | Rate limit, kuota Free vs Premium, caching |
| Konten tidak pantas pada avatar generator dan chat | Moderasi prompt + output, pelaporan konten, batas harian |
| Penolakan review Play Store | Data safety akurat, kebijakan privasi lengkap, deklarasi izin sensitif jelas |
| Terlambat membuka closed testing | Mulai rekrut tester dan unggah build awal lebih cepat |

## 10. Pertanyaan Terbuka

- Desain tab Profile (pengaturan sensorik, galeri, akun) belum ada di Figma.
- Sinkronisasi cloud atau lokal saja untuk MVP?
- Jenis akun Play Console: personal atau organisasi?
- Model bisnis akhir: batas fitur Free vs Premium, harga langganan.
