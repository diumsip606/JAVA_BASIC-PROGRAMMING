/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author Gaudium
 *
 * Pemesanan: id otomatis, waktu pesan, status, daftar barang, dan daftar pengiriman/pengembalian. */
public class Order implements Describable {
    private static final AtomicInteger sequence = new AtomicInteger(0);   // [AUDIT-5] aman untuk banyak thread
    
    private final String id;
    private final LocalDateTime orderTime;
    private final Member member;
    private final Address deliveryAddress;
    private StatusMaster status;
    private boolean paid = false;
    private final List<OrderItem> items = new ArrayList<>();
    private final List<Delivery> deliveries = new ArrayList<>();

    public Order(Member member, Address deliveryAddress, StatusMaster initialStatus) {
        // Alamat tujuan harus salah satu alamat milik anggota yang memesan
        if (!member.hasAddress(deliveryAddress))
            throw new IllegalArgumentException("Alamat bukan milik anggota ini");
        this.id = String.format("ORD-%03d", sequence.incrementAndGet());
        this.orderTime = LocalDateTime.now();
        this.member = member;
        this.deliveryAddress = deliveryAddress;
        this.status = initialStatus;
    }

    void addItem(OrderItem oi) { items.add(oi); }       // hanya dipanggil ToysRentSystem
    void addDelivery(Delivery d) { deliveries.add(d); }

    public int getQuantity() { return items.size(); }

    /** Nominal sewa = jumlah harga sewa setiap barang (barang batal tidak dihitung). */
    public long rentTotal() {
        long t = 0;
        for (OrderItem oi : items) if (!oi.isCanceled()) t += oi.getRentPrice();
        return t;
    }

    /**
     * Nominal ongkos = jumlah ongkos semua pengiriman dan pengembalian.
     * Polymorphism: calculateCost() dijalankan sesuai tipe asli (Shipment / ReturnDelivery).
     */
    public long shippingTotal() {
        long t = 0;
        for (Delivery d : deliveries) t += d.calculateCost();
        return t;
    }

    public String getId() { return id; }
    public LocalDateTime getOrderTime() { return orderTime; }
    public Member getMember() { return member; }
    public Address getDeliveryAddress() { return deliveryAddress; }
    public StatusMaster getStatus() { return status; }
    public void setStatus(StatusMaster s) { this.status = s; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean p) { this.paid = p; }
    public List<OrderItem> getItems() { return Collections.unmodifiableList(items); }
    public List<Delivery> getDeliveries() { return Collections.unmodifiableList(deliveries); }

    @Override
    public String describe() {
        return id + " | " + member.getFullName() + " | status: " + status + " | qty " + getQuantity()
                + " | sewa " + ToysRentSystem.rp(rentTotal())
                + " | ongkos " + ToysRentSystem.rp(shippingTotal());
    }
}