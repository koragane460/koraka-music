# Kebijakan Privasi — Koraka

*Terakhir diperbarui: Desember 2026*

Kebijakan Privasi ini menjelaskan bagaimana aplikasi **Koraka** mengumpulkan, menggunakan, dan melindungi informasi Anda.

## 1. Data Akun yang Digunakan
Saat Anda masuk melalui **Google Sign-In**, Koraka menerima informasi dasar (nama tampilan, alamat email, dan foto profil) via Firebase Authentication hanya untuk sinkronisasi lagu favorit, playlist, artis yang diikuti, dan preferensi Anda di Firebase Firestore.

## 2. Izin Perangkat
Koraka hanya meminta izin minimal:
- `INTERNET` — untuk streaming musik, lirik, AI Kurasi, sinkronisasi cloud, dan pengecekan rilis GitHub.
- `ACCESS_NETWORK_STATE` — untuk memeriksa konektivitas jaringan.

Pemilihan foto untuk **Poster Studio** dan file audio lokal memakai Android Photo Picker / Storage Access Framework tanpa meminta izin akses penuh ke seluruh galeri perangkat.

## 3. Layanan Pihak Ketiga
- **Firebase Authentication, Cloud Firestore & App Check** (Google)
- **Gemini via Firebase AI Logic** (Google) untuk rekomendasi pada fitur AI Kurasi
- **Audius, Deezer, dan YouTube** untuk katalog dan pemutaran musik/video
- **LRCLIB & lyrics.ovh** untuk lirik tersinkron
- **GitHub Releases API** untuk memeriksa versi APK terbaru (opsional)

## 4. Penyimpanan Lokal & Kontrol Data
Riwayat putar dan setelan disimpan secara lokal melalui Room dan DataStore. Anda dapat menghapus riwayat, mereset preferensi, atau keluar dari akun kapan saja melalui menu **Setelan**.

## 5. Keamanan & Penjualan Data
Koraka **tidak menjual** atau memperdagangkan data pribadi pengguna kepada pihak ketiga atau pengiklan. Semua koneksi jaringan dilindungi HTTPS.

## 6. Penghapusan Akun & Kontak
Untuk pertanyaan privasi atau permintaan penghapusan data akun cloud, hubungi pengelola repositori di GitHub Issues atau melalui email kontak yang Anda cantumkan di bawah:

- **Email Kontak:** `GANTI_DENGAN_EMAIL_ANDA@contoh.com`
