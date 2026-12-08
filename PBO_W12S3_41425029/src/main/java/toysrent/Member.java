/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author Gaudium
 *
 * Anggota: menyewa/menitipkan barang, punya poin, level, dan lebih dari satu alamat. */
public class Member extends User {
    private int points;                                    // poin terkumpul
    private MembershipLevel level;                         // level saat ini
    private final List<Address> addresses = new ArrayList<>();

    public Member(String fullName, String email, LocalDate birthDate, String idNumber,
                  String phone, String address, MembershipLevel initialLevel) {
        super(fullName, email, birthDate, idNumber, phone, address);
        this.level = initialLevel;
    }

    @Override public String getRole() { return "Member"; }

    /** Alamat harus unik berdasarkan namanya (rumah, kosan, kantor, dst.). */
    public void addAddress(Address a) {
        for (Address x : addresses) {
            if (x.getName().equalsIgnoreCase(a.getName()))
                throw new IllegalArgumentException("Nama alamat sudah dipakai: " + a.getName());
        }
        addresses.add(a);
    }
    public boolean hasAddress(Address a) { return addresses.contains(a); }

    /** [AUDIT-4] List dikembalikan read-only supaya tidak bisa diubah dari luar. */
    public List<Address> getAddresses() { return Collections.unmodifiableList(addresses); }

    /**
     * Tambah poin lalu naikkan level ke level tertinggi yang minimum poinnya terpenuhi.
     * @param sortedLevels daftar level terurut naik berdasarkan minPoints
     */
    public void addPoints(int p, List<MembershipLevel> sortedLevels) {
        if (p < 0) throw new IllegalArgumentException("Poin tidak boleh negatif");
        points += p;
        for (MembershipLevel lv : sortedLevels) {
            if (points >= lv.getMinPoints()) level = lv;   // level naik bila poin cukup
        }
    }

    public int getPoints() { return points; }
    public MembershipLevel getLevel() { return level; }

    @Override
    public String describe() {   // memperluas describe() milik User (polymorphism)
        return super.describe() + " | level " + level.getName() + " | poin " + points;
    }
}
