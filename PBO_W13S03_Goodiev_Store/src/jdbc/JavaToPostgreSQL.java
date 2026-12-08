/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package jdbc;

/**
 *
 * @author Gaudium
 */

import java.math.BigDecimal;
import java.sql.*;
import java.sql.SQLException;
import java.util.Scanner;

public class JavaToPostgreSQL {

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== MENU BARANG ===");
            System.out.println("1. Tampilkan semua");
            System.out.println("2. Cari barang");
            System.out.println("3. Tambah barang");
            System.out.println("4. Ubah barang");
            System.out.println("5. Hapus barang");
            System.out.println("0. Keluar");
            String pilihan = bacaTeks("Pilih: ");

            try {
                switch (pilihan) {
                    case "1": tampilBarang(); break;
                    case "2": cariBarang(bacaTeks("Kode/Nama: ")); break;
                    case "3": tambahBarang(); break;
                    case "4": ubahBarang(); break;
                    case "5": hapusBarang(); break;
                    case "0": return;
                    default: System.out.println("Pilihan tidak tersedia");
                }
            } catch (SQLException ex) {
                System.out.println("Error database: " + ex.getMessage());
            }
        }
    }

    static void tampilBarang() throws SQLException {
        try (Connection conn = koneksiPostgres.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM barang");
             ResultSet rs = stmt.executeQuery()) {
            cetakHasil(rs);
        }
    }

    static void cariBarang(String kataKunci) throws SQLException {
        String query = "SELECT * FROM barang WHERE kode = ? OR nama ILIKE ?";
        try (Connection conn = koneksiPostgres.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, kataKunci);
            stmt.setString(2, "%" + kataKunci + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                cetakHasil(rs);
            }
        }
    }

    static void tambahBarang() throws SQLException {
        String kode = bacaTeks("Kode barang: ");
        String nama = bacaTeks("Nama barang: ");
        String kategori = bacaTeks("Kategori   : ");
        BigDecimal hargaBeli = BigDecimal.valueOf(bacaAngka("Harga beli : "));
        BigDecimal hargaJual = BigDecimal.valueOf(bacaAngka("Harga jual : "));
        int stok = bacaAngka("Stok       : ");

        String query = "INSERT INTO barang (kode, nama, kategori, hargabeli, hargajual, stok) "
                     + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = koneksiPostgres.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, kode);
            stmt.setString(2, nama);
            stmt.setString(3, kategori);
            stmt.setBigDecimal(4, hargaBeli);
            stmt.setBigDecimal(5, hargaJual);
            stmt.setInt(6, stok);
            stmt.executeUpdate();
            System.out.println("Barang berhasil ditambahkan");
        }
    }

    static void ubahBarang() throws SQLException {
        String kode = bacaTeks("Kode barang yang diubah: ");
        String nama = bacaTeks("Nama baru      : ");
        String kategori = bacaTeks("Kategori baru  : ");
        BigDecimal hargaBeli = BigDecimal.valueOf(bacaAngka("Harga beli baru: "));
        BigDecimal hargaJual = BigDecimal.valueOf(bacaAngka("Harga jual baru: "));
        int stok = bacaAngka("Stok baru      : ");

        String query = "UPDATE barang SET nama = ?, kategori = ?, hargabeli = ?, "
                     + "hargajual = ?, stok = ? WHERE kode = ?";
        try (Connection conn = koneksiPostgres.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, nama);
            stmt.setString(2, kategori);
            stmt.setBigDecimal(3, hargaBeli);
            stmt.setBigDecimal(4, hargaJual);
            stmt.setInt(5, stok);
            stmt.setString(6, kode);
            int jumlah = stmt.executeUpdate();
            System.out.println(jumlah > 0 ? "Barang berhasil diubah" : "Kode tidak ditemukan");
        }
    }

    static void hapusBarang() throws SQLException {
        String kode = bacaTeks("Kode barang yang dihapus: ");
        if (!bacaTeks("Yakin hapus? (y/n): ").equalsIgnoreCase("y")) {
            System.out.println("Batal dihapus");
            return;
        }
        try (Connection conn = koneksiPostgres.getDBConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM barang WHERE kode = ?")) {
            stmt.setString(1, kode);
            int jumlah = stmt.executeUpdate();
            System.out.println(jumlah > 0 ? "Barang berhasil dihapus" : "Kode tidak ditemukan");
        }
    }

    static void cetakHasil(ResultSet rs) throws SQLException {
        int i = 0;
        while (rs.next()) {
            System.out.println("---------------------------------------");
            System.out.println("Kode barang: " + rs.getString(1));
            System.out.println("Nama barang: " + rs.getString(2));
            System.out.println("Kategori   : " + rs.getString(3));
            System.out.println("Harga beli : " + rs.getString(4));
            System.out.println("Harga jual : " + rs.getString(5));
            System.out.println("Stok       : " + rs.getString(6));
            i++;
        }
        System.out.println(i == 0 ? "Barang tidak ditemukan" : "Jumlah Barang: " + i);
    }

    static String bacaTeks(String pesan) {
        while (true) {
            System.out.print(pesan);
            String teks = input.nextLine().trim();
            if (!teks.isEmpty()) return teks;
            System.out.println("Tidak boleh kosong");
        }
    }

    static int bacaAngka(String pesan) {
        while (true) {
            try {
                int angka = Integer.parseInt(bacaTeks(pesan));
                if (angka >= 0) return angka;
            } catch (NumberFormatException e) {
                // diulang lewat pesan di bawah
            }
            System.out.println("Masukkan angka bulat, minimal 0");
        }
    }
}
