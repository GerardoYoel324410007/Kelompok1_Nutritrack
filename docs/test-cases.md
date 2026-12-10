# Tabel Pengujian Manual (test-cases.md)

Dokumen ini berisi **8 skenario pengujian manual wajib** untuk aplikasi **NutriTrack** sesuai dengan persyaratan UTS.

---

## 🧪 Tabel Skenario Pengujian Manual (8 Skenario Wajib)

| No | Skenario Pengujian | Langkah Pengujian | Ekspektasi Hasil (Expected Output) | Status |
| :-: | :--- | :--- | :--- | :-: |
| **1** | **Aplikasi Pertama Kali Dibuka (*Empty State*)** | Buka aplikasi NutriTrack saat baru di-install / di-run. | Tampil layar utama, Banner Disclaimer, Ringkasan Gizi menunjukkan 0 Catatan, 0/5 Kelompok, 0 Porsi, dan kartu *Empty State* ("Belum Ada Catatan Makanan"). | **PASS** |
| **2** | **Input Valid (Semua Data Terisi Sesuai)** | Pilih *Makan Siang*, isi Nama: `"Nasi Merah"`, Kelompok: *Karbohidrat*, Porsi: `1.0`, Satuan: *Piring*, Catatan: `"Sedikit"`, lalu tekan **TAMBAH**. | Data berhasil ditambahkan ke daftar riwayat, form di-reset kembali, total porsi & kelompok bertambah. | **PASS** |
| **3** | **Input Wajib Kosong (Nama Makanan Kosong)** | Biarkan Nama Makanan kosong, isi porsi `1.0`, lalu tekan **TAMBAH**. | Tampil pesan error berwarna merah: `"Nama makanan tidak boleh kosong."`, data tidak ditambahkan. | **PASS** |
| **4** | **Porsi Diisi Huruf / Teks Tidak Valid** | Isi Nama: `"Ayam Goreng"`, isi Porsi: `"abc"`, lalu tekan **TAMBAH**. | Tampil pesan error berwarna merah: `"Jumlah porsi harus berupa angka yang valid (contoh: 1.0 atau 1.5)."`, data tidak ditambahkan. | **PASS** |
| **5** | **Porsi Bernilai Negatif atau Nol** | Isi Nama: `"Bayam"`, isi Porsi: `0.0` atau `-1.0`, lalu tekan **TAMBAH**. | Tampil pesan error berwarna merah: `"Jumlah porsi harus lebih besar dari 0."`, data tidak ditambahkan. | **PASS** |
| **6** | **Tambah Beberapa Data & Cek Perhitungan Ringkasan Gizi** | Tambah 3 makanan berbeda: 1. *Nasi Merah* (Karbohidrat), 2. *Dada Ayam* (Protein Hewani), 3. *Cah Bayam* (Sayuran). | Ringkasan terupdate menjadi 3 Catatan, **3 / 5 Jenis Kelompok**, Progress Bar **60%**, dan status berubah menjadi **`Cukup Bervariasi`**. | **PASS** |
| **7** | **Uji Tombol Reset Form** | Isi Nama: `"Pisang"`, ubah porsi menjadi `2.0`, pilih Satuan: *Buah*, lalu tekan tombol **RESET**. | Seluruh field form kembali ke kondisi awal (*Sarapan, Nama Kosong, Karbohidrat, Porsi 1.0, Porsi Standar, Pesan Error Hilang*). | **PASS** |
| **8** | **Uji Hapus Catatan Makanan** | Tekan ikon tempat sampah (Hapus) pada salah satu item di daftar riwayat makan. | Item tersebut terhapus dari daftar riwayat `LazyColumn`, total porsi dan kelompok pada ringkasan gizi berkurang secara otomatis. | **PASS** |
