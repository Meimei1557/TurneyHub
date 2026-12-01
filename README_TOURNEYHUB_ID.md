# TourneyHub — Manajemen Turnamen Futsal

Aplikasi desktop Java Swing (proyek Apache NetBeans) untuk mengelola turnamen futsal, tim peserta, dan pendaftaran.

## Menjalankan di NetBeans
1. Ekstrak folder proyek.
2. Buka NetBeans → **File → Open Project** → pilih folder `TourneyHub`.
3. Pastikan JDK yang dipakai sesuai dengan pengaturan proyek. Sumber proyek telah diuji kompilasinya menggunakan JDK 21.
4. Jalankan proyek melalui **Run Project**.

Data disimpan dalam berkas CSV di folder `data`. Pertahankan folder tersebut saat memindahkan atau mencadangkan proyek.

## Fitur yang tersedia
- Dasbor ringkasan turnamen, tim, pendaftaran, dan pemasukan.
- Kelola turnamen futsal (tambah, ubah, cari, hapus dengan pemeriksaan relasi).
- Kelola tim peserta dan informasi kapten/kontak/jumlah pemain.
- Kelola pendaftaran tim ke turnamen dan status pembayaran.
- Data contoh disesuaikan menjadi futsal; ID dan hubungan pendaftaran tetap dipertahankan.

## Catatan cakupan
Versi sumber yang diterima belum memiliki modul data pemain per individu, jadwal pertandingan, hasil pertandingan, atau klasemen. Modul-modul tersebut tidak dibuat sebagai data tiruan dalam perubahan ini karena memerlukan rancangan entitas, penyimpanan, dan alur bisnis baru. Modul tersebut dapat ditambahkan sebagai tahap pengembangan berikutnya.

## Kompilasi
Proyek berhasil dikompilasi dan dibuat menjadi `dist/TourneyHub.jar` menggunakan Apache Ant dengan JDK 21.


## Bagan pertandingan
Menu **Bagan Pertandingan** membuat pasangan pertandingan sistem gugur dari tim yang sudah terdaftar pada turnamen. Skor akhir dapat dimasukkan melalui tombol **Atur Skor**. Data bagan disimpan pada `data/brackets.csv`. Untuk jumlah tim ganjil, satu tim mendapat bye. Versi ini menyimpan dan mengelola pertandingan babak pertama; pembuatan otomatis babak lanjutan belum tersedia.


### Bagan pertandingan (pengaturan manual)
Pengelola memilih turnamen, lalu klik **Tambah Pertandingan** untuk menentukan nama babak dan memilih sendiri tim pertama serta tim kedua dari daftar tim yang sudah terdaftar. Klik pertandingan untuk mengubah tim atau mengisi skor. Sistem tidak membuat pasangan pertandingan atau menentukan susunan bagan secara otomatis. Gunakan nama babak berurutan seperti `Babak 1`, `Babak 2`, dan `Babak 3` agar kolom tampil berurutan.
