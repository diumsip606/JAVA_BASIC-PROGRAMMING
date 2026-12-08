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
 * Pengembalian dari penyewa. Ke gudang gratis, dijemput di alamat Rp25.000. */
public class ReturnDelivery extends Delivery {
    private static final long PICKUP_FEE = 25_000;

    public ReturnDelivery(Order order, List<OrderItem> items, DeliveryMethod method, LocalDate date) {
        super("RET", order, items, method, date);   // awalan resi RET
    }
    @Override public long calculateCost() { return getMethod() == DeliveryMethod.ADDRESS ? PICKUP_FEE : 0; }
    @Override public String getType() { return "Pengembalian"; }
}
