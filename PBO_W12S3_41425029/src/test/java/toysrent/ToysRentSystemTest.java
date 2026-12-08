/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package toysrent;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Gaudium
 */
public class ToysRentSystemTest {
    
    private ToysRentSystem sys;
    private MembershipLevel bronze, silver, gold;
    private Admin admin;
    private Member owner, renter;
    private Address home;
    private Goods goods;

    // Data awal dibuat ulang sebelum setiap test supaya test saling independen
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

        Category cat = new Category("Motorik Kasar", null);
        Item item = new Item("Sepeda Plastik", "Plastik", 2, 5, "Sepeda roda tiga", cat);
        sys.addItem(item);
        goods = new Goods("Merah", 6, "Baik", "http://img/sepeda.jpg", item, owner);
        goods.setPrice(bronze, 5, 20_000);
        goods.setPrice(silver, 10, 15_000);
        goods.setPrice(gold, 15, 10_000);
        sys.addGoods(goods);
    }

    // Helper: alur sampai barang berstatus Dalam Masa Sewa
    private OrderItem rentedItem(Order o) {
        OrderItem oi = sys.addOrderItem(o, goods, 4);
        sys.confirmOrder(o, admin);
        sys.payOrder(o);
        Shipment s = sys.ship(o, List.of(oi), DeliveryMethod.WAREHOUSE, LocalDate.of(2026, 11, 1));
        sys.confirmArrival(s, LocalDate.of(2026, 11, 2));
        return oi;
    }

    // Test yang diharapkan langsung hijau 

    @Test
    void hargaSewaMengikutiTarifLevelBronze() {
        Order o = sys.createOrder(renter, home);
        OrderItem oi = sys.addOrderItem(o, goods, 4);
        assertEquals(80_000L, oi.getRentPrice());   // 4 pekan x Rp20.000
    }

    @Test
    void royaltiPemilikLimaPersenDariHargaSewa() {
        Order o = sys.createOrder(renter, home);
        OrderItem oi = sys.addOrderItem(o, goods, 4);
        assertEquals(4_000L, oi.royaltyAmount());   // 5% x 80.000
    }

    @Test
    void tanggalKembaliSamaDenganTanggalSewaTambahLamaSewa() {
        Order o = sys.createOrder(renter, home);
        OrderItem oi = sys.addOrderItem(o, goods, 4);
        oi.setRentDate(LocalDate.of(2026, 11, 2));
        assertEquals(LocalDate.of(2026, 11, 30), oi.getReturnDate());
    }

    @Test
    void ongkosBedaSesuaiJenisDanMetode() {
        Order o = sys.createOrder(renter, home);
        OrderItem oi = sys.addOrderItem(o, goods, 4);
        LocalDate d = LocalDate.of(2026, 11, 1);
        Delivery antar = new Shipment(o, List.of(oi), DeliveryMethod.ADDRESS, d);
        Delivery ambil = new Shipment(o, List.of(oi), DeliveryMethod.WAREHOUSE, d);
        Delivery jemput = new ReturnDelivery(o, List.of(oi), DeliveryMethod.ADDRESS, d);
        assertEquals(20_000L, antar.calculateCost());   // polymorphism lewat tipe Delivery
        assertEquals(0L, ambil.calculateCost());
        assertEquals(25_000L, jemput.calculateCost());
        assertNotEquals(antar.getTrackingNumber(), ambil.getTrackingNumber()); // resi unik
    }

    @Test
    void pengirimanDenganBarangPesananLainDitolak() {
        Order o1 = sys.createOrder(renter, home);
        Order o2 = sys.createOrder(renter, home);
        OrderItem milikO2 = sys.addOrderItem(o2, goods, 1);
        assertThrows(IllegalArgumentException.class, () ->
                new Shipment(o1, List.of(milikO2), DeliveryMethod.WAREHOUSE, LocalDate.now()));
    }

    @Test
    void levelNaikKeSilverSetelahPoinCukup() {
        renter.addPoints(60, List.of(bronze, silver, gold));
        assertSame(silver, renter.getLevel());          // 60 >= 50 tetapi < 150
    }

    @Test
    void menitipkanBarangMenambahPoinPemilik() {
        assertTrue(owner.getPoints() > 0);
    }

    @Test
    void lamaSewaNolDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(goods, 0, bronze, null));
    }

    @Test
    void menyewaBarangMilikSendiriDitolak() {
        Address a = new Address("Rumah", "Jl. Merdeka", "1", "Medan", "20111");
        owner.addAddress(a);
        Order o = sys.createOrder(owner, a);
        assertThrows(IllegalArgumentException.class, () -> sys.addOrderItem(o, goods, 1));
    }

    @Test
    void namaItemDuplikatDitolak() {
        Category cat = new Category("Lain", null);
        assertThrows(IllegalArgumentException.class, () ->
                sys.addItem(new Item("sepeda plastik", "Besi", 1, 2, "dup", cat)));
    }

    @Test
    void reviewOlehNonPenyewaDitolak() {
        assertThrows(IllegalStateException.class, () ->
                sys.addReview(renter, goods, "Belum pernah menyewa", LocalDate.now()));
    }

    @Test
    void nomorKtpTidakTercetakPenuh() {
        assertFalse(renter.describe().contains("1271012107950003"));
    }

    @Test
    void membatalkanBarangYangSudahDicadangkanMelepasBarang() {
        Order o = sys.createOrder(renter, home);
        OrderItem oi = sys.addOrderItem(o, goods, 2);
        sys.confirmOrder(o, admin);                     // barang dicadangkan
        assertFalse(goods.isAvailable());
        sys.cancelItem(o, oi);
        assertTrue(goods.isAvailable());
    }

    // Test yang diperkirakan MERAH sebelum perbaikan 

    @Test
    void barangYangSedangDisewaTidakBolehDibatalkan() {
        Order o = sys.createOrder(renter, home);
        OrderItem oi = rentedItem(o);
        assertThrows(IllegalStateException.class, () -> sys.cancelItem(o, oi));
    }

    @Test
    void barangSamaTidakBolehDuaKaliDalamSatuPesanan() {
        Order o = sys.createOrder(renter, home);
        sys.addOrderItem(o, goods, 2);
        assertThrows(IllegalArgumentException.class, () -> sys.addOrderItem(o, goods, 3));
    }

    @Test
    void pesananTidakBolehDikonfirmasiDuaKali() {
        Order o = sys.createOrder(renter, home);
        sys.addOrderItem(o, goods, 2);
        sys.confirmOrder(o, admin);
        assertThrows(IllegalStateException.class, () -> sys.confirmOrder(o, admin));
    }
    
    // Sesi 3: exception khusus dan perubahan minimum poin 

    @Test
    void cancelRentedItemThrowsBusinessRuleException() {
        Order o = sys.createOrder(renter, home);
        OrderItem oi = rentedItem(o);
        assertThrows(BusinessRuleException.class, () -> sys.cancelItem(o, oi));
    }

    @Test
    void duplicateGoodsThrowsInvalidDataException() {
        Order o = sys.createOrder(renter, home);
        sys.addOrderItem(o, goods, 2);
        assertThrows(InvalidDataException.class, () -> sys.addOrderItem(o, goods, 3));
    }

    @Test
    void changeMinPointsReordersLevels() {
        sys.changeMinPoints(gold, 40);   // Gold 40 sekarang di antara Bronze 0 dan Silver 50
        assertEquals("Gold", sys.getLevels().get(1).getName());
        assertThrows(InvalidDataException.class, () -> sys.changeMinPoints(gold, -1));
    }
}
