# Pembagian Tugas dan Kontribusi Anggota (CONTRIBUTIONS.md)

Dokumen ini mencatat pembagian tanggung jawab dan kontribusi nyata anggota **Kelompok 1** pada pengembangan **Proyek UAS Pemrograman Bergerak (`SSI3140`) — Studi Kasus 1 (`HT-01`): NutriTrack** sesuai matriks Bagian 10 spesifikasi proyek.

---

## 👥 Identitas Anggota Kelompok 1

| No | Nama Lengkap | NIM | Peran Utama |
| :-: | :--- | :---: | :--- |
| **1** | **Gerardo Yoel Aprillo Gual** | `322410007` | Architecture, Database/DAO, ViewModel & Form CRUD Engineer |
| **2** | **Aurelia Salsabilla Putri Krisna** | `322410019` | Compose UI/UX, Dashboard/List/Detail Screens & QA Specialist |

---

## 📋 Matriks Pembagian Tugas (Sesuai Bagian 10 Proyek UAS)

| Komponen Pekerjaan | Anggota 1 (`322410007`) | Anggota 2 (`322410019`) | Bersama | Berkas Terkait |
| :--- | :---: | :---: | :---: | :--- |
| **Evaluasi UTS & Analisis Kebutuhan UAS** | — | — | **Wajib** | `CHANGELOG.md`, `docs/architecture.md` |
| **Wireframe, Sitemap & Navigasi Compose** | — | — | **Wajib** | `NutriTrackNavGraph.kt`, `NutriFloatingBottomBar.kt` |
| **Entity, DAO, SQLite / Room & Repository** | **Utama** | Review | — | `FoodRecordEntity.kt`, `FoodRecordDao.kt`, `NutriTrackDatabase.kt`, `SqliteFoodRecordDao.kt`, `FoodRepository.kt` |
| **Antarmuka Compose & Sistem Tema M3** | Review | **Utama** | — | `Color.kt`, `Theme.kt`, `Type.kt`, `Shape.kt`, `NutriDesign.kt`, `DashboardScreen.kt` |
| **Form Tambah/Ubah & Validasi Input** | **Utama** | Review | — | `ConsumptionFormScreen.kt`, `PortionStepperUrtBox.kt`, `NutriTrackLogic.kt` |
| **Daftar Riwayat & Halaman Detail** | Review | **Utama** | — | `ConsumptionListScreen.kt`, `SwipeableMealCard.kt`, `WeeklyDateStrip.kt`, `ConsumptionDetailScreen.kt` |
| **Pencarian, Filter & Ringkasan Dashboard** | — | — | **Wajib** | `NutriTrackViewModel.kt`, `NutriTrackLogic.kt`, `DiversityArcGauge.kt`, `WeeklyTrendChart.kt` |
| **Pengujian (16 Skenario) & Dokumentasi** | — | — | **Wajib** | `docs/test-cases.md`, `README.md`, `AI_USAGE.md`, `PRESENTATION.md` |
| **Presentasi, Demo & Defense Individual** | **Wajib** | **Wajib** | — | Seluruh kode sumber aplikasi |

---

## 🔍 Rincian Kontribusi per Anggota

### 1. Gerardo Yoel Aprillo Gual (`322410007`)
- Merancang struktur penyimpanan persisten `FoodRecordEntity`, kontrak `FoodRecordDao`, `NutriTrackDatabase`, dan implementasi lokal `SqliteFoodRecordDao` (`nutritrack_local.db`), serta integrasi pengayaan sinkronisasi `FirebaseAuth` & `Cloud Firestore` pada `FoodRepository`.
- Mengimplementasikan state reaktif `StateFlow` pada `NutriTrackViewModel` dan `AuthViewModel` untuk alur CRUD, pencarian, filter kombinasi, serta kalkulasi metrik harian pada `NutriTrackLogic`.
- Mengembangkan `ConsumptionFormScreen` untuk mode tambah dan mode ubah (memuat data lama berdasarkan `recordId`, validasi input, tombol *Batal/Reset*, serta konfirmasi penyimpanan).
- Menyusun dokumentasi arsitektur `README.md`, `CHANGELOG.md`, dan pemeliharaan konfigurasi Gradle AGP 9.

### 2. Aurelia Salsabilla Putri Krisna (`322410019`)
- Merancang sistem desain Material 3 *Organic Botanical Wellness* (`Color.kt`, `Shape.kt`, `Type.kt`, `NutriDesign.kt`) beserta aset ikon vektor dan panduan takaran URT Kemenkes RI (`NutritionReference.kt`, `UrtGuideBottomSheet.kt`).
- Mengembangkan tampilan visual `DashboardScreen` (`DiversityArcGauge`, 4 ringkasan wajib HT-01, `WeeklyTrendChart`), `ConsumptionListScreen` (`WeeklyDateStrip`, `SwipeableMealCard`, *Empty State*), dan `ConsumptionDetailScreen` (rincian item, dialog konfirmasi hapus, fitur *Catat Lagi*).
- Melaksanakan eksekusi dan dokumentasi **16 skenario pengujian manual wajib UAS** (`docs/test-cases.md`), penyiapan tangkapan layar aplikasi, serta panduan presentasi (`PRESENTATION.md`).

---

## 📊 Persentase Kontribusi Kelompok
- **Gerardo Yoel Aprillo Gual (`322410007`)**: **50%**
- **Aurelia Salsabilla Putri Krisna (`322410019`)**: **50%**

> *Catatan Pemahaman Bersama:* Sesuai ketentuan Proyek UAS, kedua anggota memahami seluruh alur kode dari lapisan UI Compose, Navigation, ViewModel, Domain Logic, hingga DAO/Database dan siap melakukan *live modification* secara individual saat *defense*.
