/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *

 * Interface: kontrak untuk semua objek yang bisa menampilkan ringkasan dirinya.
 * (OOP: Interface + Polymorphism, karena banyak class berbeda mengimplementasikannya)
 */
public interface Describable {
    String describe(); // setiap class mengisi sendiri isi ringkasannya
}
