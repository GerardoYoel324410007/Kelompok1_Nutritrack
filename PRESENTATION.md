# Panduan Presentasi & Defense Proyek UAS — NutriTrack (HT-01)

Panduan ini disusun mengikuti struktur **Bagian 16 (Presentasi dan Defense: 15–18 Menit)** pada dokumen spesifikasi Proyek UAS Pemrograman Bergerak (`SSI3140`).

- **Kelompok 1:** Gerardo Yoel Aprillo Gual (`322410007`) & Aurelia Salsabilla Putri Krisna (`322410019`)
- **Studi Kasus:** `HT-01` — **NutriTrack** (*Edukasi Gizi Seimbang & Keragaman Pangan*)

---

## ⏱️ Susunan Waktu Presentasi (Total 15–18 Menit)

### 1. Pembukaan: Masalah, Pengguna Sasaran & Batas Keselamatan (2 Menit)
- **Masalah:** Masyarakat dan mahasiswa sering fokus pada rasa kenyang/kuantitas karbohidrat tanpa memperhatikan keragaman **5 kelompok pangan** sesuai pedoman *"Isi Piringku"* Kemenkes RI serta kesulitan menakar porsi harian.
- **Pengguna Sasaran:** Mahasiswa, pelajar, dan masyarakat umum yang ingin melakukan refleksi mandiri terhadap variasi asupan makan harian menggunakan satuan Ukuran Rumah Tangga (URT).
- **Batas Keselamatan (Wajib Disebutkan):** Aplikasi hanya menggunakan **data simulasi** saat demonstrasi, bersifat **murni edukatif & refleksi diri**, tidak menghitung diagnosis klinis, tidak menggantikan konsultasi ahli gizi/tenaga medis.

### 2. Transformasi dari UTS menuju UAS (3 Menit)
- **Arsitektur Layar:** Dari **1 layar monolitik** saat UTS berkembang menjadi **5 layar terhubung dengan Navigation Compose** (`NutriTrackNavGraph.kt`: *Dashboard, Riwayat Makan, Form Tambah/Ubah, Detail Konsumsi*, plus *Login* & 2 *Bottom Sheet*).
- **Persistensi Data:** Dari **`mutableStateListOf` sementara di RAM** (hilang saat aplikasi ditutup) menjadi **persistensi permanen SQLite lokal / Room DAO** (`FoodRecordEntity`, `FoodRecordDao`, `NutriTrackDatabase`, `SqliteFoodRecordDao` di `nutritrack_local.db`) yang berjalan **100% tanpa internet**, dilengkapi pengayaan sinkronisasi cloud `Firebase Firestore` di `FoodRepository`.
- **Operasi & Fitur Data:** Dari sekadar *Tambah & Tampil* menjadi **CRUD penuh** (termasuk halaman Detail by ID, Form Ubah dengan pemuatan data lama + tombol Batal, dan Hapus dengan dialog konfirmasi), ditambah **pencarian nama, filter kelompok pangan & waktu makan**, serta **4 ringkasan otomatis di Dashboard**.

### 3. Demonstrasi Langsung Aplikasi (6 Menit)
Jalankan menggunakan **data simulasi** sesuai alur minimum Bagian 8:
1. **Dashboard Awal:** Tunjukkan *Arc Gauge* `X/5 Kelompok`, 4 ringkasan wajib (*Jumlah catatan, Kelompok berbeda, Kelompok tersering, Jumlah per waktu makan*), grafik tren 7 hari, dan panduan URT (`?`).
2. **Validasi Form (`FAB +`):** Demo input nama kosong → ditolak; porsi diisi huruf `"abc"` → ditolak tanpa crash; porsi `0` atau `15` → ditolak.
3. **Create:** Simpan data simulasi valid (misal `"Pepes Ikan Kembung"`, *Protein Hewani*, `1.0 Porsi`, *Makan Siang*) → tunjukkan pesan berhasil dan perubahan otomatis di Riwayat & Dashboard.
4. **Read Detail & Update:** Ketuk item di Riwayat → masuk ke **Detail Konsumsi** → ketuk **Ubah** → tunjukkan **data lama otomatis termuat** → ubah porsi ke `1.5` → **Simpan Perubahan**.
5. **Pencarian & Filter:** Di layar Riwayat, ketik kata kunci pada kolom cari, lalu klik chip filter *Kelompok Pangan* dan *Waktu Makan*.
6. **Delete dengan Konfirmasi:** Ketuk Hapus → coba **Batal** dulu (data aman) → ketuk Hapus lagi → **Konfirmasi Hapus** (data hilang & ringkasan Dashboard berkurang).
7. **Uji Persistensi Offline:** Matikan Wi-Fi/Data (Mode Pesawat), tutup paksa aplikasi dari *Recent Apps*, buka ulang → **seluruh data tetap tersimpan utuh**.

### 4. Sesi Defense Individual & Live Modification (4–7 Menit)

Berikut **titik lokasi kode tepat** untuk contoh *Live Modification* pada dokumen spesifikasi UAS halaman 16 agar kedua anggota dapat langsung memodifikasi dengan cepat:

| Contoh Permintaan Dosen (*Live Modification*) | File yang Dibuka | Lokasi & Cara Mengubah |
| :--- | :--- | :--- |
| **1. Mengubah pesan validasi atau batas maksimum porsi** | `domain/NutriTrackLogic.kt` | Fungsi `validateInput(...)` baris `27–46` — ubah teks string return atau batas `if (portion > 10.0)`. |
| **2. Menambah informasi baru pada Card Riwayat** (misal menampilkan catatan `record.notes`) | `ui/components/SwipeableMealCard.kt` | Di dalam `Column` teks kartu (sekitar baris `165–175`), tambahkan `if (record.notes.isNotBlank()) Text(record.notes, ...)`. |
| **3. Mengubah urutan daftar** (misal dari terlama `ASC` atau urut abjad `foodName ASC`) | `data/local/SqliteFoodRecordDao.kt` & `FoodRecordDao.kt` | Ubah parameter `orderBy` `"createdAt DESC"` pada `queryRecords(...)` menjadi `"createdAt ASC"` atau `"foodName ASC"`. |
| **4. Mengubah batas / warna status keragaman gizi** (misal `isDiverse` minimal 4 kelompok atau ganti warna badge) | `domain/NutriTrackLogic.kt` & `ui/screens/DashboardScreen.kt` | Ubah `val isDiverse = distinctGroupsCount >= 3` di `NutriTrackLogic.kt` baris `69`, atau warna `StatusPill` pada `HeroPlateCard` di `DashboardScreen.kt`. |
| **5. Menambah pilihan chip makanan cepat (*Quick-Add*)** | `data/model/NutritionReference.kt` | Fungsi `getQuickAddChips(group)` baris `47–53` — tambahkan string makanan baru ke dalam `listOf(...)`. |
