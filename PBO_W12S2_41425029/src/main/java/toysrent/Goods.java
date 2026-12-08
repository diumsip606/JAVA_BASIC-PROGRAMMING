/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author Gaudium
 *
 * Barang = satu unit fisik dari sebuah item. Id otomatis berdasarkan urutan diterima. */
public class Goods implements Describable {
    private static final AtomicInteger sequence = new AtomicInteger(0);   // [AUDIT-5] aman untuk banyak thread

    private final int id;
    private final String color;
    private final int usageMonths;         // lama penggunaan (bulan)
    private final String condition;
    private final String photoUrl;
    private final Item item;
    private final Member owner;
    private boolean available = true;
    private final Map<MembershipLevel, ItemPrice> prices = new LinkedHashMap<>(); // harga per level

    public Goods(String color, int usageMonths, String condition, String photoUrl,
                 Item item, Member owner) {
        this.id = sequence.incrementAndGet();
        this.color = color;
        this.usageMonths = usageMonths;
        this.condition = condition;
        this.photoUrl = photoUrl;
        this.item = item;
        this.owner = owner;
        item.registerGoods(this);          // hubungkan barang ke itemnya
    }

    /** Tetapkan royalti dan harga sewa untuk satu level keanggotaan. */
    public void setPrice(MembershipLevel level, double royaltyPercent, long weeklyPrice) {
        prices.put(level, new ItemPrice(royaltyPercent, weeklyPrice));
    }
    public ItemPrice getPrice(MembershipLevel level) {
        ItemPrice p = prices.get(level);
        if (p == null) throw new IllegalStateException("Harga level " + level + " belum diatur untuk barang #" + id);
        return p;
    }

    public int getId() { return id; }
    public Item getItem() { return item; }
    public Member getOwner() { return owner; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean a) { this.available = a; }

    @Override
    public String describe() {
        return "Barang #" + id + " " + item.getName() + " (" + color + ", " + condition
                + ", pakai " + usageMonths + " bln, pemilik " + owner.getFullName()
                + ", " + (available ? "tersedia" : "tidak tersedia") + ")";
    }
}
