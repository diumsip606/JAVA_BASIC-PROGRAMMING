/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDate;
import java.util.*;
/**
 *
 * @author Gaudium
 *
 * Pusat logika bisnis ToysRent: master data, pemesanan, pengiriman, pengembalian, chat, review. */
public class ToysRentSystem {
    private static final int POINTS_PER_RENTAL_WEEK = 5;       // poin dari menyewa (per pekan)
    private static final int POINTS_PER_DEPOSITED_GOODS = 10;  // poin dari menitipkan barang

    private final List<User> users = new ArrayList<>();
    private final List<MembershipLevel> levels = new ArrayList<>();
    private final List<Category> categories = new ArrayList<>();
    private final Map<String, Item> items = new LinkedHashMap<>(); // kunci: nama item huruf kecil (unik)
    private final List<Goods> goodsList = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private final List<ChatMessage> chats = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();
    private final Map<String, StatusMaster> orderStatuses = new LinkedHashMap<>();
    private final Map<String, StatusMaster> itemStatuses = new LinkedHashMap<>();

    public ToysRentSystem() { initStatusMaster(); }

    /** Format rupiah, mis. Rp20.000 */
    public static String rp(long v) { return String.format(Locale.GERMANY, "Rp%,d", v); }

    // ---------- Master data ----------
    /** Mengisi master data status pemesanan dan status barang pesanan. */
    private void initStatusMaster() {
        String[][] o = {
            {"Sedang Dikonfirmasi", "Admin sedang mengecek ketersediaan barang"},
            {"Menunggu Pembayaran", "Pesanan dikonfirmasi, menunggu pembayaran"},
            {"Sedang Disiapkan", "Pembayaran diterima, barang disiapkan"},
            {"Sedang Dikirim", "Barang dalam perjalanan"},
            {"Dalam Masa Sewa", "Barang sudah di tangan penyewa"},
            {"Sudah Dikembalikan", "Semua barang sudah dikembalikan"},
            {"Batal", "Pesanan dibatalkan"}};
        for (String[] s : o) orderStatuses.put(s[0], new StatusMaster(s[0], s[1]));
        String[][] b = {
            {"Sedang Dikonfirmasi", "Menunggu konfirmasi ketersediaan"},
            {"Sedang Disiapkan", "Barang dicadangkan dan disiapkan"},
            {"Sedang Dikirim", "Barang dalam perjalanan"},
            {"Dalam Masa Sewa", "Barang sedang disewa"},
            {"Sudah Dikembalikan", "Barang sudah kembali ke gudang"},
            {"Batal", "Barang dibatalkan dari pesanan"}};
        for (String[] s : b) itemStatuses.put(s[0], new StatusMaster(s[0], s[1]));
    }
    // Pengambil status berdasarkan nama; salah ketik langsung ketahuan lewat exception
    private StatusMaster os(String n) {
        StatusMaster s = orderStatuses.get(n);
        if (s == null) throw new InvalidDataException("Status pemesanan tidak dikenal: " + n);
        return s;
    }
    private StatusMaster is(String n) {
        StatusMaster s = itemStatuses.get(n);
        if (s == null) throw new InvalidDataException("Status barang tidak dikenal: " + n);
        return s;
    }

    /** [AUDIT-4] Level selalu diurutkan naik berdasarkan minPoints agar penaikan level benar. */
    public void addLevel(MembershipLevel l) {
        levels.add(l);
        levels.sort(Comparator.comparingInt(MembershipLevel::getMinPoints));
    }

    /** [AUDIT-5] Manajemen mengubah minimum poin: validasi, lalu urutkan ulang level. */
    public void changeMinPoints(MembershipLevel level, int newPoints) {
        if (newPoints < 0) throw new InvalidDataException("Minimum poin tidak boleh negatif");
        level.setMinPoints(newPoints);
        levels.sort(Comparator.comparingInt(MembershipLevel::getMinPoints));
    }
    public List<MembershipLevel> getLevels() { return Collections.unmodifiableList(levels); }

    public void addUser(User u) { users.add(u); }

    /** Mendaftarkan anggota baru; level awal = level dengan minimum poin terkecil. */
    public Member registerMember(String name, String email, LocalDate birth, String ktp,
                                 String phone, String address) {
        if (levels.isEmpty()) throw new BusinessRuleException("Level keanggotaan belum diatur");
        Member m = new Member(name, email, birth, ktp, phone, address, levels.get(0));
        users.add(m);
        return m;
    }
    public void addCategory(Category c) { categories.add(c); }

