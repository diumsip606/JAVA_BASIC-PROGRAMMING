/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 * @author Gaudium
 *
 * Multithreading: banyak anggota memesan barang yang SAMA pada saat yang sama.
 *  Aturan bisnis: hanya satu pemesanan yang boleh berhasil mencadangkan barang itu. */
public class ConcurrentSimulation {
    private ConcurrentSimulation() { }

    /** Jalankan satu thread per pemesanan, lalu kembalikan jumlah yang berhasil mencadangkan. */
    public static int reserveConcurrently(ToysRentSystem sys, List<OrderItem> contenders)
            throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(contenders.size());
        CountDownLatch startSignal = new CountDownLatch(1);   // semua thread menunggu aba-aba yang sama
        AtomicInteger success = new AtomicInteger();          // penghitung yang aman antar thread
        for (OrderItem oi : contenders) {
            pool.submit(() -> {
                try {
                    startSignal.await();                      // tunggu sampai semua thread siap
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();       // pulihkan status interrupt, lalu berhenti
                    return;
                }
                boolean ok = sys.tryReserve(oi);
                if (ok) success.incrementAndGet();
                System.out.println("  " + Thread.currentThread().getName() + " mencadangkan barang #"
                        + oi.getGoods().getId() + " -> " + (ok ? "BERHASIL" : "gagal"));
            });
        }
        startSignal.countDown();                              // lepaskan semua thread bersamaan
        pool.shutdown();                                      // tidak menerima tugas baru
        if (!pool.awaitTermination(10, TimeUnit.SECONDS)) pool.shutdownNow();   // batas waktu tunggu
        return success.get();
    }
}
