/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author Gaudium
 */
import dao.BarangDao;
import dao.BarangDaoJdbc;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import model.Barang;
import model.BarangSudahAdaException;
import model.DataAksesException;
import service.BarangService;

public class Main {

    static Scanner input = new Scanner(System.in);

    // Main hanya bicara dengan service, tidak ada SQL di sini
    static BarangDao dao = new BarangDaoJdbc();
    static BarangService service = new BarangService(dao);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== MENU BARANG ===");
            System.out.println("1. Tampilkan semua");
            System.out.println("2. Cari barang");
            System.out.println("3. Tambah barang");
            System.out.println("4. Ubah barang");
            System.out.println("5. Hapus barang");
            System.out.println("6. Pindah stok antar barang");
            System.out.println("0. Keluar");
            String pilihan = bacaTeks("Pilih: ");

            try {
                switch (pilihan) {
                    case "1": cetakHasil(service.daftarBarang()); break;
                    case "2": cetakHasil(service.cari(bacaTeks("Kode/Nama: "))); break;
                    case "3": tambahBarang(); break;
                    case "4": ubahBarang(); break;
                    case "5": hapusBarang(); break;
                    case "6": pindahStok(); break;
                    case "0": return;
                    default: System.out.println("Pilihan tidak tersedia");
                }
            } catch (IllegalArgumentException ex) {   // pelanggaran aturan bisnis
                System.out.println("Input tidak valid: " + ex.getMessage());
            } catch (BarangSudahAdaException ex) {    // pelanggaran aturan data
                System.out.println("Ditolak: " + ex.getMessage());
            } catch (DataAksesException ex) {         // kegagalan teknis database
                System.out.println("Error database: " + ex.getMessage());
            }
        }
    }

    static void tambahBarang() {
        String kode = bacaTeks("Kode barang: ");
        String nama = bacaTeks("Nama barang: ");
        String kategori = bacaTeks("Kategori   : ");
        BigDecimal hargaBeli = BigDecimal.valueOf(bacaAngka("Harga beli : "));
        BigDecimal hargaJual = BigDecimal.valueOf(bacaAngka("Harga jual : "));
        int stok = bacaAngka("Stok       : ");

        service.tambahBarang(new Barang(kode, nama, kategori, hargaBeli, hargaJual, stok));
        System.out.println("Barang berhasil ditambahkan");
    }

    static void ubahBarang() {
        String kode = bacaTeks("Kode barang yang diubah: ");
        String nama = bacaTeks("Nama baru      : ");
        String kategori = bacaTeks("Kategori baru  : ");
        BigDecimal hargaBeli = BigDecimal.valueOf(bacaAngka("Harga beli baru: "));
        BigDecimal hargaJual = BigDecimal.valueOf(bacaAngka("Harga jual baru: "));
        int stok = bacaAngka("Stok baru      : ");

        boolean berhasil = service.ubahBarang(new Barang(kode, nama, kategori, hargaBeli, hargaJual, stok));
        System.out.println(berhasil ? "Barang berhasil diubah" : "Kode tidak ditemukan");
    }

    static void hapusBarang() {
        String kode = bacaTeks("Kode barang yang dihapus: ");
        if (!bacaTeks("Yakin hapus? (y/n): ").equalsIgnoreCase("y")) {
            System.out.println("Batal dihapus");
            return;
        }
        System.out.println(service.hapusBarang(kode) ? "Barang berhasil dihapus" : "Kode tidak ditemukan");
    }

    // Menu baru (langkah 6): operasi transaksi
    static void pindahStok() {
        String asal = bacaTeks("Kode barang asal  : ");
        String tujuan = bacaTeks("Kode barang tujuan: ");
        int jumlah = bacaAngka("Jumlah dipindah  : ");
        service.pindahStok(asal, tujuan, jumlah);
        System.out.println("Stok berhasil dipindahkan");
    }

    // Format cetak sama dengan Minggu 12, tapi sekarang menerima List<Barang>
    static void cetakHasil(List<Barang> daftar) {
        for (Barang b : daftar) {
            System.out.println("---------------------------------------");
            System.out.println("Kode barang: " + b.getKode());
            System.out.println("Nama barang: " + b.getNama());
            System.out.println("Kategori   : " + b.getKategori());
            System.out.println("Harga beli : " + b.getHargaBeli());
            System.out.println("Harga jual : " + b.getHargaJual());
            System.out.println("Stok       : " + b.getStok());
        }
        System.out.println(daftar.isEmpty() ? "Barang tidak ditemukan" : "Jumlah Barang: " + daftar.size());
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
