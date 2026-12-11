/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Gaudium
 */
import java.util.List;
import java.util.Optional;
import model.Barang;

public interface BarangDao {
    void tambah(Barang barang);                 // lempar BarangSudahAdaException jika kode ada
    Optional<Barang> cariByKode(String kode);
    List<Barang> semua();
    List<Barang> cari(String kataKunci);        // cocok kode persis ATAU nama mengandung kata kunci
    boolean ubah(Barang barang);
    boolean hapus(String kode);
    void pindahStok(String kodeAsal, String kodeTujuan, int jumlah); // atomik (transaksi)
}
