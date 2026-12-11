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

// Class konfigurasi koneksi PostgreSQL (dipakai oleh BarangDaoJdbc)
public class koneksiPostgres {
    private static final String DB_DRIVER = "org.postgresql.Driver";
    private static final String DB_CONNECTION = "jdbc:postgresql://localhost:5432/db_toko";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "12345678";

    // Sekarang melempar SQLException jika gagal, tidak lagi mengembalikan null,
    // supaya DAO bisa menerjemahkannya menjadi DataAksesException
    public static Connection getDBConnection() throws SQLException {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException exception) {
            throw new SQLException("Driver PostgreSQL tidak ditemukan", exception);
        }
        return DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
    }
}
