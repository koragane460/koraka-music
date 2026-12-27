package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.SoraFontFamily

enum class KorakaLegalDoc {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE
}

@Composable
fun KorakaLegalDialog(
    doc: KorakaLegalDoc,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isPrivacy = doc == KorakaLegalDoc.PRIVACY_POLICY
    val title = if (isPrivacy) "Kebijakan Privasi" else "Ketentuan Layanan"
    val sections = if (isPrivacy) korakaPrivacySections else korakaTermsSections

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = cs.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "KORAKA v${BuildConfig.VERSION_NAME} · BUILD ${BuildConfig.VERSION_CODE}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFontFamily),
                    color = cs.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = cs.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Terakhir diperbarui: Desember 2026",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFontFamily),
                    color = cs.onSurfaceVariant
                )
                sections.forEachIndexed { index, (heading, body) ->
                    if (index > 0) {
                        HorizontalDivider(color = cs.outlineVariant, thickness = 0.75.dp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = cs.onSurface
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DmSansFontFamily
                            ),
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag("legal_dialog_close_btn")
            ) {
                Text(
                    text = "Tutup",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = cs.primary
                )
            }
        }
    )
}

private val korakaPrivacySections = listOf(
    "1. Data yang Kami Gunakan" to
        "Koraka mengumpulkan informasi akun Google dasar (nama tampilan, alamat email, dan foto profil) melalui Google Sign-In & Firebase Authentication hanya untuk mengidentifikasi akunmu serta menyinkronkan lagu favorit, playlist, artis yang diikuti, dan preferensi aplikasi ke Firebase Firestore.",
    "2. Izin Perangkat Minimal" to
        "Koraka hanya meminta izin INTERNET dan ACCESS_NETWORK_STATE. Saat kamu memilih foto di fitur Poster Studio atau file audio lokal, Koraka menggunakan pemilih sistem Android (Photo Picker / SAF) sehingga aplikasi tidak mengakses seluruh galeri atau penyimpanan perangkatmu.",
    "3. Layanan Pihak Ketiga" to
        "Untuk memutar musik, menampilkan lirik, membuat rekomendasi AI, dan memeriksa pembaruan, Koraka terhubung ke layanan berikut sesuai fitur yang kamu gunakan:\n• Firebase Authentication, Cloud Firestore & App Check (akun & sinkronisasi).\n• Gemini via Firebase AI Logic (memproses prompt suasana/musik pada fitur AI Kurasi).\n• Audius, Deezer, dan YouTube (pencarian katalog & pemutaran audio/video).\n• LRCLIB & lyrics.ovh (lirik tersinkron).\n• GitHub Releases API (hanya saat kamu mengaktifkan pemeriksaan pembaruan).",
    "4. Penyimpanan Lokal & Kontrol Data" to
        "Riwayat putar dan setelan audio/tampilan disimpan secara lokal menggunakan Room & DataStore. Kamu dapat membersihkan riwayat, mereset preferensi, atau keluar dari akun kapan saja melalui menu Setelan.",
    "5. Keamanan & Penjualan Data" to
        "Koraka tidak menjual, menyewakan, atau membagikan data pribadimu kepada pengiklan. Semua komunikasi jaringan menggunakan koneksi terenkripsi HTTPS.",
    "6. Penghapusan Akun & Kontak" to
        "Untuk meminta penghapusan data cloud akunmu secara permanen atau mengajukan pertanyaan privasi, hubungi pengelola repositori Koraka melalui halaman GitHub Issues atau email kontak yang tercantum pada halaman rilis aplikasi."
)

private val korakaTermsSections = listOf(
    "1. Penggunaan Aplikasi" to
        "Koraka adalah aplikasi pemutar musik dan personalisasi lirik/poster untuk penggunaan pribadi non-komersial. Dengan masuk menggunakan akun Google, kamu setuju menggunakan aplikasi secara wajar dan mematuhi hukum yang berlaku.",
    "2. Konten & Hak Cipta Musik" to
        "Koraka tidak menyimpan atau meng-host file musik berhak cipta di server sendiri. Audio, video, sampul album, dan lirik ditampilkan langsung dari penyedia pihak ketiga resmi (Audius, Deezer, YouTube, LRCLIB, lyrics.ovh) atau dari file milikmu sendiri di perangkat.",
    "3. Foto di Poster Studio" to
        "Foto yang kamu pilih di Poster Studio diproses langsung di perangkatmu untuk membuat tampilan kartu lagu dan tidak diunggah ke server Koraka.",
    "4. Rekomendasi AI" to
        "Rekomendasi musik pada fitur AI Kurasi dihasilkan oleh model AI dan bersifat saran hiburan. Hasil dapat bervariasi tergantung konteks dan ketersediaan katalog.",
    "5. Pembaruan Aplikasi" to
        "Fitur pemeriksa pembaruan GitHub hanya mengecek versi terbaru dan membuka tautan unduhan resmi dari repositori yang kamu tentukan di menu Setelan. Koraka tidak memasang kode secara diam-diam tanpa persetujuanmu.",
    "6. Perubahan Ketentuan" to
        "Ketentuan ini dapat diperbarui sewaktu-waktu seiring pengembangan fitur baru. Versi terbaru selalu tercantum di menu Tentang & Bantuan serta halaman repositori Koraka."
)
