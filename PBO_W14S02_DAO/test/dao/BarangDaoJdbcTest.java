/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Gaudium
 */

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import jdbc.koneksiPostgres;
import model.Barang;
import model.DataAksesException;


public class BarangDaoJdbcTest {

    private BarangDaoJdbc dao;

    // Hapus data uji berdasarkan kode khusus test
    private void bersihkan() throws Exception {
        try (Connection c = koneksiPostgres.getDBConnection();
             Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM barang WHERE kode IN ('T01','T02')");
        }
    }

    @Before
    public void siapkan() throws Exception {
        dao = new BarangDaoJdbc();
        bersihkan(); // bersihkan sebelum
        dao.tambah(new Barang("T01", "Uji A", "UJI", new BigDecimal("100"), new BigDecimal("150"), 50));
        dao.tambah(new Barang("T02", "Uji B", "UJI", new BigDecimal("100"), new BigDecimal("150"), 20));
    }

    @After
    public void rapikan() throws Exception {
        bersihkan(); // bersihkan sesudah
    }

    @Test
    public void commitMenyimpanSemuaPerubahan() {
        dao.pindahStok("T01", "T02", 10);
        assertEquals(40, dao.cariByKode("T01").get().getStok());
        assertEquals(30, dao.cariByKode("T02").get().getStok());
    }

    @Test
    public void rollbackJikaTujuanTidakAda() {
        // Langkah 1 (kurangi T01) sukses, langkah 2 gagal -> langkah 1 harus dibatalkan
        assertThrows(DataAksesException.class, () -> dao.pindahStok("T01", "TIDAK_ADA", 10));
        assertEquals(50, dao.cariByKode("T01").get().getStok());
    }

    @Test
    public void rollbackJikaStokTidakCukup() {
        assertThrows(DataAksesException.class, () -> dao.pindahStok("T01", "T02", 999));
        assertEquals(50, dao.cariByKode("T01").get().getStok());
        assertEquals(20, dao.cariByKode("T02").get().getStok());
    }
}