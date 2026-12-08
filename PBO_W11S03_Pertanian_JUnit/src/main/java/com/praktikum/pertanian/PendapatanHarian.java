package com.praktikum.pertanian;

import java.util.ArrayList;
import java.util.List;

/**
 * Rekap pendapatan dalam satu hari: kumpulan transaksi Penjualan.
 */
public class PendapatanHarian {

    // Daftar transaksi hari ini; private supaya tidak bisa diubah langsung dari luar
    private final List<Penjualan> daftar = new ArrayList<>();

    public void tambah(Penjualan p) {
        // Aturan: transaksi null ditolak, dan daftar tidak berubah jika gagal
        if (p == null) {
            throw new IllegalArgumentException("Penjualan tidak boleh null");
        }
        daftar.add(p);
    }

    /** Jumlah total() semua penjualan hari ini. Kosong = 0. */
    public long totalPendapatan() {
        long total = 0;                  // mulai dari 0, jadi daftar kosong menghasilkan 0
        for (Penjualan p : daftar) {
            total += p.total();          // jumlahkan total tiap transaksi
        }
        return total;
    }
}
