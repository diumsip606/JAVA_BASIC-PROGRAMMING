/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *
 * Master data status. Dipakai untuk status pemesanan DAN status barang pesanan.
 * Disimpan di sistem karena di-review manajemen dan boleh diperbarui (deskripsi bisa diubah).
 */
public class StatusMaster {
    private final String name;       // nama status, tidak berubah
    private String description;      // deskripsi, boleh diperbarui

    public StatusMaster(String name, String description) {
        this.name = name;
        this.description = description;
    }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    @Override public String toString() { return name; }
}
