# 🌿 NutriTrack - Edukasi Gizi Seimbang & Keragaman Pangan

**NutriTrack** adalah aplikasi Android berbasis **Jetpack Compose** yang dirancang untuk mengedukasi masyarakat mengenai pentingnya pola makan gizi seimbang dan keragaman kelompok pangan harian (sesuai panduan *Isi Piringku* Kementerian Kesehatan RI).

---

## 📌 1. Latar Belakang & Masalah
Banyak masyarakat Indonesia masih berfokus pada kuantitas makanan (rasa kenyang) dibandingkan kualitas dan keragaman jenis pangan. Konsumsi harian sering kali didominasi oleh karbohidrat tanpa variasi lauk pauk, sayur, dan buah yang memadai. 

NutriTrack hadir sebagai sarana **refleksi diri dan edukasi gizi harian sederhana** untuk membantu pengguna memantau berapa jenis kelompok pangan yang telah dikonsumsi setiap hari.

---

## 🎯 2. Pengguna Sasaran
- **Masyarakat umum & pelajar/mahasiswa** yang ingin mulai memperhatikan variasi makanan harian.
- **Orang tua / pengelola konsumsi keluarga** yang ingin memastikan bekal makanan keluarga mencakup gizi seimbang.

---

## ✨ 3. Fitur Utama (UTS)
1. **Form Input Makanan (5 Elemen Input)**:
   - Pilih Waktu Makan (*Chip Picker*: Sarapan, Makan Siang, Makan Malam, Camilan).
   - Input Nama Makanan / Menu (*OutlinedTextField*).
   - Pilih Kelompok Pangan, **boleh lebih dari satu** untuk makanan campuran seperti nasi pecel atau soto (*Chip multi-pilih*: Karbohidrat, Protein Hewani, Protein Nabati, Sayur-sayuran, Buah-buahan).
   - Input Berat Numerik dalam **gram per kelompok** yang dipilih (*Stepper −/+ 50 g & TextField* di tiap baris), lengkap dengan total berat dan **patokan berat ukuran rumah tangga** (mis. 1 centong nasi ≈ 100 g, 1 butir telur ≈ 55 g), mengacu pada Daftar Bahan Makanan Penukar – Pedoman Gizi Seimbang Kemenkes RI.
   - Catatan Opsional (*OutlinedTextField*).
2. **Ringkasan Gizi Harian (*Daily Summary Card*)**:
   - Total Catatan Makanan.
   - Perhitungan Kelompok Pangan Unik (Target minimal 3 dari 5 jenis pangan).
   - Total Berat Terakumulasi (gram).
   - Status Indicator Badge (`Belum Bervariasi` vs `Cukup Bervariasi`).
   - Tips Edukatif Otomatis.
   - Indikator *Isi Piringku* (5 kelompok, tercentang bila sudah dikonsumsi).
   - **Rincian per Kelompok Pangan**: bar berwarna berisi total gram, jumlah catatan, dan persentase berat tiap kelompok.
3. **Riwayat Makan Hari Ini (*LazyColumn History List*)**:
   - Menampilkan daftar makanan secara terurut dari yang terbaru (*reverse order*).
   - Chip tiap komponen beserta beratnya (contoh: 🍚 Karbo 100 g · 🥜 Nabati 50 g · 🥦 Sayur 100 g) dan total berat per catatan.
   - Tombol hapus catatan harian.
4. **Validasi Input & Penanganan Error**:
   - Peringatan warna merah saat nama makanan kosong, tidak ada kelompok yang dipilih, berat bernilai huruf, berat <= 0, atau lebih dari 1000 g. Kotak berat yang salah ikut ditandai merah.
5. **Aksi Reset Form**:
   - Mengembalikan seluruh input form ke kondisi default secara cepat.

---

## 🧱 4. Model Data & Aturan Validasi

### Model Data (`FoodRecord.kt`)
```kotlin
data class FoodComponent(
    val group: FoodGroup,        // Enum: KARBOHIDRAT, PROTEIN_HEWANI, PROTEIN_NABATI, SAYURAN, BUAH
    val grams: Double,           // Berat dalam gram (contoh: 100, 150)
)

data class FoodRecord(
    val id: Long = nextId(),
    val mealTime: MealTime,                // Enum: SARAPAN, MAKAN_SIANG, MAKAN_MALAM, CAMILAN
    val foodName: String,                  // Nama makanan / menu, contoh "Nasi Pecel"
    val components: List<FoodComponent>,   // Satu kali makan bisa berisi beberapa kelompok pangan
    val notes: String,                     // Catatan opsional
    val timestamp: String                  // Waktu pencatatan
) {
    val totalGrams: Double get() = components.sumOf { it.grams }
}
```

