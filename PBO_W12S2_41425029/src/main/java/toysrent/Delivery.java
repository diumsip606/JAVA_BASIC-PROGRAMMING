/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
/**
 *
 * @author Gaudium
 *
 * Abstract class pengiriman/pengembalian. Satu Delivery hanya milik SATU Order. */
public abstract class Delivery implements Describable {
    private static final AtomicInteger sequence = new AtomicInteger(0);   // [AUDIT-5] aman untuk banyak thread
    
    private final String trackingNumber;       // nomor resi unik
    private final DeliveryMethod method;
    private final LocalDate date;
    private final Order order;
    private final List<OrderItem> items;

    protected Delivery(String prefix, Order order, List<OrderItem> items,
                       DeliveryMethod method, LocalDate date) {
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("Pengiriman harus memuat minimal satu barang");
        // [AUDIT-4] Temuan: awalnya tidak ada validasi, barang dari pesanan lain bisa ikut terkirim.
        for (OrderItem oi : items) {
            if (!order.getItems().contains(oi))
                throw new IllegalArgumentException("Barang bukan bagian dari pemesanan " + order.getId());
        }
        this.order = order;
        this.items = new ArrayList<>(items);   // salinan defensif
        this.method = method;
        this.date = date;
        this.trackingNumber = prefix + "-" + String.format("%04d", sequence.incrementAndGet());
    }

    /** Ongkos dihitung berbeda oleh tiap subclass. (Polymorphism) */
    public abstract long calculateCost();
    public abstract String getType();

    public String getTrackingNumber() { return trackingNumber; }
    public DeliveryMethod getMethod() { return method; }
    public LocalDate getDate() { return date; }
    public Order getOrder() { return order; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }

    @Override
    public String describe() {
        return getType() + " " + trackingNumber + " | " + method.getLabel() + " | " + date
                + " | pesanan " + order.getId() + " | " + items.size() + " barang | ongkos "
                + ToysRentSystem.rp(calculateCost());
    }
}