    /** [AUDIT-4] Nama item wajib unik (tanpa membedakan huruf besar/kecil). */
    public void addItem(Item it) {
        String key = it.getName().toLowerCase();
        if (items.containsKey(key))
            throw new InvalidDataException("Nama item sudah ada: " + it.getName());
        items.put(key, it);
    }

    /** Menitipkan barang: pemilik mendapat poin deposito. */
    public void addGoods(Goods g) {
        goodsList.add(g);
        g.getOwner().addPoints(POINTS_PER_DEPOSITED_GOODS, levels);
    }

    // ---------- Pemesanan ----------
    public Order createOrder(Member m, Address a) {
        Order o = new Order(m, a, os("Sedang Dikonfirmasi"));
        orders.add(o);
        return o;
    }

    public OrderItem addOrderItem(Order o, Goods g, int weeks) {
        if (!o.getStatus().getName().equals("Sedang Dikonfirmasi"))
            throw new BusinessRuleException("Barang hanya bisa ditambah saat pesanan dikonfirmasi");
        // [AUDIT-4] Anggota tidak boleh menyewa barang miliknya sendiri
        if (g.getOwner() == o.getMember())
            throw new InvalidDataException("Tidak boleh menyewa barang milik sendiri");
        // [AUDIT-5] Barang yang sama tidak boleh dipesan dua kali dalam satu pesanan
        for (OrderItem x : o.getItems())
            if (x.getGoods() == g && !x.isCanceled())
                throw new InvalidDataException("Barang sudah ada dalam pesanan ini");
        OrderItem oi = new OrderItem(g, weeks, o.getMember().getLevel(), is("Sedang Dikonfirmasi"));
        o.addItem(oi);
        return oi;
    }

    /**
     * Admin mengecek ketersediaan. Barang tersedia dicadangkan; yang tidak tersedia
     * diinfokan ke anggota lewat chat. Mengembalikan daftar barang yang belum tersedia.
     */
    public List<OrderItem> confirmOrder(Order o, Admin admin) {
        // [AUDIT-5] Konfirmasi hanya boleh dilakukan sekali, saat status masih Sedang Dikonfirmasi
        if (!o.getStatus().getName().equals("Sedang Dikonfirmasi"))
            throw new BusinessRuleException("Pesanan sudah dikonfirmasi atau tidak bisa dikonfirmasi");
        List<OrderItem> unavailable = new ArrayList<>();
        for (OrderItem oi : o.getItems()) {
            if (!tryReserve(oi)) {
                unavailable.add(oi);
                sendChat(admin, o.getMember(), "Barang #" + oi.getGoods().getId() + " ("
                        + oi.getGoods().getItem().getName() + ") sedang tidak tersedia. "
                        + "Mau dibatalkan atau ditunggu?");
            }
        }
        o.setStatus(os("Menunggu Pembayaran"));
        return unavailable;
    }

    /**
     * Cadangkan barang bila tersedia. Dipakai saat konfirmasi dan saat barang kembali tersedia.
     * [AUDIT-5] synchronized: langkah cek lalu ubah harus satu kesatuan. Tanpa ini, dua thread
     * bisa sama-sama melihat tersedia dan sama-sama berhasil (race condition).
     */
    public synchronized boolean tryReserve(OrderItem oi) {
        if (!oi.getStatus().getName().equals("Sedang Dikonfirmasi")) return false;
        if (!oi.getGoods().isAvailable()) return false;
        oi.getGoods().setAvailable(false);
        oi.setStatus(is("Sedang Disiapkan"));
        return true;
    }

    /** [AUDIT-5] Hanya barang yang belum dikirim yang boleh dibatalkan. */
    public void cancelItem(Order o, OrderItem oi) {
        String st = oi.getStatus().getName();
        if (!st.equals("Sedang Dikonfirmasi") && !st.equals("Sedang Disiapkan"))
            throw new BusinessRuleException("Barang yang sudah dikirim atau disewa tidak bisa dibatalkan");
        if (st.equals("Sedang Disiapkan")) oi.getGoods().setAvailable(true); // lepas cadangan
        oi.setStatus(is("Batal"));
        refreshOrderStatus(o);
    }

    public void payOrder(Order o) {
        if (!o.getStatus().getName().equals("Menunggu Pembayaran"))
            throw new BusinessRuleException("Pesanan belum dikonfirmasi");
        o.setPaid(true);
        o.setStatus(os("Sedang Disiapkan"));
    }

