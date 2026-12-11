/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Gaudium
 */
// Kegagalan teknis basis data (koneksi putus, SQL error, transaksi gagal, dll.)
public class DataAksesException extends RuntimeException {
    public DataAksesException(String pesan) {
        super(pesan);
    }
    public DataAksesException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}