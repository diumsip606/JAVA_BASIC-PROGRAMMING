/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDate;
import java.util.List;
/**
 *
 * @author Gaudium
 *
 * Pengiriman ke penyewa. Ambil di gudang gratis, diantar ke alamat Rp20.000. */
public class Shipment extends Delivery {
    private static final long ADDRESS_FEE = 20_000;

    public Shipment(Order order, List<OrderItem> items, DeliveryMethod method, LocalDate date) {
        super("SHP", order, items, method, date);   // awalan resi SHP
    }
    @Override public long calculateCost() { return getMethod() == DeliveryMethod.ADDRESS ? ADDRESS_FEE : 0; }
    @Override public String getType() { return "Pengiriman"; }
}