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
 
 * Abstract class pengguna. Member dan Admin mewarisinya.
 * (OOP: Abstract class + Inheritance + Encapsulation: semua atribut private)
 */
public abstract class User implements Describable {
    private final String fullName;
    private final String email;
    private final LocalDate birthDate;
    private final String idNumber;   // No. KTP (data sensitif, tidak punya getter)
    private final String phone;
    private final String address;

    protected User(String fullName, String email, LocalDate birthDate,
                   String idNumber, String phone, String address) {
        this.fullName = fullName;
        this.email = email;
        this.birthDate = birthDate;
        this.idNumber = idNumber;
        this.phone = phone;
        this.address = address;
    }

    /** Method abstract: setiap subclass wajib menyebut perannya. (Polymorphism) */
    public abstract String getRole();

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }

    /**
     * [AUDIT-4] Temuan: No. KTP awalnya tercetak penuh di describe().
     * Perbaikan: disamarkan, hanya 4 digit terakhir yang tampil.
     */
    protected String maskedId() {
        if (idNumber == null || idNumber.length() <= 4) return "****";
        return "*".repeat(idNumber.length() - 4) + idNumber.substring(idNumber.length() - 4);
    }

    @Override
    public String describe() {
        return getRole() + ": " + fullName + " <" + email + "> KTP " + maskedId();
    }
}