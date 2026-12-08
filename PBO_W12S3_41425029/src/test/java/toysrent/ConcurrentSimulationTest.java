/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package toysrent;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author Gaudium
 */
/** Tes multithreading: memeriksa tidak ada race condition pada reservasi, id, dan chat. */
public class ConcurrentSimulationTest {
    private ToysRentSystem sys;
    private Admin admin;
    private Member owner, renter;
    private Address home;
    private Item item;
    private MembershipLevel bronze, silver, gold;

    @BeforeEach
    void setUp() {
        sys = new ToysRentSystem();
        bronze = new MembershipLevel("Bronze", 0, "Level awal");
        silver = new MembershipLevel("Silver", 50, "Tarif lebih murah");
        gold = new MembershipLevel("Gold", 150, "Tarif termurah");
        sys.addLevel(bronze); sys.addLevel(silver); sys.addLevel(gold);
        admin = new Admin("Andi Admin", "andi@toysrent.id", LocalDate.of(1990, 1, 5),
                "1271010501900001", "0811111111", "Medan");
        owner = sys.registerMember("Budi Pemilik", "budi@mail.com", LocalDate.of(1988, 3, 10),
                "1271011003880002", "0822222222", "Medan");
        renter = sys.registerMember("Sari Penyewa", "sari@mail.com", LocalDate.of(1995, 7, 21),
                "1271012107950003", "0833333333", "Medan");
        home = new Address("Rumah", "Jl. Sudirman", "5", "Medan", "20112");
        renter.addAddress(home);
        item = new Item("Sepeda Plastik", "Plastik", 2, 5, "Sepeda roda tiga", new Category("Motorik Kasar", null));
        sys.addItem(item);
    }

    private Goods newGoods() {
        Goods g = new Goods("Merah", 6, "Baik", "http://img/x.jpg", item, owner);
        g.setPrice(bronze, 5, 20_000); g.setPrice(silver, 10, 15_000); g.setPrice(gold, 15, 10_000);
        return g;
    }

    @Test
    void onlyOneReservationSucceedsWhenGoodsAreContended() throws InterruptedException {
        Goods g = newGoods();
        sys.addGoods(g);
        List<OrderItem> contenders = new ArrayList<>();
        for (int i = 0; i < 20; i++) {                       // 20 pemesanan untuk barang yang sama
            Order o = sys.createOrder(renter, home);
            contenders.add(sys.addOrderItem(o, g, 1));
        }
        int success = ConcurrentSimulation.reserveConcurrently(sys, contenders);
        assertEquals(1, success);                            // aturan: satu barang hanya untuk satu pemesanan
        assertFalse(g.isAvailable());
    }

    @Test
    void goodsIdsAreUniqueEvenWhenCreatedConcurrently() throws InterruptedException {
        int count = 50;
        Set<Integer> ids = Collections.synchronizedSet(new HashSet<>());
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        for (int i = 0; i < count; i++) {
            pool.submit(() -> {
                try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                ids.add(newGoods().getId());
            });
        }
        start.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(count, ids.size());                     // tidak boleh ada id kembar
    }

    @Test
    void chatsAreNotLostWhenSentConcurrently() throws InterruptedException {
        int count = 200;
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        for (int i = 0; i < count; i++) {
            final int n = i;
            pool.submit(() -> {
                try { start.await(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                sys.sendChat(renter, admin, "pesan " + n);
            });
        }
        start.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(count, sys.chatHistory(admin).size());  // semua pesan harus tercatat
    }
}