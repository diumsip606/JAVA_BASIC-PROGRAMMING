package com.praktikum.pertanian;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PendapatanHarianTest {

    private PendapatanHarian hari;

    @BeforeEach
    void setUp() {
        hari = new PendapatanHarian();   // objek baru untuk setiap test, jadi test tidak saling memengaruhi
    }

    // ---------- Kasus normal ----------

    @Test
    void satuPenjualanSamaDenganTotalnya() {
        hari.tambah(new Penjualan(10, 2_000));
        assertEquals(20_000, hari.totalPendapatan());
    }

    @Test
    void beberapaPenjualanDijumlahkan() {
        hari.tambah(new Penjualan(10, 2_000));   // 20.000
        hari.tambah(new Penjualan(5, 2_200));    // 11.000
        hari.tambah(new Penjualan(30, 1_900));   // 57.000
        assertEquals(88_000, hari.totalPendapatan());
    }

    @Test
    void hargaBerbedaAntarTransaksiTetapBenar() {
        hari.tambah(new Penjualan(1, 2_000));
        hari.tambah(new Penjualan(1, 2_500));
        assertEquals(4_500, hari.totalPendapatan());
    }

    // ---------- Kasus batas (boundary) ----------

    @Test
    void belumAdaPenjualanPendapatanNol() {        // batas: daftar kosong
        assertEquals(0, hari.totalPendapatan());
    }

    // ---------- Exception ----------

    @Test
    void tambahNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> hari.tambah(null));
    }

    @Test
    void tambahNullGagalTidakMengubahTotal() {
        hari.tambah(new Penjualan(10, 2_000));
        assertThrows(IllegalArgumentException.class, () -> hari.tambah(null));
        assertEquals(20_000, hari.totalPendapatan());   // state tidak rusak setelah gagal
    }
}
