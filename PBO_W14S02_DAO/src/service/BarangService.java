/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author Gaudium
 */
import dao.BarangDao;
import java.math.BigDecimal;
import java.util.List;
import model.Barang;

public class BarangService {

    private final BarangDao dao; // bergantung pada interface, bukan implementasi

    public BarangService(BarangDao dao) {
        this.dao = dao;
    }

    public void tambahBarang(Barang b) {
        validasi(b);
        dao.tambah(b);
    }

    public boolean ubahBarang(Barang b) {
        validasi(b);
        return dao.ubah(b);
    }

    public boolean hapusBarang(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode barang wajib diisi");
        }
        return dao.hapus(kode);
    }

    public List<Barang> daftarBarang() {
        return dao.semua();
    }

    public List<Barang> cari(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank()) {
            throw new IllegalArgumentException("Kata kunci wajib diisi");
        }
        return dao.cari(kataKunci);
    }

    public void pindahStok(String asal, String tujuan, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pindah harus lebih dari 0");
        }
        if (asal == null || tujuan == null || asal.isBlank() || tujuan.isBlank()) {
            throw new IllegalArgumentException("Kode asal dan tujuan wajib diisi");
        }
        if (asal.equals(tujuan)) {
            throw new IllegalArgumentException("Barang asal dan tujuan tidak boleh sama");
        }
        Barang barangAsal = dao.cariByKode(asal)
                .orElseThrow(() -> new IllegalArgumentException("Barang asal tidak ditemukan"));
        if (dao.cariByKode(tujuan).isEmpty()) {
            throw new IllegalArgumentException("Barang tujuan tidak ditemukan");
        }
        if (barangAsal.getStok() < jumlah) {
            throw new IllegalArgumentException("Stok barang asal tidak cukup");
        }
        dao.pindahStok(asal, tujuan, jumlah);
    }

    // Aturan validasi bisnis
    private void validasi(Barang b) {
        if (b.getKode() == null || b.getKode().isBlank() || b.getKode().length() > 10) {
            throw new IllegalArgumentException("Kode wajib diisi, maksimal 10 karakter");
        }
        if (b.getNama() == null || b.getNama().isBlank()) {
            throw new IllegalArgumentException("Nama wajib diisi");
        }
        if (b.getHargaBeli() == null || b.getHargaBeli().compareTo(BigDecimal.ZERO) < 0
                || b.getHargaJual() == null || b.getHargaJual().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
        if (b.getStok() < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
    }
}