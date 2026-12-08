/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.time.LocalDate;
/**
 *
 * @author Gaudium
 *
 * Admin: mengonfirmasi pemesanan dan berkomunikasi dengan anggota lewat chat. */
public class Admin extends User {
    public Admin(String fullName, String email, LocalDate birthDate,
                 String idNumber, String phone, String address) {
        super(fullName, email, birthDate, idNumber, phone, address); // data umum diurus User
    }
    @Override public String getRole() { return "Admin"; }
}