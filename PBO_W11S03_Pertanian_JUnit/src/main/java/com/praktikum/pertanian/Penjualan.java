package com.praktikum.pertanian;

/**
 * Satu transaksi penjualan telur.
 * Telur dihitung per butir, uang dalam rupiah bulat.
 */
public class Penjualan {

    // Atribut private: nilainya hanya bisa diisi lewat constructor (sudah divalidasi)
    private final int jumlahButir;      // banyak telur yang terjual (butir)
    private final long hargaPerButir;   // harga satu butir (rupiah)

    public Penjualan(int jumlahButir, long hargaPerButir) {
        // Aturan 1: jumlah harus lebih dari 0 (0 dan negatif ditolak)
        if (jumlahButir <= 0) {
            throw new IllegalArgumentException("Jumlah butir harus lebih dari 0");
        }
        // Aturan 2: harga boleh 0 (promo/gratis) tetapi tidak boleh negatif
        if (hargaPerButir < 0) {
            throw new IllegalArgumentException("Harga per butir tidak boleh negatif");
        }
        this.jumlahButir = jumlahButir;
        this.hargaPerButir = hargaPerButir;
    }

    /** Total transaksi = jumlah butir x harga per butir. */
    public long total() {
        // (long) agar perkalian memakai long dan tidak meluap di batas int
        return (long) jumlahButir * hargaPerButir;
    }
}
