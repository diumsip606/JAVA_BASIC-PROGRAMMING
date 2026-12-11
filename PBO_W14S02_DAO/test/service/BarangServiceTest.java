/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author Gaudium
 */
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import dao.BarangDaoMemori;
import java.math.BigDecimal;
import model.Barang;
import model.BarangSudahAdaException;


public class BarangServiceTest {

    private BarangService service;

    private Barang barang(String kode, int stok) {
        return new Barang(kode, "Barang " + kode, "ATK",
                new BigDecimal("1000"), new BigDecimal("1500"), stok);
    }

    @Before
    public void siapkan() {
        service = new BarangService(new BarangDaoMemori()); // DAO memori, tanpa DB
    }

    @Test
    public void tambahValidBerhasil() {
        service.tambahBarang(barang("B01", 10));
        assertEquals(1, service.daftarBarang().size());
    }

    @Test
    public void tambahKodeDuplikatDitolak() {
        service.tambahBarang(barang("B01", 10));
        assertThrows(BarangSudahAdaException.class, () -> service.tambahBarang(barang("B01", 5)));
    }

    @Test
    public void stokNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.tambahBarang(barang("B01", -1)));
    }

    @Test
    public void hargaNegatifDitolak() {
        Barang b = new Barang("B01", "X", "ATK", new BigDecimal("-1"), new BigDecimal("10"), 1);
        assertThrows(IllegalArgumentException.class, () -> service.tambahBarang(b));
    }

    @Test
    public void namaKosongDitolak() {
        Barang b = new Barang("B01", " ", "ATK", BigDecimal.ONE, BigDecimal.TEN, 1);
        assertThrows(IllegalArgumentException.class, () -> service.tambahBarang(b));
    }

    @Test
    public void cariKataKunciKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> service.cari(" "));
    }

    @Test
    public void pindahStokBerhasil() {
        service.tambahBarang(barang("B01", 10));
        service.tambahBarang(barang("B02", 5));
        service.pindahStok("B01", "B02", 4);
        assertEquals(6, service.daftarBarang().get(0).getStok());
        assertEquals(9, service.daftarBarang().get(1).getStok());
    }

    @Test
    public void pindahStokJumlahNolDitolak() {
        service.tambahBarang(barang("B01", 10));
        service.tambahBarang(barang("B02", 5));
        assertThrows(IllegalArgumentException.class, () -> service.pindahStok("B01", "B02", 0));
    }

    @Test
    public void pindahStokMelebihiStokDitolak() {
        service.tambahBarang(barang("B01", 3));
        service.tambahBarang(barang("B02", 5));
        assertThrows(IllegalArgumentException.class, () -> service.pindahStok("B01", "B02", 4));
    }

    @Test
    public void pindahStokBarangSamaDitolak() {
        service.tambahBarang(barang("B01", 10));
        assertThrows(IllegalArgumentException.class, () -> service.pindahStok("B01", "B01", 1));
    }

    @Test
    public void pindahStokTujuanTidakAdaDitolak() {
        service.tambahBarang(barang("B01", 10));
        assertThrows(IllegalArgumentException.class, () -> service.pindahStok("B01", "ZZZ", 1));
    }

    @Test
    public void hapusBarangTidakAdaMengembalikanFalse() {
        assertFalse(service.hapusBarang("NONE"));
    }
}