    // ---------- Pengiriman & pengembalian ----------
    /** Pengiriman bertahap: hanya barang yang sudah siap yang dikirim. */
    public Shipment ship(Order o, List<OrderItem> toShip, DeliveryMethod method, LocalDate date) {
        if (!o.isPaid()) throw new BusinessRuleException("Pesanan belum dibayar");
        for (OrderItem oi : toShip)
            if (!oi.getStatus().getName().equals("Sedang Disiapkan"))
                throw new BusinessRuleException("Barang #" + oi.getGoods().getId() + " belum siap dikirim");
        Shipment s = new Shipment(o, toShip, method, date);
        for (OrderItem oi : toShip) oi.setStatus(is("Sedang Dikirim"));
        o.addDelivery(s);
        refreshOrderStatus(o);
        return s;
    }

    /** Barang sampai: tanggal sewa dicatat per barang, tanggal kembali dihitung otomatis. */
    public void confirmArrival(Shipment s, LocalDate arrival) {
        for (OrderItem oi : s.getItems()) {
            oi.setRentDate(arrival);
            oi.setStatus(is("Dalam Masa Sewa"));
        }
        refreshOrderStatus(s.getOrder());
    }

    /** Pengembalian (asumsi tepat pada tanggal kembali). Poin ditambah sesuai lama sewa. */
    public ReturnDelivery returnItems(Order o, List<OrderItem> toReturn, DeliveryMethod method, LocalDate date) {
        for (OrderItem oi : toReturn)
            if (!oi.getStatus().getName().equals("Dalam Masa Sewa"))
                throw new BusinessRuleException("Barang #" + oi.getGoods().getId() + " tidak sedang disewa");
        ReturnDelivery r = new ReturnDelivery(o, toReturn, method, date);
        for (OrderItem oi : toReturn) {
            oi.setStatus(is("Sudah Dikembalikan"));
            oi.getGoods().setAvailable(true);   // barang bisa disewa lagi
            o.getMember().addPoints(oi.getRentalWeeks() * POINTS_PER_RENTAL_WEEK, levels);
        }
        o.addDelivery(r);
        refreshOrderStatus(o);
        return r;
    }

    /** Status pemesanan mengikuti status barang-barangnya. */
    private void refreshOrderStatus(Order o) {
        List<OrderItem> active = new ArrayList<>();
        for (OrderItem oi : o.getItems()) if (!oi.isCanceled()) active.add(oi);
        if (active.isEmpty()) { o.setStatus(os("Batal")); return; }   // semua barang batal
        boolean allReturned = true, anyRent = false, anyShip = false;
        for (OrderItem oi : active) {
            String n = oi.getStatus().getName();
            if (!n.equals("Sudah Dikembalikan")) allReturned = false;
            if (n.equals("Dalam Masa Sewa")) anyRent = true;
            if (n.equals("Sedang Dikirim")) anyShip = true;
        }
        if (allReturned) o.setStatus(os("Sudah Dikembalikan"));
        else if (anyRent) o.setStatus(os("Dalam Masa Sewa"));
        else if (anyShip) o.setStatus(os("Sedang Dikirim"));
    }

    // ---------- Chat & review ----------
    /** [AUDIT-5] synchronized: ArrayList tidak aman bila banyak thread menambah pesan bersamaan. */
    public synchronized void sendChat(User from, User to, String content) {
        chats.add(new ChatMessage(from, to, content));
    }

    /** Riwayat chat: semua pesan yang dikirim atau diterima user tersebut. */
    public synchronized List<ChatMessage> chatHistory(User u) {
        List<ChatMessage> h = new ArrayList<>();
        for (ChatMessage c : chats) if (c.getSender() == u || c.getReceiver() == u) h.add(c);
        return h;
    }

    /** [AUDIT-4] Hanya anggota yang sedang/pernah menyewa barang tersebut yang boleh mereview. */
    public Review addReview(Member m, Goods g, String text, LocalDate date) {
        boolean eligible = false;
        for (Order o : orders) {
            if (o.getMember() != m) continue;
            for (OrderItem oi : o.getItems()) {
                String s = oi.getStatus().getName();
                if (oi.getGoods() == g && (s.equals("Dalam Masa Sewa") || s.equals("Sudah Dikembalikan")))
                    eligible = true;
            }
        }
        if (!eligible) throw new BusinessRuleException("Hanya penyewa barang ini yang boleh memberi review");
        Review r = new Review(m, g, text, date);
        reviews.add(r);
        return r;
    }
    public List<Review> getReviews() { return Collections.unmodifiableList(reviews); }
}