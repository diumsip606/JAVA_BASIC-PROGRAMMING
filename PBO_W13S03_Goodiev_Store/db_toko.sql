-- Nama		: Gaudium Sipahutar
-- NIM		: 41425029
-- Prodi	: D4 - TRPL

-- week 12 sesi 3 - PBO JDBC (Java Database Connectivity)

-- Membuat tabel barang
CREATE TABLE barang (
	kode VARCHAR(10) PRIMARY KEY,
	nama VARCHAR(100) NOT NULL,
	kategori VARCHAR(50),
	hargabeli NUMERIC(12, 2),
	hargajual NUMERIC(12, 2),
	stok INT
);

-- Mengisi data awal sesuai contoh praktikum
INSERT INTO barang(kode, nama, kategori, hargabeli, hargajual, stok) VALUES
('B001', 'Televisi Hitachi 14 Inchi', 'Elektronik',800000, 900000, 20),
('B002', 'Kulkas 2 Pintu Samsung', 'Elektronik',2800000, 3000000, 15);

-- Update harga B002 karena kurang masukkin angka 0 nya
UPDATE barang
SET hargajual = '3000000'
WHERE kode = 'B002';

-- Cek apakah data sudah masuk
SELECT * FROM barang;