Contoh: *Nasi Pecel* = Karbohidrat 100 g + Protein Nabati 50 g + Sayur-sayuran 100 g → 1 catatan, 3 kelompok, total 250 g.

### Aturan Validasi Input (`NutriTrackLogic.kt`)
- **Nama Makanan**: Tidak boleh kosong atau hanya berisi spasi.
- **Kelompok Makanan**: Minimal 1 kelompok dipilih.
- **Berat (gram)** (dicek untuk setiap kelompok yang dipilih):
  - Wajib diisi.
  - Harus berupa angka yang valid (misal `100`, `150` atau `152,5`).
  - Harus lebih besar dari `0` gram.
  - Batas berat maksimal wajar: `1000` gram per kelompok.
  - Tombol − / + mengubah berat 50 g sekali tekan (berhenti di 50 g dan 1000 g).

---

## 📸 5. Tampilan Aplikasi (*Screenshots*)

| Empty State | Validasi Error Red | Riwayat & Status Bervariasi |
| :---: | :---: | :---: |
| ![Empty State](docs/screenshots/screenshot_1_empty_state.png) | ![Error Validation](docs/screenshots/screenshot_2_error_validation.png) | ![History Filled](docs/screenshots/screenshot_3_history_filled.png) |

> *Catatan: Gambar screenshot tersimpan di folder `docs/screenshots/`.*

---

## 🧪 6. Ringkasan Hasil Pengujian Manual
Telah dilakukan 8 skenario pengujian manual utama (dokumen lengkap dapat dilihat di [`docs/test-cases.md`](docs/test-cases.md)):
- ⏳ **TC-01**: Tampilan awal (Empty State & metrik nol) - *perlu diuji ulang*
- ⏳ **TC-02**: Penambahan data valid - *perlu diuji ulang*
- ✅ **TC-03**: Validasi nama makanan kosong - **PASS**
- ⏳ **TC-04**: Validasi berat diisi karakter huruf - *perlu diuji ulang*
- ⏳ **TC-05**: Tombol takaran berat (− / + 50 g) per kelompok - *perlu diuji ulang*
- ⏳ **TC-06**: Peningkatan status keragaman saat mencapai 3 kelompok pangan - *perlu diuji ulang*
- ⏳ **TC-07**: Perhitungan akumulasi berat (gram) & penghapusan riwayat - *perlu diuji ulang*
- ⏳ **TC-08**: Fungsi tombol reset form - *perlu diuji ulang*
- ⏳ **TC-09**: Validasi tidak memilih kelompok makanan - *perlu diuji ulang*
- ⏳ **TC-10**: Satu catatan makanan campuran (multi-kelompok) - *perlu diuji ulang*

---

## 🛠️ 7. Cara Menjalankan Aplikasi di Android Studio
1. Clone repositori ini ke komputer lokal Anda:
   ```bash
   git clone https://github.com/GerardoYoel324410007/Kelompok1_Nutritrack.git
   ```
2. Buka Android Studio (versi Ladybug 2024.2+ atau lebih baru).
3. Pilih **Open** dan arahkan ke folder proyek `Kelompok1_Nutritrack`.
4. Tunggu proses **Gradle Sync** selesai secara otomatis.
5. Jalankan aplikasi pada Emulator Android (API 24+) atau Perangkat Fisik dengan menekan tombol **Run (Shift + F10)**.

---

## 🚧 8. Batasan Aplikasi (UTS) & Rencana UAS

### Batasan Versi UTS:
- Penyimpanan data bersifat sementara (*In-Memory State*) menggunakan Compose `mutableStateListOf`. Data akan ter-reset saat aplikasi ditutup/direstart.

### Rencana Pengembangan Versi UAS:
- **Persistensi Data Lokal**: Integrasi database **Room** atau DataStore agar catatan makanan tersimpan secara permanen.
- **Grafik Tren Mingguan**: Menampilkan chart perkembangan konsumsi gizi harian/mingguan.
- **Rekomendasi Menu Interaktif**: Rekomendasi resep sayur/buah berdasarkan kelompok pangan yang belum terpenuhi.
