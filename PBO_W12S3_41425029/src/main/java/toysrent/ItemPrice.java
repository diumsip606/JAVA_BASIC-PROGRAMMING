/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *
 * Persentase royalti (untuk pemilik) dan tarif sewa per pekan (untuk penyewa) pada satu level. */
public class ItemPrice {
    private final double royaltyPercent;
    private final long weeklyPrice;

    public ItemPrice(double royaltyPercent, long weeklyPrice) {
        if (royaltyPercent < 0 || royaltyPercent > 100 || weeklyPrice < 0)   // validasi input
            throw new IllegalArgumentException("Royalti/tarif tidak valid");
        this.royaltyPercent = royaltyPercent;
        this.weeklyPrice = weeklyPrice;
    }
    public double getRoyaltyPercent() { return royaltyPercent; }
    public long getWeeklyPrice() { return weeklyPrice; }
}