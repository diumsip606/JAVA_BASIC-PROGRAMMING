/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDate;
/**
 *
 * @author Gaudium
 *
 * Barang dalam sebuah pemesanan: lama sewa (pekan), harga, tanggal sewa/kembali, dan status sendiri. */
public class OrderItem {
        private final Goods goods;
    private final int rentalWeeks;
    private final long rentPrice;          // harga dikunci saat pesan = tarif/pekan x jumlah pekan
    private final double royaltyPercent;   // royalti pemilik dikunci saat pesan
    private LocalDate rentDate;            // tanggal barang sampai di penyewa
    private LocalDate returnDate;          // dihitung otomatis = rentDate + lama sewa
    private StatusMaster status;

    public OrderItem(Goods goods, int rentalWeeks, MembershipLevel renterLevel, StatusMaster status) {
        // [AUDIT-4] Validasi: lama sewa harus positif
        if (rentalWeeks <= 0) throw new IllegalArgumentException("Lama sewa harus > 0 pekan");
        ItemPrice p = goods.getPrice(renterLevel);          // harga sesuai level penyewa
        this.goods = goods;
        this.rentalWeeks = rentalWeeks;
        this.rentPrice = p.getWeeklyPrice() * rentalWeeks;
        this.royaltyPercent = p.getRoyaltyPercent();
        this.status = status;
    }

    /** Tanggal sewa berbeda per barang; tanggal kembali ikut dihitung. */
    public void setRentDate(LocalDate d) {
        this.rentDate = d;
        this.returnDate = d.plusWeeks(rentalWeeks);
    }
    public long royaltyAmount() { return (long) (rentPrice * royaltyPercent / 100.0); }
    public boolean isCanceled() { return status.getName().equals("Batal"); }

    public Goods getGoods() { return goods; }
    public int getRentalWeeks() { return rentalWeeks; }
    public long getRentPrice() { return rentPrice; }
    public LocalDate getRentDate() { return rentDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public StatusMaster getStatus() { return status; }
    public void setStatus(StatusMaster s) { this.status = s; }
}
