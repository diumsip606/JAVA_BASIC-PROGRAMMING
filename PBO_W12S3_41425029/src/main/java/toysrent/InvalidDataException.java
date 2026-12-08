/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;

/**
 *
 * @author Gaudium
 *
 * Exception untuk input/data yang tidak valid. Turunan IllegalArgumentException,
 *  jadi kode lama yang menangkap IllegalArgumentException tetap bekerja. */
public class InvalidDataException extends IllegalArgumentException {
    public InvalidDataException(String message) {
        super(message); 
    }
}