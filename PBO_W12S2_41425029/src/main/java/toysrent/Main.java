/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Gaudium
 *
 * Simulasi fungsionalitas ToysRent + uji audit kode AI. */
public class Main {
    public static void main(String[] args) {
        System.out.println("===== [AUDIT-1] Pemetaan requirement: lihat README.md =====");
        System.out.println("===== [AUDIT-2] Review statis: lihat komentar [AUDIT-n] di kode =====\n");

        // Master data: level keanggotaan
        ToysRentSystem sys = new ToysRentSystem();
        MembershipLevel bronze = new MembershipLevel("Bronze", 0, "Level awal");
        MembershipLevel silver = new MembershipLevel("Silver", 50, "Tarif lebih murah");
        MembershipLevel gold = new MembershipLevel("Gold", 150, "Tarif termurah");
        sys.addLevel(gold); sys.addLevel(bronze); sys.addLevel(silver); // sengaja acak; sistem mengurutkan

        // Pengguna 
        Admin admin = new Admin("Andi Admin", "andi@toysrent.id", LocalDate.of(1990, 1, 5),
                "1271010501900001", "0811111111", "Medan");
        sys.addUser(admin);
        Member budi = sys.registerMember("Budi Pemilik", "budi@mail.com", LocalDate.of(1988, 3, 10),
                "1271011003880002", "0822222222", "Jl. Merdeka 1, Medan");
        Member sari = sys.registerMember("Sari Penyewa", "sari@mail.com", LocalDate.of(1995, 7, 21),
                "1271012107950003", "0833333333", "Jl. Sudirman 5, Medan");
        Address rumahSari = new Address("Rumah", "Jl. Sudirman", "5", "Medan", "20112");
        Address kantorSari = new Address("Kantor", "Jl. Gatot Subroto", "88", "Medan", "20122");
        sari.addAddress(rumahSari); sari.addAddress(kantorSari);

        // Kategori hirarkis 
        Category kasar = new Category("Motorik Kasar", null);          // level 1
        Category rumahan = new Category("Rumah-Rumahan", kasar);       // level 2
        Category rumahKayu = new Category("Rumah Kayu", rumahan);      // level 3
        Category gendonganCat = new Category("Gendongan", null);       // level 1
        for (Category c : new Category[]{kasar, rumahan, rumahKayu, gendonganCat}) sys.addCategory(c);

        // Item dan barang 
        Item sepeda = new Item("Sepeda Plastik", "Plastik", 2, 5, "Sepeda roda tiga", kasar);
        Item gendongan = new Item("Gendongan Bayi", "Katun", 0, 2, "Gendongan ergonomis", gendonganCat);
        Item rumahItem = new Item("Rumah Kayu Mini", "Kayu", 3, 7, "Rumah mainan kayu", rumahKayu);
        sys.addItem(sepeda); sys.addItem(gendongan); sys.addItem(rumahItem);

        Goods g1 = new Goods("Merah", 6, "Baik", "http://img/sepeda1.jpg", sepeda, budi);
        Goods g2 = new Goods("Abu-abu", 12, "Cukup baik", "http://img/gendong1.jpg", gendongan, budi);
        Goods g3 = new Goods("Cokelat", 3, "Sangat baik", "http://img/rumah1.jpg", rumahItem, budi);

        // Royalti (%) dan tarif per pekan untuk tiap level
        g1.setPrice(bronze, 5, 20_000); g1.setPrice(silver, 10, 15_000); g1.setPrice(gold, 15, 10_000);
        g2.setPrice(bronze, 5, 30_000); g2.setPrice(silver, 10, 25_000); g2.setPrice(gold, 15, 20_000);
        g3.setPrice(bronze, 5, 25_000); g3.setPrice(silver, 10, 20_000); g3.setPrice(gold, 15, 15_000);
        sys.addGoods(g1); sys.addGoods(g2); sys.addGoods(g3);   // pemilik dapat poin deposito

        // Simulasi 
        System.out.println("===== SIMULASI =====");
        // Pesanan 1: g1 selama 4 pekan dan g2 selama 8 pekan (lama sewa berbeda)
        Order o1 = sys.createOrder(sari, rumahSari);
        OrderItem o1g1 = sys.addOrderItem(o1, g1, 4);
        OrderItem o1g2 = sys.addOrderItem(o1, g2, 8);
        sys.confirmOrder(o1, admin);
        sys.payOrder(o1);
        Shipment s1 = sys.ship(o1, List.of(o1g1, o1g2), DeliveryMethod.ADDRESS, LocalDate.of(2026, 11, 1));
        sys.confirmArrival(s1, LocalDate.of(2026, 11, 2));
        System.out.println(o1.describe());
        System.out.println("  " + s1.describe());

        // Pesanan 2: g1 (masih disewa pesanan 1) dan g3 -> pengiriman bertahap
        Order o2 = sys.createOrder(sari, kantorSari);
        OrderItem o2g1 = sys.addOrderItem(o2, g1, 2);
        OrderItem o2g3 = sys.addOrderItem(o2, g3, 3);
        List<OrderItem> pending = sys.confirmOrder(o2, admin);   // g1 belum tersedia -> chat ke anggota
        System.out.println("\nBarang belum tersedia di " + o2.getId() + ": " + pending.size() + " -> chat admin terkirim");
        for (ChatMessage c : sys.chatHistory(sari)) System.out.println("  " + c);
        sys.payOrder(o2);
        Shipment s2 = sys.ship(o2, List.of(o2g3), DeliveryMethod.ADDRESS, LocalDate.of(2026, 11, 10)); // tahap 1
        sys.confirmArrival(s2, LocalDate.of(2026, 11, 11));

        // g1 dari pesanan 1 dikembalikan tepat pada tanggal kembali -> g1 tersedia untuk pesanan 2
        ReturnDelivery r1 = sys.returnItems(o1, List.of(o1g1), DeliveryMethod.ADDRESS, o1g1.getReturnDate());
        boolean reserved = sys.tryReserve(o2g1);
        Shipment s3 = sys.ship(o2, List.of(o2g1), DeliveryMethod.WAREHOUSE, o1g1.getReturnDate()); // tahap 2
        sys.confirmArrival(s3, o1g1.getReturnDate());

        // Review oleh penyewa
        System.out.println("\nReview: " + sys.addReview(sari, g1, "Sepeda kokoh dan bersih", LocalDate.of(2026, 12, 1)));

        // Pengembalian sisa barang (masing-masing pada tanggal kembali)
        sys.returnItems(o1, List.of(o1g2), DeliveryMethod.WAREHOUSE, o1g2.getReturnDate());
        sys.returnItems(o2, List.of(o2g3), DeliveryMethod.WAREHOUSE, o2g3.getReturnDate());
        sys.returnItems(o2, List.of(o2g1), DeliveryMethod.WAREHOUSE, o2g1.getReturnDate());

        // Polymorphism: satu list bertipe Describable berisi objek berbeda 
        System.out.println("\n===== POLYMORPHISM (Describable) =====");
        List<Describable> all = new ArrayList<>();
        all.add(admin); all.add(budi); all.add(sari); all.add(sepeda); all.add(g1);
        all.add(o1); all.add(s1); all.add(r1);
        for (Describable d : all) System.out.println("  " + d.describe());

        //[AUDIT-3] Uji dinamis dan kasus tepi (Sesi 2)
        System.out.println("\n===== [AUDIT-3] Uji dinamis & kasus tepi =====");
        AuditChecker audit = new AuditChecker();
        audit.check("Harga sewa Order1 = 80.000 + 240.000 = 320.000", o1.rentTotal() == 320_000);
        audit.check("Ongkos Order1 = antar 20.000 + jemput 25.000 + gudang 0 = 45.000", o1.shippingTotal() == 45_000);
        audit.check("Order2 terbagi 2 pengiriman bertahap",
                o2.getDeliveries().stream().filter(d -> d instanceof Shipment).count() == 2);
        audit.check("Tanggal kembali g1 = tanggal sewa + 4 pekan (2026-11-30)",
                o1g1.getReturnDate().equals(LocalDate.of(2026, 11, 30)));
        audit.check("Barang g1 tersedia kembali sesudah semua pengembalian", g1.isAvailable());
        // Poin Sari: (4+8+3+2) pekan x 5 = 85 poin, lebih dari 50 (Silver) tetapi kurang dari 150 (Gold)
        audit.check("Sari naik level ke Silver (poin 85 >= 50)", sari.getLevel() == silver);
        audit.check("Status pesanan 1 = Sudah Dikembalikan", o1.getStatus().getName().equals("Sudah Dikembalikan"));
        audit.check("Royalti pemilik o1g1 = 5% x 80.000 = 4.000", o1g1.royaltyAmount() == 4_000);
        audit.check("Barang pending berhasil dicadangkan setelah tersedia", reserved);
        audit.expectError("Lama sewa 0 pekan", () -> new OrderItem(g1, 0, bronze, null));
        audit.expectError("Menyewa barang milik sendiri", () -> {
            Order tmp = sys.createOrder(budi, addSampleAddress(budi));
            sys.addOrderItem(tmp, g1, 1);
        });
        audit.expectError("Item dengan nama duplikat", () ->
            sys.addItem(new Item("sepeda plastik", "Besi", 1, 2, "dup", kasar)));
        audit.expectError("Review oleh non-penyewa (Budi)", () ->
            sys.addReview(budi, g1, "Saya tidak pernah menyewa", LocalDate.now()));
        audit.expectError("Nama alamat duplikat", () ->
            sari.addAddress(new Address("rumah", "Jl. Lain", "1", "Medan", "20000")));
        audit.expectError("Pengiriman memuat barang dari pesanan lain", () ->
            new Shipment(o1, List.of(o2g3), DeliveryMethod.WAREHOUSE, LocalDate.now()));
        audit.expectError("Alamat bukan milik anggota", () ->
            sys.createOrder(sari, new Address("X", "Y", "1", "Z", "0")));
        audit.check("No. KTP tidak tercetak penuh", !sari.describe().contains("1271012107950003"));

        
        // SESI 3
        // ---------- 1) Exception handling: tangkap exception khusus, program tetap berjalan ----------
        System.out.println("\n===== SESI 3: EXCEPTION HANDLING =====");
        try {
            sys.cancelItem(o1, o1g1);   // barang ini sudah dikembalikan -> harus ditolak
        } catch (BusinessRuleException e) {
            System.out.println("  Aturan bisnis dilanggar: " + e.getMessage());
        }
        try {
            sys.changeMinPoints(silver, -5);   // poin negatif -> data tidak valid
        } catch (InvalidDataException e) {
            System.out.println("  Data tidak valid: " + e.getMessage());
        }

        // Chat dari anggota ke admin (sebelumnya hanya admin ke anggota yang ditampilkan)
        sys.sendChat(sari, admin, "Saya mau menunggu barang #1, terima kasih.");
        System.out.println("  Riwayat chat Sari:");
        for (ChatMessage c : sys.chatHistory(sari)) System.out.println("    " + c);

        // 2) I/O Stream: simpan dan muat file 
        System.out.println("\n===== SESI 3: I/O STREAM =====");
        Path folder = Path.of("data");
        boolean levelsRestored = false;
        try {
            Files.createDirectories(folder);
            Path levelFile = folder.resolve("level.csv");
            DataStorage.saveLevels(sys.getLevels(), levelFile);                    // tulis
            List<MembershipLevel> loaded = DataStorage.loadLevels(levelFile);      // baca kembali
            for (MembershipLevel l : loaded)
                System.out.println("  Dimuat: " + l.getName() + " | minimum poin " + l.getMinPoints());
            // data yang dibaca harus sama dengan yang disimpan (Gold = urutan terakhir, 150 poin)
            levelsRestored = loaded.size() == 3 && loaded.get(2).getName().equals("Gold")
                    && loaded.get(2).getMinPoints() == 150;
            DataStorage.saveChatHistory(sys.chatHistory(sari), folder.resolve("chat_sari.txt"));
            DataStorage.saveReport(List.of(o1, o2), folder.resolve("laporan_pemesanan.txt"));
            System.out.println("  File tersimpan di folder: " + folder.toAbsolutePath());
        } catch (IOException | StorageException e) {
            System.out.println("  Gagal memproses file: " + e.getMessage());
        }
        audit.check("Level disimpan lalu dimuat kembali dengan data sama", levelsRestored);

        boolean missingFileRejected = false;
        try {
            DataStorage.loadLevels(folder.resolve("tidak_ada.csv"));   // file memang tidak ada
        } catch (StorageException e) {
            missingFileRejected = true;
            System.out.println("  File tidak ada -> " + e.getMessage());
        }
        audit.check("Memuat file yang tidak ada -> StorageException", missingFileRejected);

        // 3) Multithreading: lima pemesanan berebut satu barang 
        System.out.println("\n===== SESI 3: MULTITHREADING =====");
        Goods g4 = new Goods("Biru", 2, "Baik", "http://img/sepeda2.jpg", sepeda, budi);
        g4.setPrice(bronze, 5, 20_000); g4.setPrice(silver, 10, 15_000); g4.setPrice(gold, 15, 10_000);
        sys.addGoods(g4);
        List<OrderItem> contenders = new ArrayList<>();
        for (int i = 0; i < 5; i++) {                                // 5 pemesanan untuk barang yang sama
            Order or = sys.createOrder(sari, rumahSari);
            contenders.add(sys.addOrderItem(or, g4, 1));
        }
        int success = 0;
        try {
            success = ConcurrentSimulation.reserveConcurrently(sys, contenders);   // 5 thread berjalan bersamaan
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();                      // pulihkan status interrupt
            System.out.println("  Simulasi diinterupsi");
        }
        System.out.println("  Jumlah yang berhasil mencadangkan: " + success + " dari " + contenders.size());
        audit.check("Dari 5 thread yang berebut satu barang, tepat 1 yang berhasil", success == 1);

        System.out.println("\n===== [AUDIT-4/5] Temuan, perbaikan, verifikasi ulang =====");
        audit.summary();
        System.out.println("  Detail temuan & perbaikan: lihat README.md (Tahap 2, 4, dan 5).");
    }

    /** Helper: menambah satu alamat ke anggota (dipakai pada uji menyewa barang sendiri). */
    private static Address addSampleAddress(Member m) {
        Address a = new Address("Rumah", "Jl. Merdeka", "1", "Medan", "20111");
        m.addAddress(a);
        return a;
    }
}
