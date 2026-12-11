/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Gaudium
 */
// Pelanggaran aturan data: kode (primary key) sudah dipakai
public class BarangSudahAdaException extends RuntimeException {
    public BarangSudahAdaException(String pesan) {
        super(pesan);
    }
    public BarangSudahAdaException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
