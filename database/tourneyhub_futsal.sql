-- =====================================================================
-- TourneyHub Futsal - skema database (OPSIONAL)
-- Aplikasi membuat database & tabel ini otomatis saat pertama dijalankan.
-- Berkas ini hanya untuk dokumentasi / membuat ulang secara manual di phpMyAdmin.
-- Akun Admin dibuat oleh aplikasi (username: admin, password awal: admin123).
-- =====================================================================
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS `tourneyhub_futsal` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `tourneyhub_futsal`;

-- Akun pengguna (peran: Admin / User). Password disimpan sebagai hash PBKDF2.
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(40) NOT NULL UNIQUE,
  `password_hash` VARCHAR(255) NOT NULL,
  `full_name` VARCHAR(100) NOT NULL,
  `user_role` VARCHAR(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Turnamen. phase: Pendaftaran -> Berlangsung -> Selesai
CREATE TABLE IF NOT EXISTS `tournaments` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `game` VARCHAR(40) NOT NULL,
  `event_date` DATE NOT NULL,
  `location` VARCHAR(120) NOT NULL,
  `quota` INT NOT NULL,
  `fee` BIGINT NOT NULL,
  `phase` VARCHAR(20) NOT NULL DEFAULT 'Pendaftaran'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Pengumuman dari panitia.
CREATE TABLE IF NOT EXISTS `announcements` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `title` VARCHAR(120) NOT NULL,
  `content` VARCHAR(1000) NOT NULL,
  `created_at` DATE NOT NULL,
  `author` VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Data induk tim.
CREATE TABLE IF NOT EXISTS `teams` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(80) NOT NULL UNIQUE,
  `captain` VARCHAR(80) NOT NULL,
  `contact` VARCHAR(20) NOT NULL,
  `campus` VARCHAR(100) NOT NULL,
  `members` INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Pendaftaran tim ke turnamen + status pembayaran.
CREATE TABLE IF NOT EXISTS `registrations` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `tournament_id` INT NOT NULL,
  `team_id` INT NOT NULL DEFAULT 0,
  `team_name` VARCHAR(80) NOT NULL DEFAULT '',
  `registered_at` DATE NOT NULL,
  `payment_status` VARCHAR(30) NOT NULL,
  `notes` VARCHAR(255) NOT NULL DEFAULT '',
  `owner_id` INT NOT NULL DEFAULT 0,
  FOREIGN KEY (`tournament_id`) REFERENCES `tournaments`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Foto bukti pembayaran (satu per pendaftaran).
CREATE TABLE IF NOT EXISTS `payment_proofs` (
  `registration_id` INT PRIMARY KEY,
  `file_name` VARCHAR(160) NOT NULL,
  `mime` VARCHAR(40) NOT NULL,
  `data` MEDIUMBLOB NOT NULL,
  `uploaded_by` VARCHAR(100) NOT NULL,
  `uploaded_at` DATETIME NOT NULL,
  FOREIGN KEY (`registration_id`) REFERENCES `registrations`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Bagan pertandingan sistem gugur.
CREATE TABLE IF NOT EXISTS `brackets` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `tournament_id` INT NOT NULL,
  `round_name` VARCHAR(40) NOT NULL,
  `team_a_name` VARCHAR(80) NOT NULL,
  `team_b_name` VARCHAR(80) NOT NULL,
  `score_a` INT NOT NULL DEFAULT 0,
  `score_b` INT NOT NULL DEFAULT 0,
  `played` TINYINT(1) NOT NULL DEFAULT 0,
  `match_status` VARCHAR(20) NOT NULL DEFAULT 'Belum Main',
  `kickoff` VARCHAR(40) NOT NULL DEFAULT '',
  FOREIGN KEY (`tournament_id`) REFERENCES `tournaments`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
