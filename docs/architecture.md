# Rancangan Sistem, Navigasi & Database — NutriTrack (HT-01)

Dokumen ini merangkum **rancangan antarmuka (wireframe/visual layar)**, **peta alur navigasi (`NutriTrackNavGraph`)**, dan **rancangan database Hybrid Offline-First (SQLite / Room DAO + Firebase Cloud Firestore)** sesuai ketentuan Proyek UAS Pemrograman Bergerak (`SSI3140`).

---

## 1. Use Case Diagram

![Use Case Diagram](diagrams/diagram_usecase.png)

Aktor **Pengguna** berinteraksi dengan seluruh fitur CRUD pencatatan konsumsi pangan, visualisasi gizi *Isi Piringku*, pencarian & pemfilteran riwayat, serta panduan URT Kemenkes RI. Penyimpanan utama bekerja secara **100% offline** pada SQLite lokal (`nutritrack_local.db`) dan tersinkronisasi ke **Firebase Cloud Firestore** ketika perangkat terhubung ke internet.

---

## 2. Alur Navigasi Aplikasi (Sitemap — Navigation Compose)

![Sitemap NutriTrack](diagrams/diagram_sitemap.png)

| Rute Compose | Layar / Komponen | Parameter | Keterangan Alur |
| :--- | :--- | :--- | :--- |
| `login` | `LoginScreen` | — | Autentikasi Google Sign-In (`FirebaseAuth`) atau masuk sebagai Tamu (`guest`). |
| `dashboard` | `DashboardScreen` | — | *Start destination*; menampilkan *Arc Gauge* 5 kelompok pangan, 4 ringkasan wajib HT-01, grafik tren 7 hari, dan `NutriFloatingBottomBar`. |
| `list` | `ConsumptionListScreen` | — | `LazyColumn` catatan konsumsi, *empty state*, `WeeklyDateStrip`, pencarian nama makanan, filter kelompok pangan & waktu makan. |
| `form?recordId={recordId}` | `ConsumptionFormScreen` | `recordId: Long` (default `-1L`) | Mode **Tambah** (`recordId == -1L`) atau mode **Ubah** (`recordId > 0`, otomatis memuat data lama dari database + tombol **Batal** & **Simpan Perubahan**). |
| `detail/{recordId}` | `ConsumptionDetailScreen` | `recordId: Long` | Menampilkan seluruh atribut catatan berdasarkan ID, kotak panduan URT, tombol **Ubah**, **Catat Lagi**, dan **Hapus** (dengan dialog konfirmasi). |

---

## 3. Rancangan Database & Arsitektur MVVM (Class Diagram)

![Class Diagram](diagrams/diagram_class.png)

### 3.1 Skema Tabel SQLite / Room (`food_records`)

Entity utama: [`FoodRecordEntity.kt`](../app/src/main/java/com/example/kelompok1_nutritrack/data/local/FoodRecordEntity.kt), diakses melalui kontrak [`FoodRecordDao.kt`](../app/src/main/java/com/example/kelompok1_nutritrack/data/local/FoodRecordDao.kt), [`NutriTrackDatabase.kt`](../app/src/main/java/com/example/kelompok1_nutritrack/data/local/NutriTrackDatabase.kt), dan engine lokal [`SqliteFoodRecordDao.kt`](../app/src/main/java/com/example/kelompok1_nutritrack/data/local/SqliteFoodRecordDao.kt).

| Kolom | Tipe SQLite / Kotlin | Constraint | Deskripsi (Sesuai Studi Kasus HT-01) |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` / `Long` | `PRIMARY KEY AUTOINCREMENT` | ID unik setiap catatan konsumsi. |
| `userId` | `TEXT` / `String` | `NOT NULL` | UID pengguna (`"guest"` untuk mode offline/tamu atau UID Firebase). |
| `date` | `TEXT` / `String` | `NOT NULL` | Tanggal konsumsi berformat `yyyy-MM-dd`. |
| `mealTime` | `TEXT` / `String` | `NOT NULL` | Waktu makan (`SARAPAN`, `MAKAN_SIANG`, `MAKAN_MALAM`, `CAMILAN`). |
| `foodName` | `TEXT` / `String` | `NOT NULL` | Nama makanan yang dikonsumsi. |
| `foodGroup` | `TEXT` / `String` | `NOT NULL` | Kelompok pangan (`KARBOHIDRAT`, `PROTEIN_HEWANI`, `PROTEIN_NABATI`, `SAYURAN`, `BUAH`). |
| `portion` | `REAL` / `Double` | `NOT NULL` | Jumlah porsi sederhana (`0.5` s.d. `10.0`). |
| `portionUnit` | `TEXT` / `String` | `NOT NULL DEFAULT 'PORSI'` | Satuan URT (`PORSI`, `PIRING`, `POTONG`, `MANGKOK`, `BUAH`, `GRAM`). |
| `notes` | `TEXT` / `String` | `NOT NULL DEFAULT ''` | Catatan opsional pengolahan makanan. |
| `createdAt` | `INTEGER` / `Long` | `NOT NULL` | Timestamp pembuatan catatan (milidetik epoch) untuk pengurutan terbaru. |

### 3.2 Operasi DAO (`FoodRecordDao`)
- `insertRecord(record: FoodRecordEntity): Long` — Menyimpan catatan baru (`CONFLICT_REPLACE`).
- `getAllRecordsByUser(userId: String): Flow<List<FoodRecordEntity>>` — Membaca seluruh catatan pengguna secara reaktif terurut `createdAt DESC`.
- `getRecordsByDate(userId: String, date: String): Flow<List<FoodRecordEntity>>` — Membaca catatan berdasarkan tanggal.
- `getRecordById(id: Long, userId: String): FoodRecordEntity?` — Membaca satu catatan berdasarkan Primary Key `id` (untuk halaman Detail dan pemuatan data lama pada Form Ubah).
- `updateRecord(record: FoodRecordEntity)` — Memperbarui catatan berdasarkan `id`.
- `deleteRecord(record: FoodRecordEntity)` & `deleteRecordById(id: Long, userId: String)` — Menghapus catatan setelah konfirmasi pengguna.

### 3.3 Sinkronisasi Hybrid Cloud Firestore (Pengayaan)
Selain database SQLite lokal sebagai *Single Source of Truth* (sehingga aplikasi berjalan penuh tanpa koneksi internet), [`FoodRepository.kt`](../app/src/main/java/com/example/kelompok1_nutritrack/data/repository/FoodRepository.kt) juga menyinkronkan perubahan ke koleksi Cloud Firestore `users/{userId}/food_records/{recordId}` di latar belakang saat perangkat terhubung ke internet.

---

## 4. Wireframe Awal & Rancangan Layar Utama (Visual Antarmuka)

### 4.1 Wireframe Awal (Baseline Prototipe → Pengembangan Multi-Layar UAS)

![Wireframe NutriTrack](diagrams/wireframe_nutritrack.jpg)

### 4.2 Tampilan Antarmuka Akhir (5 Layar Utama UAS)

| Layar Beranda | Layar Form Tambah/Ubah | Layar Riwayat Makan | Layar Detail Konsumsi | Layar Login |
| :---: | :---: | :---: | :---: | :---: |
| ![Beranda](screenshots/01_beranda_dashboard.png) | ![Form](screenshots/02_form_catat_makanan.png) | ![Riwayat](screenshots/04_riwayat_makan.png) | ![Detail](screenshots/03_detail_konsumsi.png) | ![Login](screenshots/05_login_screen.png) |
