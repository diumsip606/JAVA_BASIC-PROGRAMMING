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
 * Review atas barang. Aturan "hanya penyewa" ditegakkan di ToysRentSystem.addReview. */
public class Review {
    private final Member member;
    private final Goods goods;
    private final String description;
    private final LocalDate date;

    public Review(Member member, Goods goods, String description, LocalDate date) {
        this.member = member;
        this.goods = goods;
        this.description = description;
        this.date = date;
    }
    @Override public String toString() {
        return date + " | " + member.getFullName() + " -> barang #" + goods.getId() + ": " + description;
    }
}