/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package jdbc;

/**
 *
 * @author Gaudium
 */

import java.sql.*;

// Tempat kita membuat class untuk konfigurasi PostGreSQl nya
public class koneksiPostgres {
    // ambil driver postgresql
    private static final String DB_DRIVER = "org.postgresql.Driver"; 
   
    // ambil koneksi database yang mana 
    private static final String DB_CONNECTION = "jdbc:postgresql://localhost:5432/db_toko";
    
    // ambil usernya apa dan password user 
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "12345678";
    
    
    // buat method GET atau ngambil si drivernya sekalian dibuat Error Handlingnya(ExceptionHandling)
    public static Connection getDBConnection() throws SQLException {
        Connection connection = null; //variabel koneksi masih null(tidak ada isi)
        
        // pake try catch kalo driver ga ada, java bakal balikin pesan error
        // kalau ada drivernya, dia bakal balikin pesan berhasil
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException exception) {
            System.out.println("Driver tidak ditemukan " + exception);
        }
        try {
            connection = DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
            System.out.println("Koneksi Berhasil");
            return connection;
        } catch (SQLException exception) {
            System.out.println("Koneksi Gagal " + exception);
        }
        return connection;
    }
}
