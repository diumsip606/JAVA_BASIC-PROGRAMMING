/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *
 * Alamat milik anggota: nama (unik per anggota), jalan, nomor rumah, kota, kodepos. */
public class Address {
    private final String name;
    private final String street;
    private final String houseNumber;
    private final String city;
    private final String postalCode;

    public Address(String name, String street, String houseNumber, String city, String postalCode) {
        this.name = name;
        this.street = street;
        this.houseNumber = houseNumber;
        this.city = city;
        this.postalCode = postalCode;
    }
    public String getName() { return name; }
    @Override public String toString() {
        return name + " (" + street + " No." + houseNumber + ", " + city + " " + postalCode + ")";
    }
}
