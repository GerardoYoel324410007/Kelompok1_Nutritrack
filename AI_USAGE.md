# Deklarasi Penggunaan AI (AI_USAGE.md)

Dokumen ini mencatat seluruh penggunaan alat bantu kecerdasan buatan (AI) selama pengerjaan **NutriTrack** (Tahap I UTS hingga Tahap II UAS, Mata Kuliah Pemrograman Bergerak `SSI3140`) oleh **Kelompok 1** secara transparan sesuai format **6 kolom wajib Bagian 15** spesifikasi Proyek UAS.

---

## 📋 Tabel Catatan Penggunaan AI (UTS & UAS)

| Tanggal | Alat AI | Prompt | Tujuan | Bagian digunakan | Modifikasi/pemahaman |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **27 Okt 2026** | Android Studio AI (Gemini) | *"Bagaimana cara menentukan palet warna dan komponen UI di Jetpack Compose agar sesuai skema desain sederhana?"* | Menyusun skema warna awal prototipe UTS di Jetpack Compose. | Definisi palet warna awal `Color(0xFF...)` & kerangka wireframe 1 layar UTS. | Mahasiswa menyesuaikan kontras warna hijau untuk status variasi gizi dan menyusun struktur `MaterialTheme`. |
| **27 Okt 2026** | Android Studio AI (Gemini) | *"Bagaimana struktur model data dan fungsi validasi input porsi numerik serta perhitungan 5 kelompok pangan?"* | Memisahkan logika validasi & kalkulasi gizi dari kode UI Compose. | Logika `validateInput()` dan perhitungan `distinct()` kelompok pangan di `NutriTrackLogic`. | Mahasiswa menambahkan konversi koma ke titik (`replace(",", ".")`), batas wajar `0 < porsi <= 10`, dan pesan kesalahan Bahasa Indonesia. |
| **28 Okt 2026** | Android Studio AI (Gemini) | *"Mengapa muncul error 'Cannot add extension with name kotlin' pada AGP 9 saat Gradle sync?"* | Debugging konfigurasi plugin Gradle pada Android Studio AGP 9. | Konfigurasi `plugins` di `app/build.gradle.kts`. | Mahasiswa menghapus deklarasi plugin `kotlin-android` ganda karena Kotlin sudah terintegrasi bawaan pada AGP 9. |
| **9–10 Des 2026** | Antigravity AI Assistant | *"Analisis desain SVG pada folder referensi dan terapkan gaya desainnya pada layar aplikasi NutriTrack."* | Menyeragamkan sistem desain Material 3 pada 4+ layar aplikasi UAS. | Token warna `Color.kt`, komponen `NutriDesign.kt`, `DiversityArcGauge.kt`, `WeeklyTrendChart.kt`, dan tata letak layar `ui/screens/`. | Mahasiswa meninjau hasil di perangkat fisik, memperbaiki pemotongan tanggal pada header menggunakan custom layout `overlapTop`, dan memakai `FlowRow` agar chip rekomendasi tidak terpotong di layar sempit. |
| **10–13 Des 2026** | Antigravity AI Assistant | *"Analisis file mana yang tidak terpakai dan bantu susun dokumentasi README serta diagram arsitektur proyek."* | Membersihkan file duplikat sisa UTS dan merapikan struktur paket MVVM. | Penghapusan file legacy V1 yang tidak terpakai, penataan paket `data/`, `domain/`, `ui/`, serta pembuatan diagram Use Case, Class, dan Sitemap. | Mahasiswa memverifikasi seluruh referensi `R.drawable` dan memastikan hanya 28 berkas Kotlin modular yang aktif digunakan. |
| **16 Des 2026** | Antigravity AI Assistant | *"Bagaimana cara agar aplikasi memenuhi spesifikasi UAS (penyimpanan SQLite/Room offline + CRUD + 16 test case) sekaligus tetap mendukung sinkronisasi Firebase?"* | Membangun persistensi lokal offline-first yang stabil di AGP 9 dan melengkapi berkas pengujian UAS. | Implementasi `FoodRecordEntity`, `FoodRecordDao`, `NutriTrackDatabase`, `SqliteFoodRecordDao`, sinkronisasi offline-first di `FoodRepository`, serta penyusunan 16 skenario `docs/test-cases.md` dan `CHANGELOG.md`. | Mahasiswa memahami bahwa `SqliteFoodRecordDao` (`SQLiteOpenHelper`) menjadi *Single Source of Truth* agar aplikasi berjalan 100% tanpa internet dan data tetap utuh saat aplikasi dibuka ulang, sementara Firestore berjalan sebagai sinkronisasi latar belakang. |

---

## ✅ Pernyataan Integritas Akademik
Seluruh kode yang diadopsi atau dibantu oleh AI telah ditinjau, diuji pada perangkat Android, dimodifikasi sesuai kebutuhan studi kasus **HT-01 NutriTrack**, dan dipahami sepenuhnya oleh kedua anggota **Kelompok 1** untuk dipertanggungjawabkan pada sesi *presentasi, defense individual, dan live modification*.
