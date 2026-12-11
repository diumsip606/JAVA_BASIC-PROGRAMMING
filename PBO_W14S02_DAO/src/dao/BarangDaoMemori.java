/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Gaudium
 */
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.Barang;
import model.BarangSudahAdaException;
import model.DataAksesException;

// Implementasi interface yang sama, tanpa database: data disimpan di Map dalam memori
public class BarangDaoMemori implements BarangDao {

    // LinkedHashMap menjaga urutan penambahan, kunci = kode barang
    private final Map<String, Barang> data = new LinkedHashMap<>();

    @Override
    public void tambah(Barang b) {
        if (data.containsKey(b.getKode())) {
            throw new BarangSudahAdaException("Kode barang sudah ada: " + b.getKode());
        }
        data.put(b.getKode(), b);
    }

    @Override
    public Optional<Barang> cariByKode(String kode) {
        return Optional.ofNullable(data.get(kode));
    }

    @Override
    public List<Barang> semua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public List<Barang> cari(String kataKunci) {
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : data.values()) {
            // kode persis ATAU nama mengandung kata kunci (tanpa membedakan huruf besar/kecil)
            if (b.getKode().equals(kataKunci)
                    || b.getNama().toLowerCase().contains(kataKunci.toLowerCase())) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    @Override
    public boolean ubah(Barang b) {
        if (!data.containsKey(b.getKode())) return false;
        data.put(b.getKode(), b);
        return true;
    }

    @Override
    public boolean hapus(String kode) {
        return data.remove(kode) != null;
    }

    @Override
    public void pindahStok(String asal, String tujuan, int jumlah) {
        Barang a = data.get(asal);
        Barang t = data.get(tujuan);
        if (a == null || t == null || a.getStok() < jumlah) {
            throw new DataAksesException("Pindah stok gagal: barang tidak ada / stok kurang");
        }
        a.setStok(a.getStok() - jumlah);
        t.setStok(t.getStok() + jumlah);
    }
}
