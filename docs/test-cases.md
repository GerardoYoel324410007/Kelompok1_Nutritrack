# 🧪 Tabel Pengujian Manual (test-cases.md) - NutriTrack

Dokumen ini berisi 10 skenario pengujian manual (TC-01 s.d. TC-08 wajib, TC-09 & TC-10 tambahan untuk fitur makanan campuran) untuk aplikasi **NutriTrack** (Edukasi Gizi Seimbang & Keragaman Pangan).

> Satuan berat yang dipakai adalah **gram (g)**. Tombol − / + mengubah berat **50 g** sekali tekan (minimum 50 g lewat tombol, maksimum 1000 g). Berat awal saat kelompok dipilih: Karbohidrat 100 g, Protein Hewani 50 g, Protein Nabati 50 g, Sayur-sayuran 100 g, Buah-buahan 100 g.

---

### 📋 Tabel Skenario Pengujian Manual

| ID Skenario | Nama Skenario Uji | Langkah Pengujian | Input Data | Hasil yang Diharapkan (*Expected Output*) | Status |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **TC-01** | Aplikasi Pertama Dibuka | Buka aplikasi NutriTrack pertama kali di emulator / perangkat. | - | TopAppBar & Disclaimer muncul. Ringkasan Gizi menunjukkan `0 Makanan`, `0 / 5 Jenis`, `0 g`, status `Belum Bervariasi`, dan Card *Empty State* ("Belum Ada Catatan Makanan") tampil. | **Uji ulang** |
| **TC-02** | Input Valid (Tambah Catatan) | Pilih waktu makan, isi nama makanan valid, biarkan kelompok default Karbohidrat dengan berat valid, lalu tekan **TAMBAH**. | Waktu: `Sarapan`<br>Nama: `Nasi Merah`<br>Kelompok: `Karbohidrat`<br>Berat Karbohidrat: `100`<br>Catatan: `Organik` | Data berhasil ditambahkan ke daftar riwayat (*LazyColumn*) di urutan teratas dengan chip `🍚 Karbo 100 g`. Ringkasan terupdate (`1 Makanan`, `1 / 5 Jenis`, `100 g`), form input otomatis di-reset. | **Uji ulang** |
| **TC-03** | Input Wajib Kosong | Kosongkan field Nama Makanan, lalu tekan tombol **TAMBAH**. | Nama: ` ` (Kosong)<br>Berat: `100` | Pesan error merah muncul: *"Nama makanan tidak boleh kosong."*. Data tidak bertambah ke daftar riwayat. | **PASS** |
| **TC-04** | Berat Diisi Huruf / Karakter Non-Angka | Ketik karakter huruf pada kotak berat salah satu kelompok, lalu tekan **TAMBAH**. | Nama: `Ayam Bakar`<br>Kelompok: `Protein Hewani`<br>Berat Protein Hewani: `abc` | Pesan error merah muncul: *"Berat Protein Hewani harus berupa angka yang valid (contoh: 100 atau 150)."* dan kotak berat kelompok tersebut berwarna merah. Data tidak tersimpan. | **Uji ulang** |
| **TC-05** | Tombol takaran berat (−/+) berfungsi | Pada baris berat Karbohidrat, tekan **+** lalu **−**. | Berat awal `100` | Tekan **+** menjadi `150`, tekan **−** kembali `100`. Tombol − berhenti di `50`, tombol + berhenti di `1000`. Total berat di bawah daftar ikut berubah. | **Uji ulang** |
| **TC-06** | Tambah Beberapa Data (Keragaman Pangan) | Tambahkan makanan dengan 3 kelompok pangan berbeda, baik sebagai 3 catatan terpisah maupun 1 catatan campuran. | 1. Nasi (Karbohidrat)<br>2. Telur (Protein Hewani)<br>3. Bayam (Sayur-sayuran) | Jumlah kelompok pangan menjadi `3 / 5 Jenis`. Status badge berubah dari `Belum Bervariasi` (kuning) menjadi `Cukup Bervariasi` (hijau), pesan edukatif terupdate pujian, dan 3 indikator *Isi Piringku* tercentang. | **Uji ulang** |
| **TC-07** | Cek Perhitungan Ringkasan & Tips Edukatif | Amati perubahan metrik ringkasan gizi harian setelah menambah & menghapus catatan. | Tambah catatan `150 g` & `200 g`<br>Hapus 1 item | Total berat terakumulasi secara presisi (contoh: `350 g`). Saat item dihapus, jumlah catatan, kelompok unik, dan total berat berkurang secara *real-time*. Angka ≥ 1000 ditampilkan dengan titik ribuan (contoh: `1.250 g`). | **Uji ulang** |
| **TC-08** | Uji Tombol Reset Form | Isi beberapa field form (nama, catatan, pilih kelompok tambahan, ubah berat), lalu tekan tombol **RESET**. | Nama: `Ikan Goreng`<br>Kelompok: `Protein Hewani` (berat `150`)<br>Catatan: `Pedes` | Seluruh input form kembali ke keadaan default (Sarapan, Nama Kosong, hanya Karbohidrat terpilih dengan berat `100`, Catatan Kosong) dan pesan error hilang. | **Uji ulang** |
| **TC-09** | Tidak Memilih Kelompok Makanan | Isi nama makanan, batalkan pilihan Karbohidrat sehingga tidak ada kelompok terpilih, lalu tekan **TAMBAH**. | Nama: `Air Putih`<br>Kelompok: (tidak ada) | Muncul petunjuk "Pilih kelompok makanan di atas untuk mengisi beratnya" dan pesan error merah *"Pilih minimal 1 kelompok makanan."*. Data tidak tersimpan. | **Uji ulang** |
| **TC-10** | Satu Catatan Makanan Campuran | Isi nama menu, pilih 3 kelompok sekaligus, atur berat masing-masing, lalu tekan **TAMBAH**. | Nama: `Nasi Pecel`<br>Karbohidrat `100`<br>Protein Nabati `50`<br>Sayur-sayuran `100` | Tersimpan sebagai **1 catatan** dengan chip `🍚 Karbo 100 g`, `🥜 Nabati 50 g`, `🥦 Sayur 100 g` dan total `250 g`. Ringkasan: `1 Makanan`, `3 / 5 Jenis`, `250 g`, status `Cukup Bervariasi`. Bar rincian Karbohidrat dan Sayur masing-masing 40%, Protein Nabati 20%. | **Uji ulang** |

---

### 📝 Catatan Tambahan Pengujian:
- Seluruh pengujian di atas dilakukan secara manual pada perangkat android kami.
- Penanganan angka desimal dengan koma (misal `152,5`) otomatis dikonversi menjadi `152.5` tanpa memicu crash.
