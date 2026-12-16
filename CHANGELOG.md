# Changelog — NutriTrack (Kelompok 1 | Studi Kasus HT-01)

Seluruh perubahan penting dalam pengembangan proyek **NutriTrack** dari tahap Ujian Tengah Semester (UTS) menuju Ujian Akhir Semester (UAS) dicatat secara kronologis pada dokumen ini.

---

## [v2.0.0-uas] — Desember 2026 (Tahap II — Proyek UAS)

### Added (Fitur Baru)
- **Arsitektur Multi-Layar dengan Navigation Compose (`NutriTrackNavGraph`):**
  - Pengembangan dari 1 layar pada UTS menjadi **5 layar terhubung**: `DashboardScreen` (Beranda), `ConsumptionListScreen` (Riwayat Makan), `ConsumptionFormScreen` (Form Tambah & Ubah), `ConsumptionDetailScreen` (Detail Konsumsi), serta `LoginScreen` (pengayaan autentikasi).
  - Menambahkan modal interaktif `UrtGuideBottomSheet` (panduan takaran URT Kemenkes RI) dan `AccountBottomSheet`.
- **Persistensi Lokal SQLite / Room DAO + Sinkronisasi Cloud (Hybrid Offline-First):**
  - Menerapkan `@Entity` `FoodRecordEntity`, kontrak `@Dao` `FoodRecordDao`, `@Database` `NutriTrackDatabase`, dan engine lokal `SqliteFoodRecordDao` (`nutritrack_local.db`) sehingga data tersimpan permanen setelah aplikasi ditutup dan **berjalan 100% tanpa koneksi internet**.
  - Menambahkan fitur pengayaan sinkronisasi *real-time* ke `Firebase Cloud Firestore` dan autentikasi Google (`FirebaseAuth`) melalui `FoodRepository`.
- **Operasi CRUD Lengkap & Konfirmasi:**
  - **Create:** Formulir pencatatan lengkap dengan *Quick-Add Chips*, stepper porsi, dan 6 pilihan satuan URT.
  - **Read:** Daftar konsumsi reaktif (`LazyColumn`) dan halaman **Detail Konsumsi** berdasarkan ID.
  - **Update:** Mode ubah pada `ConsumptionFormScreen` yang memuat otomatis data lama berdasarkan `recordId`, dilengkapi tombol **Batal** dan **Simpan Perubahan**.
  - **Delete:** Penghapusan melalui tombol Hapus di Detail maupun gestur *Swipe-to-Dismiss* di Riwayat Makan dengan `AlertDialog` konfirmasi dan pesan umpan balik (*Toast*).
- **Pencarian, Filter & 4 Ringkasan Dashboard HT-01:**
  - Pencarian *real-time* berdasarkan nama makanan, filter berdasarkan 5 kelompok pangan, filter 4 waktu makan, serta filter tanggal (`WeeklyDateStrip` & *Semua Tanggal*).
  - Kalkulasi otomatis berbasis database di Dashboard: jumlah catatan, jumlah kelompok pangan berbeda (`DiversityArcGauge` 5 segmen), kelompok pangan tersering, jumlah catatan per waktu makan, dan grafik tren 7 hari.
- **Pengujian & Dokumentasi UAS:**
  - Memperluas skenario pengujian manual dari 8 skenario UTS menjadi **16 skenario wajib UAS** pada `docs/test-cases.md`.
  - Menambahkan dokumentasi arsitektur, diagram Use Case, Class Diagram, Sitemap, dan tangkapan layar aplikasi pada `docs/architecture.md`.

### Changed (Perubahan dari UTS)
- Mengganti penyimpanan sementara `mutableStateListOf` (*In-Memory State*) menjadi penyimpanan persisten berbasis database lokal SQLite / Room DAO.
- Merombak desain antarmuka dari satu halaman panjang menjadi sistem desain *Organic Botanical Wellness* Material 3 yang konsisten (`Color.kt`, `Type.kt`, `Shape.kt`, `NutriDesign.kt`, `NutriFloatingBottomBar.kt`).
- Membersihkan kode monolitik V1 (`Nutritrackscreen.kt`, `Foodrecord.kt`, `Stitchcolors.kt`) ke struktur paket modular (`data/`, `domain/`, `ui/`).

---

## [v1.0.0-uts] — Oktober 2026 (Tahap I — Prototipe UTS)

### Added
- Prototipe awal satu layar (`NutriTrackScreen`) menggunakan Kotlin dan Jetpack Compose Material 3.
- Model data `FoodRecord` dengan enum `MealTime` (4 waktu makan) dan `FoodGroup` (5 kelompok pangan *Isi Piringku*).
- Formulir input dengan validasi nama wajib & porsi numerik (`NutriTrackLogic.validateInput`) serta fitur reset form.
- Kartu ringkasan gizi harian, banner batas keselamatan edukatif, daftar riwayat `LazyColumn` dengan penyimpanan sementara di memori (*In-Memory State*), dan 8 skenario uji manual awal.
