/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Gaudium
 */
import java.math.BigDecimal;

public class Barang {
    // Semua field private (enkapsulasi), diakses lewat getter/setter
    private String kode;
    private String nama;
    private String kategori;
    private BigDecimal hargaBeli;
    private BigDecimal hargaJual;
    private int stok;

    public Barang(String kode, String nama, String kategori,
                  BigDecimal hargaBeli, BigDecimal hargaJual, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
    }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public BigDecimal getHargaBeli() { return hargaBeli; }
    public void setHargaBeli(BigDecimal hargaBeli) { this.hargaBeli = hargaBeli; }
    public BigDecimal getHargaJual() { return hargaJual; }
    public void setHargaJual(BigDecimal hargaJual) { this.hargaJual = hargaJual; }
    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    @Override
    public String toString() {
        return kode + " | " + nama + " | " + kategori + " | beli=" + hargaBeli
                + " | jual=" + hargaJual + " | stok=" + stok;
    }
}
