# 🌿 NutriTrack — Aplikasi Edukasi Gizi Seimbang & Keragaman Pangan

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-green.svg)](https://developer.android.com/jetpack/compose)
[![Firebase Auth](https://img.shields.io/badge/Firebase-Authentication-FFCA28.svg)](https://firebase.google.com/docs/auth)
[![Cloud Firestore](https://img.shields.io/badge/Cloud%20Firestore-25.1.1-orange.svg)](https://firebase.google.com/docs/firestore)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-brightgreen.svg)](https://developer.android.com/about/versions/nougat)

**NutriTrack** adalah aplikasi Android berbasis **Jetpack Compose (Material3)**, **Firebase Authentication**, dan **Firebase Cloud Firestore** yang dirancang untuk mengedukasi masyarakat tentang pentingnya **keragaman gizi harian** dan **pola makan seimbang** berdasarkan panduan *"Isi Piringku"* dari Kementerian Kesehatan Republik Indonesia (Kemenkes RI).

Aplikasi ini berfokus pada evaluasi **keragaman 5 kelompok pangan utama** (*Karbohidrat, Protein Hewani, Protein Nabati, Sayur-sayuran, dan Buah-buahan*) beserta takaran **Ukuran Rumah Tangga (URT)**, bukan sekadar menghitung kalori. Pengguna dapat secara mandiri mencatat, meninjau, dan merefleksikan pola makan harian mereka secara praktis.

---

## 📌 1. Fitur Utama Aplikasi

NutriTrack dibangun dengan arsitektur **MVVM**, navigasi Jetpack Compose, sinkronisasi cloud real-time (dengan *offline persistence*), serta **5 Layar Utama** dan **2 Bottom Sheet** bergaya desain *Organic Botanical Wellness*:

### 📱 1. Beranda — Dashboard Gizi (`DashboardScreen`)
- **Header Gradien Hijau (`#277D1D → #1F6817`) dengan Ornamen Botani**:
  - Logo pill `"NutriTrack"`, sapaan personalisasi (`"Halo, <Nama>!"`), dan tanggal hari ini otomatis berformat Indonesia.
  - Tombol bulat bantuan Panduan URT (`?`) dan avatar pengguna (membuka *Account Bottom Sheet*).
- **Hero Card *"Isi Piringku"* (Overlapping Card)**:
  - **Arc Gauge 5-Segmen** (`DiversityArcGauge`) bergradasi hijau (`#67D23B` / `#55B82C`) dengan celah segmen yang jelas dan skor `X / 5 Kelompok`.
  - Pill status variasi gizi (`• Bervariasi` / `• Belum Bervariasi` / `• Lengkap`).
  - 5 Badge Kelompok Pangan dengan **centang hijau otomatis** pada kelompok yang sudah tercatat hari ini.
  - Kartu rekomendasi mint *"Lengkapi hari ini:"* dengan ilustrasi dan *FlowRow* chip kelompok pangan yang belum terpenuhi.
- **Grid 3 Kartu Statistik Mint (`#EBF9E3`)**: Jumlah **Catatan**, kelompok **Tersering**, dan total **Porsi** harian.
- **Waktu Makan Grid (4 Kartu)**: *Sarapan*, *Siang*, *Malam*, dan *Camilan* lengkap dengan jumlah pencatatan dan bar indikator aktif hijau.
- **Grafik Tren 7 Hari (`WeeklyTrendChart`)**: Batang vertikal 7 hari dengan track mint, tooltip skor hari ini, dan pill streak (`🔥 X Hari Beruntun`).
- **Banner Disclaimer Etis & Floating Bottom Bar (`NutriFloatingBottomBar`)**: Pill navigasi gelap (`#1E241C`) mengambang dengan tab aktif pill hijau (`#277D1D`) dan tombol FAB tambah (`+`) di tengah.

### 📜 2. Riwayat Makan (`ConsumptionListScreen`)
- **Header Gradien & Tombol *"Semua Tanggal"***: Menampilkan tanggal aktif serta toggle cepat melihat seluruh riwayat.
- **Weekly Date Strip (`WeeklyDateStrip`)**: 7 kapsul hari terakhir yang sejajar rata; hari aktif berbentuk kapsul hijau (`#277D1D`) lebih tinggi dengan indikator titik putih.
- **Pencarian & 2 Baris Filter**:
  - Search bar berbentuk pill (*"Cari nama makanan..."*).
  - Filter baris 1: `Semua (N)` + 5 kelompok pangan.
  - Filter baris 2: 4 waktu makan (*Sarapan, Makan Siang, Makan Malam, Camilan*).
- **Kartu Catatan Geser (`SwipeableMealCard`)**:
  - Menampilkan ilustrasi 2D kelompok pangan, jam & waktu makan, badge mint kelompok pangan, nama makanan, serta porsi.
  - **Swipe-to-Dismiss**: Geser ke kanan untuk **Ubah** atau geser ke kiri untuk **Hapus** (dengan dialog konfirmasi).
- **Banner Jurnal Hari Ini**: Ringkasan jumlah catatan dan cakupan kelompok pangan pada daftar aktif.

### 📝 3. Catat / Ubah Makanan (`ConsumptionFormScreen`)
- **Top Bar Terang (`#F5F6F8`)**: Tombol kembali, judul dinamis (*Catat Makanan Baru* / *Ubah Catatan Makan*), dan tombol bantuan URT (`?`).
- **Banner Hero *"Lengkapi Piringmu"***: Kartu mint dengan ilustrasi piring gizi seimbang.
- **Input Terstruktur**:
  - **Waktu Makan**: Pill tanggal + chip pilihan *Sarapan, Makan Siang, Makan Malam, Camilan*.
  - **Nama Makanan \***: Kolom input + *Quick-Add Chips* kontekstual sesuai kelompok pangan yang dipilih.
  - **Kelompok Pangan \***: 5 chip *FlowRow* dengan ikon aksen dan ikon centang saat terpilih.
  - **Takaran Porsi \*** (`PortionStepperUrtBox`): Stepper pill (`-` / input angka + satuan / `+`), chip satuan URT (*Porsi Standar, Piring, Potong Sedang, Mangkok, Buah / Biji, Gram*), dan kotak panduan **URT Kemenkes** dinamis.
  - **Catatan (Opsional)** & validasi input real-time.
  - Tombol aksi bawah: **Reset** dan **+ Simpan Catatan** / **Simpan Perubahan**.

### 🔎 4. Detail Konsumsi (`ConsumptionDetailScreen`)
- **Header Gradien & Hero Card Menumpuk**: Tombol kembali, edit, hapus, serta kartu utama berilustrasi 2D, nama makanan, dan ringkasan porsi + waktu makan.
- **Kartu URT Bergradien Mint** & **Grid Metrik 2×2** (*Tanggal, Waktu, Porsi, Jam*).
- **Catatan Pengguna**, **Status 5 Kelompok Pangan**, **Kartu Edukasi Isi Piringku**, dan **Rekomendasi Pelengkap Hari Ini**.
- **Tombol Aksi Bawah**: **Catat Lagi** (duplikasi cepat ke hari ini), **Hapus**, dan **Ubah**.

### 🔐 5. Login & Bottom Sheets (`LoginScreen`, `AccountBottomSheet`, `UrtGuideBottomSheet`)
- **LoginScreen**: Masuk menggunakan akun Google (*Credential Manager* + *Firebase Auth*) atau lanjutkan sebagai **Tamu (Mode Offline)**.
- **AccountBottomSheet**: Menampilkan profil akun Google, status sesi, UID, dan tombol **Keluar (Logout)**.
- **UrtGuideBottomSheet**: Panduan cepat takaran URT Kemenkes RI untuk seluruh 5 kelompok pangan.

---

## 🗄️ 2. Arsitektur Data & Persistensi (Firebase Firestore)

Data catatan konsumsi disimpan di **Firebase Cloud Firestore** per akun pengguna dengan **offline disk persistence** (`PersistentCacheSettings`) aktif secara otomatis, sehingga data tetap tersimpan di perangkat saat offline dan tersinkronisasi real-time saat kembali online.

- **Struktur Koleksi Firestore:**
  ```text
  users/{userId}/food_records/{recordId}
  ```
- **Sinkronisasi Real-Time:** `FoodRepository` menggunakan `addSnapshotListener` yang dibungkus `callbackFlow` ke `StateFlow` di `NutriTrackViewModel`.

### Model Data (`FoodRecordEntity.kt`)
```kotlin
data class FoodRecordEntity(
    val id: Long = 0,
    val userId: String,
    val date: String,             // Format: "yyyy-MM-dd"
    val mealTime: String,         // SARAPAN, MAKAN_SIANG, MAKAN_MALAM, CAMILAN
    val foodName: String,         // Nama makanan
    val foodGroup: String,        // KARBOHIDRAT, PROTEIN_HEWANI, PROTEIN_NABATI, SAYURAN, BUAH
    val portion: Double,          // Nilai porsi (misal: 1.0, 1.5)
    val portionUnit: String = "PORSI", // PORSI, PIRING, POTONG, MANGKOK, BUAH, GRAM
    val notes: String = "",       // Catatan opsional
    val createdAt: Long = System.currentTimeMillis()
)
```

---

## 🎨 3. Design System & Palet Warna

Seluruh token warna didefinisikan terpusat pada [`Color.kt`](app/src/main/java/com/example/kelompok1_nutritrack/ui/theme/Color.kt) mengikuti sistem desain SVG:

| Peran / Token | Kode Hex | Penggunaan |
| :--- | :--- | :--- |
| **`CanvasBg`** | `#F5F6F8` | Latar kanvas utama seluruh layar |
| **`SurfaceWhite`** | `#FFFFFF` | Kartu utama *borderless* dengan *soft shadow* |
| **`HighlightFill`** | `#EBF9E3` | Kartu mint, badge status, chip, dan kotak URT |
| **`NeutralChip`** | `#F2F4F3` | Ikon non-aktif, tombol minus stepper, aksi edit swipe |
| **`BrandGreen` → `BrandGreenDeep`** | `#277D1D` → `#1F6817` | Gradien header, tombol CTA utama, tab aktif, FAB |
| **`BrandGreenText` / `BrandGreenInk`** | `#2D6A14` / `#1B5E12` | Teks & ikon hijau pekat di atas latar mint |
| **`GaugeGreenLight` / `GaugeGreen`** | `#67D23B` / `#55B82C` | Segmen aktif *Arc Gauge* 5 kelompok pangan |
| **`PrimaryInk` / `SecondaryText`** | `#1E241C` / `#666E64` | Teks utama, floating bottom bar, dan teks sekunder |
| **`DestructiveRed` / `DestructiveWash`** | `#F04438` / `#FEE4E2` | Aksi hapus, tombol delete, dan pesan validasi error |
| **5 Aksen Kelompok Pangan** | `#D97706` · `#EA580C` · `#65A30D` · `#059669` · `#DB2777` | Karbohidrat · Hewani · Nabati · Sayuran · Buah |

---

## 📁 4. Struktur Direktori Proyek

```text
app/src/main/
├── java/com/example/kelompok1_nutritrack/
│   ├── MainActivity.kt                       # Entry point & Compose host
│   ├── data/
│   │   ├── auth/
│   │   │   └── GoogleAuthClient.kt           # Helper Firebase Auth & Sign-Out
│   │   ├── local/
│   │   │   └── FoodRecordEntity.kt           # Model data catatan makanan
│   │   ├── model/
│   │   │   └── NutritionReference.kt         # Enum FoodGroup, MealTime, PortionUnit & panduan URT
│   │   └── repository/
│   │       └── FoodRepository.kt             # CRUD & listener real-time Cloud Firestore
│   ├── domain/
│   │   └── NutriTrackLogic.kt                # Validasi input & kalkulasi metrik Dashboard
│   └── ui/
│       ├── components/                       # 10 komponen UI reusable
│       │   ├── AccountBottomSheet.kt
│       │   ├── Components.kt
│       │   ├── DiversityArcGauge.kt
│       │   ├── NutriDesign.kt                # Primitif desain (NutriCard, MintCard, GradientHeader, dll.)
│       │   ├── NutriFloatingBottomBar.kt
│       │   ├── PortionStepperUrtBox.kt
│       │   ├── SwipeableMealCard.kt
│       │   ├── UrtGuideBottomSheet.kt
│       │   ├── WeeklyDateStrip.kt
│       │   └── WeeklyTrendChart.kt
│       ├── navigation/
│       │   └── NutriTrackNavGraph.kt         # Routing Jetpack Compose Navigation
│       ├── screens/                          # 5 layar utama
│       │   ├── DashboardScreen.kt
│       │   ├── ConsumptionListScreen.kt
│       │   ├── ConsumptionFormScreen.kt
│       │   ├── ConsumptionDetailScreen.kt
│       │   └── LoginScreen.kt
│       ├── theme/                            # Color.kt, Shape.kt, Theme.kt, Type.kt
│       └── viewmodel/
│           ├── AuthViewModel.kt              # State autentikasi pengguna
│           └── NutriTrackViewModel.kt        # State catatan, filter & metrik dashboard
└── res/
    ├── drawable/                             # 27 ikon vektor & ilustrasi 2D aktif
    └── drawable-nodpi/                       # 3 ilustrasi raster desain (hero, lengkapi, jurnal)
```

---

## 🚀 5. Cara Menjalankan Aplikasi

### Prasyarat Sistem
- **Android Studio**: Versi terbaru yang mendukung AGP `9.3.3` & Kotlin `2.0.21`.
- **JDK**: Java 11 / 21 (sesuai JBR Android Studio).
- **Android SDK**: `compileSdk 37`, `minSdk 24` (Android 7.0 Nougat ke atas).

### Setup Firebase Console
1. Pastikan file `app/google-services.json` dari proyek Firebase Anda sudah berada di folder `app/`.
2. Di **Firebase Console**, aktifkan:
   - **Authentication → Sign-in method → Google**
   - **Firestore Database → Create database**
3. Atur **Firestore Security Rules** agar pengguna dapat membaca dan menulis datanya sendiri:
   ```javascript
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId}/food_records/{recordId} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```
   *(Jika ingin menguji Mode Tamu/`guest` saat pengembangan, sesuaikan aturan untuk `userId == "guest"`.)*

### Langkah Build & Run
1. **Clone Repository:**
   ```bash
   git clone https://github.com/GerardoYoel324410007/Kelompok1_Nutritrack.git
   ```
2. **Buka di Android Studio** → pilih folder `Kelompok1_Nutritrack`.
3. Jalankan **File → Sync Project with Gradle Files** hingga selesai.
4. Pilih emulator atau perangkat Android, lalu tekan **Run `app`** (`Shift + F10`).

---

## 📚 6. Dokumentasi Terkait
- [Kasus Uji Manual (`docs/test-cases.md`)](docs/test-cases.md)
- [Kontribusi Anggota (`CONTRIBUTIONS.md`)](CONTRIBUTIONS.md)
- [Catatan Penggunaan AI (`AI_USAGE.md`)](AI_USAGE.md)
- [Panduan Presentasi (`PRESENTATION.md`)](PRESENTATION.md)

---

👥 **Dikembangkan oleh Kelompok 1 NutriTrack**:
- Gerardo Yoel (`322410007@student.machung.ac.id`)
- Tim Kelompok 1 NutriTrack
