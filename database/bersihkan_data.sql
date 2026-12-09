-- =====================================================================
-- TourneyHub Futsal - BERSIHKAN DATA
-- Menghapus SEMUA data (bukti bayar, bagan, pendaftaran, tim, pengumuman, turnamen)
-- dan semua akun User. Akun Admin dipertahankan. Nomor ID dimulai lagi dari 1.
-- Cara pakai: phpMyAdmin > pilih database tourneyhub_futsal > tab SQL > tempel > Go.
-- Memakai DELETE berurutan (anak dulu, induk belakangan) sehingga aman walau
-- pengecekan foreign key aktif. PERHATIAN: tidak bisa dibatalkan.
-- Tutup aplikasi TourneyHub sebelum menjalankan.
-- =====================================================================
USE `tourneyhub_futsal`;

DELETE FROM `payment_proofs`;
DELETE FROM `brackets`;
DELETE FROM `registrations`;
DELETE FROM `teams`;
DELETE FROM `announcements`;
DELETE FROM `tournaments`;
DELETE FROM `users` WHERE `user_role` <> 'Admin';

ALTER TABLE `brackets` AUTO_INCREMENT = 1;
ALTER TABLE `registrations` AUTO_INCREMENT = 1;
ALTER TABLE `teams` AUTO_INCREMENT = 1;
ALTER TABLE `announcements` AUTO_INCREMENT = 1;
ALTER TABLE `tournaments` AUTO_INCREMENT = 1;
ALTER TABLE `users` AUTO_INCREMENT = 1;
