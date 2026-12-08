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
import java.sql.SQLException;

public class JavaToPostgreSQL {
    
    static Connection conn;
    static PreparedStatement stmt;
    static ResultSet resultSet;
    
    koneksiPostgres postgressConn = new koneksiPostgres();
    
    public static void main (String[] args) {
        try {
            tampil_barang();
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }
    
    // method tampilkan data yang ada dalam tabel barang
    static void tampil_barang() throws SQLException {
        try {
            conn = koneksiPostgres.getDBConnection();
            conn.setAutoCommit(false);
            
            String query = "SELECT * FROM barang";
            stmt= conn.prepareStatement(query);
            resultSet = stmt.executeQuery();
            
            int i = 0;
            System.out.println("=======================================");
            System.out.println("Daftar Barang");
            System.out.println("=======================================");
            
            while(resultSet.next()) {
                System.out.println("Kode barang: " + resultSet.getString(1));
                System.out.println("Nama barang: " + resultSet.getString(2));
                System.out.println("Kategori   : " + resultSet.getString(3));
                System.out.println("Harga beli : " + resultSet.getString(4));
                System.out.println("Harga jual : " + resultSet.getString(5));
                System.out.println("Stok       : " + resultSet.getString(6));
                System.out.println("-----------------------------------------");
                i++;
            }
            System.out.println("Jumlah Barang: " + i);
            System.out.println("=======================================");
        } catch (SQLException exception) {
            System.out.println(exception);
        } finally {
            if (null != resultSet) {
                resultSet.close();
            }
            if (null != stmt) {
                stmt.close();
            }
            if (null != conn) {
                conn.close();
            }
        }         
    }
}
