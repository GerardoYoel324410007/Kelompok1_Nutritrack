# 🌿 NutriTrack — Aplikasi Edukasi Gizi Seimbang & Keragaman Pangan

[![Android Studio](https://img.shields.io/badge/Android%20Studio-2026.1.3-brightgreen.svg)](https://developer.android.com/studio)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-green.svg)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Room-2.6.1-orange.svg)](https://developer.android.com/training/data-storage/room)
[![Firebase Auth](https://img.shields.io/badge/Firebase-Authentication-FFCA28.svg)](https://firebase.google.com/docs/auth)

**NutriTrack** adalah aplikasi Android berbasis **Jetpack Compose (Material3)** dan **Room Database** yang dirancang untuk mengedukasi masyarakat tentang pentingnya **keragaman gizi harian** dan **pola makan seimbang** berdasarkan panduan *"Isi Piringku"* dari Kementerian Kesehatan Republik Indonesia (Kemenkes RI).

Aplikasi ini berfokus pada evaluasi **keragaman 5 kelompok pangan utama** (*Karbohidrat, Protein Hewani, Protein Nabati, Sayur-sayuran, dan Buah-buahan*), bukan sekadar menghitung kalori. Pengguna dapat secara mandiri mencatat dan memantau pola asupan harian mereka secara praktis dan reflektif.

---

## 📌 1. Fitur Utama Aplikasi (Full Featured Production App)

NutriTrack dilengkapi dengan arsitektur modern MVVM, Room Database, Firebase Authentication, serta 4 Layar Utama dengan desain presisi *Pixel-Perfect* berbasis **Asset Pack Figma**:

### 📱 1. Layar Beranda (Dashboard Screen)
- **Header Top Bar Dark Forest Green (`#1E5321`)**:
  - Logo Pill `"NutriTrack"` berikon daun `ic_nav_beranda`.
  - Salam personalisasi `"Halo, Gerardo Yoel!"` & tanggal harian (*contoh: "Rab, 9 Des 2026"*).
  - Akses Bantuan Panduan URT (`?`) & Foto Avatar Pengguna.
- **Hero Card "Isi Piringku"**:
  - Indikator **Semi-Donut Arc Gauge 5-Segmen** (`DiversityArcGauge`).
  - Status badge kelengkapan gizi (`"● Bervariasi"` / `"● Belum Bervariasi"`).
  - 5 Badge Kelompok Pangan dengan **centang hijau otomatis** jika kelompok pangan telah tercatat hari ini.
  - Kartu Rekomendasi Hari Ini *"Lengkapi hari ini: + Buah + Nabati"* dengan chip berwarna.
- **Grid 3 Kartu Statistik (Latar Hijau Pastel `#EEF9DB`)**:
  - **Catatan**: Jumlah total catatan makanan harian.
  - **Tersering**: Kelompok pangan yang paling sering dikonsumsi (misal: `"Hewani"`).
  - **Total Porsi**: Total akumulasi porsi makanan harian.
- **Waktu Makan Grid (4 Kartu Simetris)**:
  - Kartu *Sarapan*, *Siang*, *Malam*, dan *Camilan* dengan garis indikator status berwarna hijau di bagian bawah.
- **Kartu Grafik Tren 7 Hari**:
  - Chart vertikal 7 hari (K, J, S, M, S, S, R) dengan penanda angka aktif di atas hari ini dan badge streak `"🔥 4 Hari Beruntun"`.
- **Disclaimer Etis & Floating Navigation Bar**:
  - Penanda edukatif refleksi diri serta bilah navigasi melayang kapsul gelap (`#161D18`).

### 📜 2. Layar Riwayat Makan (Consumption List Screen)
- **Header Top Bar**: Judul *"Riwayat Makan"*, Tanggal, dan tombol *"Semua Tanggal"* berikon kalender.
- **Weekly Date Strip (`46dp x 68dp`)**:
  - Strip 7 hari dengan kapsul aktif berwarna gelap (`#1E5321`), teks tanggal putih, dan **titik indikator hijau 5dp (`dotIndicator`)** di bawahnya.
- **Pencarian Real-Time & Filter Chips**:
  - Field pencarian *"Cari nama makanan..."* dengan ikon kaca pembesar `Q`.
  - Filter chips kelompok pangan & waktu makan untuk pemfilteran cepat.
- **Kartu Catatan Makanan (`SwipeableMealCard`)**:
  - Wadah ilustrasi 2D 52x52dp kelompok pangan (`cat_karbohidrat`, `cat_protein_hewani`, dll.).
  - Timestamp waktu (*"07:15 • Sarapan"*), Pill Badge kelompok pangan, nama makanan, dan konversi URT (*"1.5 Porsi • ≈ 3 centong"*).
  - **Usap Kiri / Kanan (Swipe-to-Dismiss)**: Usap kartu ke kanan untuk langsung **Edit** atau ke kiri untuk **Hapus**.
- **Banner Jurnal Hari Ini**: Ringkasan total catatan dan variasi kelompok pangan harian.

### 📝 3. Layar Catat Makanan Baru (Consumption Form Screen)
- **Banner Header**: Kartu hijau pastel (`#EEF9DB`) berilustrasi `fig_2d_ingredients` + *"Lengkapi Piringmu - Pantau 5 kelompok pangan"*.
- **Formulir Berpenomoran 1 s/d 5**:
  1. **Waktu Makan**: Chip pilihan *Sarapan* (aktif hijau `#1E5321`), *Makan Siang*, *Makan Malam*, *Camilan*.
  2. **Nama Makanan \***: Input nama makanan + *Quick Add Chips* pemicu cepat (*+ Nasi Merah, + Telur Rebus, + Tempe Goreng, + Tumis Kangkung*).
  3. **Kelompok Pangan \***: 5 Chip kelompok pangan dengan border 1.5dp `#1E5321` & centang hijau saat terpilih.
  4. **Takaran Porsi & Satuan (URT) \***: Stepper porsi 44dp circular button, chip pilihan Satuan URT (*Porsi Standar, Piring, Potong, Mangkok, Buah, Gram*), dan **Kotak Panduan URT Kemenkes RI** (`#EEF9DB`).
  5. **Catatan Opsional & Validasi Real-Time**: Input pesan tambahan + Tombol **Reset** & **+ Simpan Catatan** (`#1E5321`).

### 🔎 4. Layar Detail Konsumsi (Consumption Detail Screen)
- **Header & Kartu Utama**: Tombol kembali `<-`, judul *"Detail Konsumsi"*, tombol Edit pensil, tombol Hapus merah, lingkaran ilustrasi 56x56dp, nama makanan, dan subjudul porsi.
- **Grid Metrik 2x2 (#EEF9DB)**: Kartu informasi Tanggal, Waktu Makan, Porsi & Satuan, dan Jam Pencatatan (`12:30 WIB`).
- **Status Bar 5 Kelompok Pangan**: Indikator kelengkapan 5 kelompok pangan dengan centang hijau pada kelompok yang terpenuhi.
- **Rekomendasi Isi Piringku & Pelengkap Hari Ini**: Kotak panduan anjuran porsi Kemenkes + Chip saran pelengkap gizi (*Tempe Bacem, Pepaya Potong*).
- **Tombol Aksi Cepat**: Tombol **Catat Lagi**, **Hapus**, dan **Ubah** (`#1E5321`).

---

## 🗄️ 2. Arsitektur Data & Model Persistensi (Room DB)

Data aplikasi disimpan secara permanen di dalam SQLite lokal menggunakan **Room Database**:

### Model Entity (`FoodRecordEntity.kt`)
```kotlin
@Entity(tableName = "food_records")
data class FoodRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,             // Format: "yyyy-MM-dd"
    val mealTime: String,         // SARAPAN, MAKAN_SIANG, MAKAN_MALAM, CAMILAN
    val foodName: String,         // Nama makanan
    val foodGroup: String,        // KARBOHIDRAT, PROTEIN_HEWANI, PROTEIN_NABATI, SAYURAN, BUAH
    val portion: Double,          // Nilai porsi (misal: 1.0, 1.5)
    val portionUnit: String,      // PORSI, PIRING, POTONG, MANGKOK, BUAH, GRAM
    val notes: String = "",       // Catatan opsional
    val createdAt: Long = System.currentTimeMillis()
)
```

---

## 🎨 3. Palet Warna & Tema (Design System)

NutriTrack menggunakan skema warna alam botani (*Natural Botanical Palette*) yang konsisten:

| Komponen / Peran | Kode Warna Hex | Tampilan Visual |
| :--- | :--- | :--- |
| **Dark Forest Green (Header & Primary Button)** | `#1E5321` / `#005331` | Green Dark Header Bar & Buttons |
| **Pastel Green Fill (Cards & Banners)** | `#EEF9DB` / `#EBF9E3` | Light Green Cards Background |
| **Lime Accent (Progress & Gauge)** | `#9CE522` / `#5BB318` | Active Gauges & Accents |
| **Karbohidrat (Amber/Yellow)** | `#FEF3C7` / `#D97706` | Amber Pastel Container & Accent |
| **Protein Hewani (Coral/Red)** | `#FEE2E2` / `#EA580C` | Coral Pastel Container & Accent |
| **Protein Nabati (Lime Green)** | `#ECFCCB` / `#65A30D` | Lime Pastel Container & Accent |
| **Sayur-sayuran (Emerald Green)** | `#D1FAE5` / `#059669` | Emerald Pastel Container & Accent |
| **Buah-buahan (Soft Pink/Rose)** | `#FCE7F3` / `#DB2777` | Pink Pastel Container & Accent |

---

## 📁 4. Struktur Direktori Proyek

```
app/src/main/java/com/example/kelompok1_nutritrack/
├── MainActivity.kt                       # Entry point & Activity setup
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt               # Room Database Configuration
│   │   ├── FoodRecordDao.kt             # Data Access Object (Room Queries)
│   │   └── FoodRecordEntity.kt          # Room Entity Model
│   ├── model/
│   │   ├── FoodGroup.kt                 # Enum 5 Kelompok Pangan
│   │   ├── MealTime.kt                  # Enum 4 Waktu Makan
│   │   ├── NutritionReference.kt        # Panduan URT Kemenkes & Ikon Mapper
│   │   └── PortionUnit.kt               # Enum Satuan URT
│   └── repository/
│       └── FoodRepository.kt            # Abstraksi Repositori Data
├── domain/
│   └── NutriTrackLogic.kt              # Logika Validasi Input & Kalkulasi Gizi
├── ui/
│   ├── components/                      # Komponen UI Reusable
│   │   ├── AccountBottomSheet.kt
│   │   ├── DiversityArcGauge.kt
│   │   ├── NutriFloatingBottomBar.kt
│   │   ├── PortionStepperUrtBox.kt
│   │   ├── SwipeableMealCard.kt
│   │   ├── UrtGuideBottomSheet.kt
│   │   ├── WeeklyDateStrip.kt
│   │   └── WeeklyTrendChart.kt
│   ├── navigation/
│   │   └── NutriTrackNavGraph.kt        # Jetpack Compose Navigation
│   ├── screens/                         # 5 Layar Utama
│   │   ├── DashboardScreen.kt
│   │   ├── ConsumptionListScreen.kt
│   │   ├── ConsumptionFormScreen.kt
│   │   ├── ConsumptionDetailScreen.kt
│   │   └── LoginScreen.kt
│   ├── theme/                           # Sistem Tema Material3
│   └── viewmodel/
│       ├── AuthViewModel.kt             # Firebase Authentication ViewModel
│       └── NutriTrackViewModel.kt       # ViewModel Utama NutriTrack
└── res/
    └── drawable/                        # 22+ Vector XML Icons & 10 2D Illustrations
```

---

## 🚀 5. Cara Menjalankan Aplikasi di Android Studio

### Prasyarat Sistem:
- **Android Studio**: Android Studio Ladybug / 2026.1.3 atau yang lebih baru.
- **JDK**: Java Development Kit (JDK) 17 / 21.
- **Android SDK**: Compile SDK 34/35+, Min SDK 24 (Android 7.0 Nougat+).

### Langkah Menjalankan:
1. **Clone Repository**:
   ```bash
   git clone https://github.com/username/Kelompok1_Nutritrack.git
   ```
2. **Buka Proyek**:
   Buka Android Studio, pilih **Open**, lalu arahkan ke folder `Kelompok1_Nutritrack`.
3. **Gradle Sync**:
   Tunggu hingga proses *Gradle Sync* selesai.
4. **Jalankan Aplikasi**:
   Pilih emulator atau HP fisik Android yang terhubung, lalu tekan **Run `app`** (`Shift + F10`).

---

👥 **Dikembangkan oleh Kelompok 1**:
- Gerardo Yoel (`322410007@student.machung.ac.id`)
- Tim Kelompok 1 NutriTrack
