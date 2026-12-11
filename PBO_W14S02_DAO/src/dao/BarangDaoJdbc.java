/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Gaudium
 */
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import jdbc.koneksiPostgres;
import model.Barang;
import model.BarangSudahAdaException;
import model.DataAksesException;

public class BarangDaoJdbc implements BarangDao {

    private static final String KODE_DUPLIKAT = "23505"; // SQLState PostgreSQL: unique violation

    // Memakai koneksi dari kelas Minggu 12
    private Connection koneksi() throws SQLException {
        return koneksiPostgres.getDBConnection();
    }

    // Ubah satu baris ResultSet menjadi objek Barang
    private Barang petakan(ResultSet rs) throws SQLException {
        return new Barang(
                rs.getString("kode"),
                rs.getString("nama"),
                rs.getString("kategori"),
                rs.getBigDecimal("hargabeli"),
                rs.getBigDecimal("hargajual"),
                rs.getInt("stok"));
    }

    @Override
    public void tambah(Barang b) {
        String sql = "INSERT INTO barang (kode, nama, kategori, hargabeli, hargajual, stok) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        // try-with-resources: Connection & PreparedStatement otomatis ditutup
        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getKode());
            ps.setString(2, b.getNama());
            ps.setString(3, b.getKategori());
            ps.setBigDecimal(4, b.getHargaBeli());
            ps.setBigDecimal(5, b.getHargaJual());
            ps.setInt(6, b.getStok());
            ps.executeUpdate();
        } catch (SQLException e) {
            // Terjemahkan galat DB ke exception lapisan data
            if (KODE_DUPLIKAT.equals(e.getSQLState())) {
                throw new BarangSudahAdaException("Kode barang sudah ada: " + b.getKode(), e);
            }
            throw new DataAksesException("Gagal menambah barang", e);
        }
    }

    @Override
    public Optional<Barang> cariByKode(String kode) {
        String sql = "SELECT * FROM barang WHERE kode = ?";
        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari barang", e);
        }
    }

    @Override
    public List<Barang> semua() {
        String sql = "SELECT * FROM barang";
        List<Barang> hasil = new ArrayList<>();
        try (Connection c = koneksi();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(petakan(rs));
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca daftar barang", e);
        }
    }

    @Override
    public List<Barang> cari(String kataKunci) {
        // Sama persis dengan query Minggu 12
        String sql = "SELECT * FROM barang WHERE kode = ? OR nama ILIKE ?";
        List<Barang> hasil = new ArrayList<>();
        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kataKunci);
            ps.setString(2, "%" + kataKunci + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari barang", e);
        }
    }

    @Override
    public boolean ubah(Barang b) {
        String sql = "UPDATE barang SET nama = ?, kategori = ?, hargabeli = ?, "
                   + "hargajual = ?, stok = ? WHERE kode = ?";
        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getNama());
            ps.setString(2, b.getKategori());
            ps.setBigDecimal(3, b.getHargaBeli());
            ps.setBigDecimal(4, b.getHargaJual());
            ps.setInt(5, b.getStok());
            ps.setString(6, b.getKode());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengubah barang", e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        String sql = "DELETE FROM barang WHERE kode = ?";
        try (Connection c = koneksi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus barang", e);
        }
    }

    // ===== Langkah 6: operasi transaksi =====
    @Override
    public void pindahStok(String kodeAsal, String kodeTujuan, int jumlah) {
        // Kurangi stok asal hanya jika stok cukup (dicek di WHERE)
        String kurangi = "UPDATE barang SET stok = stok - ? WHERE kode = ? AND stok >= ?";
        String tambah  = "UPDATE barang SET stok = stok + ? WHERE kode = ?";

        try (Connection c = koneksi()) {
            c.setAutoCommit(false); // matikan auto-commit: mulai transaksi
            try {
                // Langkah 1: kurangi stok asal
                try (PreparedStatement ps = c.prepareStatement(kurangi)) {
                    ps.setInt(1, jumlah);
                    ps.setString(2, kodeAsal);
                    ps.setInt(3, jumlah);
                    // Harus tepat 1 baris; 0 berarti barang tidak ada / stok kurang
                    if (ps.executeUpdate() != 1) {
                        throw new DataAksesException(
                                "Barang asal tidak ditemukan atau stok tidak cukup: " + kodeAsal);
                    }
                }
                // Langkah 2: tambah stok tujuan
                try (PreparedStatement ps = c.prepareStatement(tambah)) {
                    ps.setInt(1, jumlah);
                    ps.setString(2, kodeTujuan);
                    if (ps.executeUpdate() != 1) {
                        throw new DataAksesException("Barang tujuan tidak ditemukan: " + kodeTujuan);
                    }
                }
                c.commit(); // semua langkah sukses: simpan permanen
            } catch (SQLException e) {
                batalkan(c); // gagal di tengah jalan: batalkan semua perubahan
                throw new DataAksesException("Transaksi pindah stok gagal", e);
            } catch (RuntimeException e) {
                batalkan(c);
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membuka koneksi untuk transaksi", e);
        }
    }

    private void batalkan(Connection c) {
        try {
            c.rollback(); // kembalikan data ke kondisi sebelum transaksi
        } catch (SQLException ignored) {
            // koneksi akan ditutup oleh try-with-resources
        }
    }
}