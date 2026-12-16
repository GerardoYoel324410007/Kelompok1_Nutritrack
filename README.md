# 🌿 NutriTrack — Aplikasi Edukasi Gizi Seimbang & Keragaman Pangan (Studi Kasus HT-01)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-green.svg)](https://developer.android.com/jetpack/compose)
[![Navigation Compose](https://img.shields.io/badge/Navigation-Compose%202.8.5-3DDC84.svg)](https://developer.android.com/jetpack/compose/navigation)
[![SQLite / Room DAO](https://img.shields.io/badge/Local%20DB-SQLite%20%2F%20Room%202.6.1-003B57.svg)](https://developer.android.com/training/data-storage/room)
[![Firebase Sync](https://img.shields.io/badge/Cloud%20Sync-Firebase%20Auth%20%26%20Firestore-FFCA28.svg)](https://firebase.google.com/docs/firestore)

## 1. Identitas Aplikasi & Anggota Kelompok

- **Nama Aplikasi:** NutriTrack
- **Kode Studi Kasus:** Studi Kasus 1 | `HT-01` (*HealthTrack Mobile Suite — Tahap II*)
- **Mata Kuliah / Kode:** Pemrograman Bergerak (`SSI3140`) — Semester 5 / 3 SKS
- **Dosen Pengampu:** Muhammad Nurwegiono, S.Kom., M.Kom.
- **Program Studi:** Sistem Informasi, Fakultas Teknologi dan Desain, Universitas Ma Chung (`2026`)
- **Kelompok 1:**
  1. **Gerardo Yoel Aprillo Gual** — `322410007`
  2. **Aurelia Salsabilla Putri Krisna** — `322410019`

---

## 2. Latar Belakang, Pengguna Sasaran, Tujuan & Batas Keselamatan

### Latar Belakang
Banyak masyarakat dan mahasiswa masih menilai kecukupan makan harian hanya dari rasa kenyang (dominasi karbohidrat), bukan dari **keragaman jenis pangan** sebagaimana dianjurkan pedoman *"Isi Piringku"* Kementerian Kesehatan RI (*Karbohidrat, Protein Hewani, Protein Nabati, Sayur-sayuran, dan Buah-buahan*). **NutriTrack** hadir sebagai aplikasi harian yang sederhana, visual, dan edukatif untuk mencatat konsumsi makanan menggunakan satuan praktis **Ukuran Rumah Tangga (URT)**.

### Pengguna Sasaran
- Mahasiswa, pelajar, dan masyarakat umum yang ingin memantau variasi kelompok pangan harian secara mandiri tanpa kerumitan menghitung kalori klinis.

### Tujuan Aplikasi
1. Membantu pengguna mencatat konsumsi makanan harian beserta waktu makan, kelompok pangan, takaran porsi URT, dan catatan pengolahan.
2. Menyajikan evaluasi keragaman 5 kelompok pangan secara *real-time* melalui *Arc Gauge*, statistik ringkasan, dan rekomendasi kelompok pangan pelengkap.
3. Menyimpan seluruh riwayat konsumsi secara **persisten di perangkat tanpa koneksi internet** (SQLite / Room DAO) dengan dukungan operasi CRUD penuh, pencarian, dan pemfilteran.

### ⚠️ Batas Keselamatan & Etika Data
> **Penting:** Seluruh indikator, pesan variasi gizi, dan panduan URT pada NutriTrack **hanya bersifat edukatif dan refleksi diri**, **bukan penilaian klinis status gizi, bukan diagnosis medis, dan tidak menggantikan konsultasi ahli gizi/tenaga kesehatan**. Seluruh data demonstrasi menggunakan **data simulasi** dan tidak menyimpan rekam medis nyata.

---

## 3. Perubahan dari UTS menuju UAS

Aplikasi ini dikembangkan langsung dari baseline kode sumber UTS dengan peningkatan menyeluruh berikut:

| Aspek | UTS — Tahap I (`v1.0-uts`) | UAS — Tahap II (`v2.0.0-uas`) |
| :--- | :--- | :--- |
| **Struktur Layar** | 1 layar monolitik (`NutriTrackScreen`) | **5 layar terhubung** (*Dashboard, Riwayat, Form Tambah/Ubah, Detail*, + *Login*) & 2 *Bottom Sheet* |
| **Navigasi** | Belum menggunakan Navigation Compose | **Navigation Compose** (`NutriTrackNavGraph`) dengan argumen rute `recordId` & `NutriFloatingBottomBar` |
| **Penyimpanan Data** | Sementara di RAM (`mutableStateListOf`, hilang saat ditutup) | **Persisten Offline-First di SQLite / Room DAO** (`nutritrack_local.db`, jalan 100% tanpa internet) + pengayaan sinkronisasi *Cloud Firestore* |
| **Operasi Data** | Tambah & Tampil (+ Hapus sederhana) | **CRUD Lengkap:** Create, Read (Daftar & Detail by ID), Update (muat data lama + tombol Batal), Delete (dengan dialog konfirmasi & umpan balik *Toast*) |
| **Formulir** | Hanya Form Tambah | **Form Tambah & Form Ubah** dengan *Quick-Add Chips*, 6 satuan URT, dan kotak panduan URT Kemenkes dinamis |
| **Pencarian & Filter** | Belum tersedia | **Pencarian nama makanan** *real-time* + **filter kelompok pangan, waktu makan, dan tanggal** |
| **Ringkasan Dashboard** | 3 angka dasar pada 1 kartu | **4 ringkasan wajib HT-01** (*Jumlah catatan, Kelompok berbeda `X/5`, Kelompok tersering, Jumlah per waktu makan*) + Grafik Tren 7 Hari |
| **Pengujian Manual** | 8 skenario uji | **16 skenario pengujian manual wajib UAS** (`100% PASS`) |

---

## 4. Daftar Layar, Struktur Database (Room / SQLite), CRUD, Filter & Ringkasan

### 4.1 Daftar Layar Aplikasi
1. **Beranda — Dashboard Gizi (`DashboardScreen`):** Menampilkan identitas aplikasi, *Arc Gauge* 5 kelompok pangan, rekomendasi pelengkap harian, 3 kartu metrik (*Catatan, Tersering, Total Porsi*), grid 4 *Waktu Makan*, grafik *Tren 7 Hari*, dan banner batas keselamatan.
2. **Daftar / Riwayat Makan (`ConsumptionListScreen`):** Menampilkan `LazyColumn` catatan dari database, `StitchEmptyStateCard` saat kosong, strip 7 tanggal (`WeeklyDateStrip`), pencarian nama, filter kelompok pangan & waktu makan, serta gestur *Swipe-to-Dismiss* (kanan: Ubah, kiri: Hapus).
3. **Form Tambah / Ubah Konsumsi (`ConsumptionFormScreen`):** Memuat input waktu makan, nama makanan (*wajib*), kelompok pangan (*wajib*), stepper porsi & satuan URT (*wajib, numerik `0.5–10.0`*), catatan opsional, validasi anti-*crash*, tombol **Reset / Batal**, dan **Simpan**. Saat mode ubah, seluruh data lama otomatis dimuat berdasarkan `recordId`.
4. **Detail Konsumsi (`ConsumptionDetailScreen`):** Menampilkan seluruh atribut catatan sesuai ID, panduan URT, grid metrik 2×2, catatan pengguna, status 5 kelompok pangan, serta tombol **Catat Lagi**, **Ubah**, dan **Hapus** (dengan `AlertDialog` konfirmasi).
5. **Login & Modal Edukasi (`LoginScreen`, `UrtGuideBottomSheet`, `AccountBottomSheet`):** Fitur pengayaan masuk akun Google / Mode Tamu Offline serta lembar panduan URT Kemenkes RI.

### 4.2 Model Data & Struktur Database Lokal (`data/local/`)
- **Entity (`@Entity`):** [`FoodRecordEntity.kt`](app/src/main/java/com/example/kelompok1_nutritrack/data/local/FoodRecordEntity.kt) (`tableName = "food_records"`, `@PrimaryKey(autoGenerate = true) val id: Long = 0`) menyimpan `id`, `userId`, `date`, `mealTime`, `foodName`, `foodGroup`, `portion`, `portionUnit`, `notes`, dan `createdAt`.
- **DAO (`@Dao`):** [`FoodRecordDao.kt`](app/src/main/java/com/example/kelompok1_nutritrack/data/local/FoodRecordDao.kt) mendefinisikan `insertRecord`, `getAllRecordsByUser`, `getRecordsByDate`, `getRecordById`, `updateRecord`, `deleteRecord`, dan `deleteRecordById`.
- **Database & Engine SQLite:** [`NutriTrackDatabase.kt`](app/src/main/java/com/example/kelompok1_nutritrack/data/local/NutriTrackDatabase.kt) & [`SqliteFoodRecordDao.kt`](app/src/main/java/com/example/kelompok1_nutritrack/data/local/SqliteFoodRecordDao.kt) menyimpan data secara permanen di `nutritrack_local.db` sebagai *Single Source of Truth* (100% berjalan tanpa internet), sementara [`FoodRepository.kt`](app/src/main/java/com/example/kelompok1_nutritrack/data/repository/FoodRepository.kt) menyediakan sinkronisasi opsional ke `Firebase Cloud Firestore` saat online.
- Dokumentasi lengkap **Wireframe awal** ([`wireframe_nutritrack.jpg`](docs/diagrams/wireframe_nutritrack.jpg)), diagram Use Case, Class Diagram, dan Sitemap tersedia di [`docs/architecture.md`](docs/architecture.md).

### 4.3 Fitur Pencarian, Filter & Ringkasan Dashboard (HT-01)
- **Pencarian & Filter:** Pencarian *substring* nama makanan (*case-insensitive*), dikombinasikan secara reaktif (`combine` `StateFlow`) dengan filter 5 kelompok pangan, 4 waktu makan, dan tanggal konsumsi.
- **Ringkasan Berbasis Database pada Dashboard:**
  1. **Jumlah catatan** (`totalRecords`)
  2. **Jumlah kelompok pangan berbeda** (`distinctGroupsCount` dari 5 kelompok + status variasi)
  3. **Kelompok pangan yang paling sering dicatat** (`mostFrequentGroupLabel`)
  4. **Jumlah catatan berdasarkan waktu makan** (`mealTimeCounts` untuk *Sarapan, Siang, Malam, Camilan*)

---

## 5. Tampilan Aplikasi (Screenshots)

| 1. Beranda (Dashboard) | 2. Form Tambah/Ubah | 3. Riwayat & Filter | 4. Detail Konsumsi | 5. Login / Mode Tamu |
| :---: | :---: | :---: | :---: | :---: |
| ![Dashboard](docs/screenshots/01_beranda_dashboard.png) | ![Form](docs/screenshots/02_form_catat_makanan.png) | ![Riwayat](docs/screenshots/04_riwayat_makan.png) | ![Detail](docs/screenshots/03_detail_konsumsi.png) | ![Login](docs/screenshots/05_login_screen.png) |

---

## 6. Cara Menjalankan Aplikasi

1. **Prasyarat:** Android Studio terbaru (mendukung AGP `9.3.3` & Kotlin `2.0.21`), JDK 11/21, perangkat/emulator Android minimal **API 24 (Android 7.0)**.
2. **Clone Repository:**
   ```bash
   git clone https://github.com/GerardoYoel324410007/Kelompok1_Nutritrack.git
   ```
3. **Buka di Android Studio** → pilih folder `Kelompok1_Nutritrack` → tunggu **Gradle Sync** selesai.
4. **Jalankan Aplikasi:** Klik **Run `app`** (`Shift + F10`).
   - Aplikasi **langsung dapat dijalankan tanpa koneksi internet** (seluruh data tersimpan otomatis di database SQLite lokal perangkat).
   - Untuk membangun berkas APK pengumpulan: pilih **Build → Build App Bundle(s) / APK(s) → Build APK(s)**, lalu salin `app/build/outputs/apk/debug/app-debug.apk` menjadi `UAS_PemrogramanBergerak_HT-01_NutriTrack.apk`.

---

## 7. Ringkasan Hasil Pengujian, Kontribusi & Keterbatasan Aplikasi

### Hasil Pengujian Manual
Telah dilakukan pengujian terhadap **16 skenario wajib UAS** (`TC-01` s.d. `TC-16`) mencakup *empty state*, CRUD lengkap, penolakan input tidak valid tanpa *crash*, pencarian/filter, akurasi 4 ringkasan dashboard, serta persistensi saat aplikasi ditutup & dibuka ulang dalam mode pesawat — seluruhnya berstatus **`16/16 PASS (100%)`**. Tabel lengkap tersedia di [`docs/test-cases.md`](docs/test-cases.md).

### Kontribusi Anggota & Dokumen Proyek
- **Gerardo Yoel Aprillo Gual (`322410007`)** — Database SQLite/Room DAO, Repository Hybrid, ViewModel, Form Tambah/Ubah, & Validasi (`50%`).
- **Aurelia Salsabilla Putri Krisna (`322410019`)** — Sistem Tema Compose M3, Dashboard, Riwayat, Detail Konsumsi, & Pengujian 16 Skenario (`50%`).
- Rincian lengkap: [`CONTRIBUTIONS.md`](CONTRIBUTIONS.md) · [`CHANGELOG.md`](CHANGELOG.md) · [`AI_USAGE.md`](AI_USAGE.md) · [`PRESENTATION.md`](PRESENTATION.md) · [`docs/architecture.md`](docs/architecture.md).

### Keterbatasan Aplikasi
1. Aplikasi mengevaluasi keragaman kelompok pangan dan porsi URT secara edukatif, sehingga tidak menghitung total kilokalori (kkal) atau mikronutrien klinis secara spesifik per gram bahan mentah.
2. Sinkronisasi lintas perangkat melalui Cloud Firestore memerlukan koneksi internet dan login akun Google, sedangkan pada Mode Tamu (`guest`) / offline data tersimpan lokal pada perangkat masing-masing.
