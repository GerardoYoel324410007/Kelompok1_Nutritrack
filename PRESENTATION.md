# Panduan Presentasi Ujian UTS (PRESENTATION.md)

Dokumen ini berisi poin-poin ringkas materi presentasi sebagai panduan saat maju ujian/demo aplikasi **NutriTrack** (Kelompok 1).

---

## 🎙️ Poin-Poin Utama Presentasi (Slide / Panduan Bicara)

### 1. **Pendahuluan & Latar Belakang** (1 Menit)
- **Nama Aplikasi**: NutriTrack — Edukasi Gizi Seimbang & Keragaman Pangan.
- **Latar Belakang**: Banyak masyarakat hanya menghitung kalori tanpa memperhatikan **keragaman kelompok pangan**. NutriTrack berfokus pada keseimbangan 5 kelompok gizi seimbang (*Karbohidrat, Protein Hewani, Protein Nabati, Sayuran, Buah-buahan*) sesuai pedoman *"Isi Piringku"* Kemenkes RI.

### 2. **Demo Fitur & Alur Penggunaan Aplikasi** (3 Menit)
- **Tampilan Awal (*Empty State*)**:
  - Tampilan bersih dengan banner disclaimer edukatif dan kartu ringkasan gizi harian (0% Progres).
- **Formulir Input 5 Elemen**:
  1. *Waktu Makan* (Chips: Sarapan, Makan Siang, Makan Malam, Camilan).
  2. *Nama Makanan* (OutlinedTextField).
  3. *Kelompok Makanan* (Chips dengan kode warna khas per kelompok).
  4. *Takaran Porsi & Satuan URT* (Stepper -/+ dan pilihan Piring, Potong, Mangkok, Buah, Gram).
  5. *Catatan Tambahan* (Opsional).
- **Demonstrasi Validasi Error**:
  - Tunjukkan pesan error merah saat mencoba menambah makanan tanpa nama atau porsi bernilai `0` / bernilai huruf.
- **Hasil Input & Riwayat Makan**:
  - Setelah input valid ditambahkan, daftar riwayat `LazyColumn` terisi secara instant, *Linear Progress Bar* bertambah, dan status berubah dari **`Belum Bervariasi`** menjadi **`Cukup Bervariasi`** (saat mencapai ≥ 3 kelompok pangan).

### 3. **Arsitektur Kode & Desain UI/UX** (2 Menit)
- **Teknologi**: Full Jetpack Compose (Material3) dengan `ComponentActivity`.
- **Desain UI/UX**:
  - Penggunaan Material Vector Icons (*tanpa emoji teks*).
  - *Semantic Color-Coding* khas pada kelompok pangan (Amber Karbohidrat, Crimson Protein Hewani, Brown Protein Nabati, Emerald Sayuran, Rose Buah).
  - Standar Ukuran Rumah Tangga (URT) untuk kejelasan porsi.
- **Logika Bisnis**: Terpisah pada `NutriTrackLogic` (`validateInput` dan `calculateSummary` menggunakan `.distinct()`).

### 4. **Kesimpulan & Rencana Pengembangian UAS** (1 Menit)
- **Batasan UTS**: Penyimpanan memori lokal sementara (`mutableStateListOf`).
- **Rencana UAS**: Integrasi Room Database untuk simpan permanen, filter riwayat berdasarkan kalender tanggal, dan ekspor laporan gizi harian/mingguan.
