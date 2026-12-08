/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *
 * Exception untuk pelanggaran aturan bisnis (status tidak sesuai, bukan penyewa, dst).
 *  Turunan IllegalStateException, jadi kode lama tetap kompatibel. */
public class BusinessRuleException extends IllegalStateException {
    public BusinessRuleException(String message) {
        super(message); 
    }
}
