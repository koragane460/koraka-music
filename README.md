# Koraka

Aplikasi pemutar musik Android modern berbasis Kotlin & Jetpack Compose dengan fokus pada tipografi bersih, pengalaman lirik sinkron real-time, **Poster Studio**, dan rekomendasi musik cerdas berbasis **Gemini (Firebase AI Logic)**.

## Fitur Utama

- **Desain Editorial Minimalis** — Tema *Graphite* (gelap) & *Paper* (terang) dengan pilihan aksen netral (*Sage*, *Slate*, *Brass*, *Ink*) serta tiga gaya permukaan (*Liquid Glass*, *Normal*, *Default*).
- **Navigasi Pill Geser (Draggable)** — Bilah navigasi kapsul modern yang indikator aktifnya dapat ditekan & digeser ke kiri/kanan untuk berpindah halaman secara halus.
- **Pemutar Audio & Video** — Pemutaran penuh dari **Audius**, file audio lokal di perangkat, integrasi **YouTube Data API v3** / IFrame resmi, equalizer, bass boost, virtualizer, pitch & kecepatan putar.
- **Lirik Sinkron & Terjemahan** — Pencarian lirik otomatis via **LRCLIB** & **lyrics.ovh** dengan efek sapuan progres dan terjemahan kecil di bawah baris asli.
- **Eksplorasi Genre Interaktif & AI Kurasi** — Jelajahi mood, genre dengan hasil lagu & artis langsung, serta minta kurasi musik personal lewat **AI Kurasi (Gemini via Firebase AI Logic)**.
- **Poster Studio (1–4 Kartu & 3D)** — Ubah foto galeri menjadi poster musik interaktif dengan kontrol kemiringan, rotasi 3D, posisi, dan mode lapisan.
- **Pemeriksa Pembaruan GitHub Releases** — Cek versi terbaru langsung dari repositori GitHub Anda dan unduh APK rilis terbaru.
- **Bahasa Mengikuti Perangkat** — Bahasa awal otomatis menyesuaikan bahasa sistem perangkat (tersedia 24 bahasa dengan bendera negara).
- **Sinkronisasi Akun Google** — Login wajib menggunakan Google Sign-In (`CredentialManager`) untuk mengamankan favorit, playlist, dan preferensi di Firebase Firestore.

## Konfigurasi Proyek (Aman untuk GitHub)

> **Penting:** File `.env`, `local.properties`, dan file keystore (`*.jks`, `*.keystore`) sudah dimasukkan ke `.gitignore` agar rahasia **tidak pernah** ikut ter-push ke GitHub.

1. Clone repositori:
   ```bash
   git clone https://github.com/USERNAME/koraka.git
   cd koraka
   ```
2. Buat file `.env` dari `.env.example` (jangan pernah di-commit):
   ```bash
   cp .env.example .env
   ```
3. Isi kunci YouTube Data API v3 di `.env`:
   ```env
   YOUTUBE_API_KEY=KUNCI_YOUTUBE_DATA_API_V3_ANDA
   ```
4. Buka di **Android Studio** terbaru dan sinkronkan Gradle, lalu jalankan build debug:
   ```bash
   ./gradlew assembleDebug
   ```

## Membuat Paket Rilis APK di GitHub

1. Buat keystore upload pribadi (sekali saja, **jangan di-push ke GitHub**):
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
2. Build APK rilis dengan variabel environment:
   ```bash
   export KEYSTORE_PATH="$(pwd)/my-upload-key.jks"
   export STORE_PASSWORD="password-keystore"
   export KEY_PASSWORD="password-key"
   ./gradlew assembleRelease
   ```
   File APK akan tersedia di `app/build/outputs/apk/release/app-release.apk`.
3. Di repositori GitHub Anda:
   - Buka tab **Releases** → **Draft a new release**.
   - Isi **Tag version** (mis. `v1.0.0`) sesuai `versionName` di `app/build.gradle.kts`.
   - Unggah file `app-release.apk` ke bagian **Attach binaries**.
   - Tulis catatan perubahan lalu klik **Publish release**.
4. Pengguna Koraka dapat mengisi `USERNAME/koraka` di **Setelan → Pembaruan GitHub** untuk mendapatkan notifikasi rilis baru secara otomatis.

## Teknologi

- Kotlin, Jetpack Compose, Material 3
- Typography: **Sora**, **DM Sans**, **IBM Plex Mono**
- Navigation, ViewModel, Coroutines & StateFlow
- Media3 ExoPlayer, Room Database, DataStore Preferences
- Retrofit, OkHttp, Moshi, Coil
- Firebase Auth (Google Sign-In), Cloud Firestore, Firebase App Check & Firebase AI Logic (Gemini)

## Privasi & Ketentuan

- [Kebijakan Privasi (Markdown)](PRIVACY_POLICY.md)
- Halaman siap publish via GitHub Pages: `docs/privacy-policy.html` (aktifkan **Settings → Pages → Branch: main → Folder: /docs** di repositori GitHub Anda).

## Catatan YouTube Music

Login Google di Koraka menggunakan Firebase Auth (`CredentialManager`) untuk identitas akun & sinkronisasi library Koraka. Akses playlist pribadi YouTube Music memerlukan OAuth tambahan dengan scope `https://www.googleapis.com/auth/youtube.readonly` pada Google Cloud project Anda.
