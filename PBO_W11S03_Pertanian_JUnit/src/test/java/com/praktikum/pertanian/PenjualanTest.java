package com.praktikum.pertanian;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PenjualanTest {

    private Penjualan standar;

    @BeforeEach
    void setUp() {
        // Dijalankan sebelum SETIAP test: 10 butir x Rp2.000
        standar = new Penjualan(10, 2_000);
    }

    // ---------- Kasus normal ----------

    @Test
    void totalAdalahJumlahDikaliHarga() {
        assertEquals(20_000, standar.total());
    }

    @Test
    void totalUntukTransaksiLain() {
        assertEquals(7_500, new Penjualan(3, 2_500).total());
    }

    // ---------- Kasus batas (boundary) ----------

    @Test
    void jumlahTepatSatuDiterima() {               // batas bawah jumlah yang valid
        assertEquals(2_000, new Penjualan(1, 2_000).total());
    }

    @Test
    void hargaNolDiperbolehkanTotalNol() {         // batas bawah harga yang valid (promo)
        assertEquals(0, new Penjualan(5, 0).total());
    }

    @Test
    void totalBesarTidakMeluapKarenaMemakaiLong() {
        // 2 miliar butir x 2.000 melebihi batas int, harus tetap benar
        assertEquals(4_000_000_000_000L, new Penjualan(2_000_000_000, 2_000).total());
    }

    // ---------- Exception (input tidak valid), banyak nilai sekaligus ----------

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void jumlahNolAtauNegatifDitolak(int jumlah) {
        assertThrows(IllegalArgumentException.class, () -> new Penjualan(jumlah, 2_000));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, -2_000})
    void hargaNegatifDitolak(long harga) {
        assertThrows(IllegalArgumentException.class, () -> new Penjualan(10, harga));
    }
}
