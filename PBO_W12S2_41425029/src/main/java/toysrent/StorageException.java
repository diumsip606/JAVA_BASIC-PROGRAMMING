/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *
 * Checked exception untuk kegagalan baca/tulis file. Pemanggil WAJIB menangani (try-catch atau throws). */
public class StorageException extends Exception {
    public StorageException(String message) { 
        super(message); 
    }
    public StorageException(String message, Throwable cause) { 
        super(message, cause); 
    } // simpan penyebab asli
}