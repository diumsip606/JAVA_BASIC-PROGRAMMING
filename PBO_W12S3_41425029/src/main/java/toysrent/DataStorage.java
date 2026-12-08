/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toysrent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Gaudium
 *
 * I/O Stream: menyimpan dan memuat data ToysRent ke file teks (UTF-8).
 *  Semua stream dibuka dengan try-with-resources agar otomatis tertutup walau terjadi error. */
public class DataStorage {
    private DataStorage() { }   // class utilitas, tidak perlu dibuat objeknya

    /** Simpan master data level (dapat diperbarui manajemen). Format per baris: nama;minimumPoin;deskripsi */
    public static void saveLevels(List<MembershipLevel> levels, Path file) throws StorageException {
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (MembershipLevel l : levels) {
                w.write(l.getName() + ";" + l.getMinPoints() + ";" + l.getDescription());
                w.newLine();
            }
        } catch (IOException e) {
            throw new StorageException("Gagal menyimpan level ke " + file, e);   // bungkus IOException
        }
    }

    /** Muat level dari file. Setiap baris divalidasi supaya data rusak ditolak dengan pesan jelas. */
    public static List<MembershipLevel> loadLevels(Path file) throws StorageException {
        List<MembershipLevel> result = new ArrayList<>();
        int lineNo = 0;                                           // nomor baris untuk pesan error
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;                     // lewati baris kosong
                String[] c = line.split(";", 3);
                if (c.length < 3)
                    throw new StorageException("Baris " + lineNo + " tidak lengkap, butuh 3 kolom");
                try {
                    int points = Integer.parseInt(c[1].trim());
                    if (points < 0)
                        throw new StorageException("Baris " + lineNo + ": minimum poin tidak boleh negatif");
                    result.add(new MembershipLevel(c[0].trim(), points, c[2].trim()));
                } catch (NumberFormatException e) {
                    throw new StorageException("Baris " + lineNo + ": minimum poin bukan angka", e);
                }
            }
        } catch (IOException e) {                                 // file tidak ada, tidak terbaca, dst.
            throw new StorageException("Gagal membaca file " + file, e);
        }
        return result;
    }
    
//    public static List<MembershipLevel> loadLevels(Path file) throws StorageException {
//        try {
//            List<MembershipLevel> result = new ArrayList<>();
//            for (String line : Files.readAllLines(file)) {
//                String[] c = line.split(";");
//                result.add(new MembershipLevel(c[0], Integer.parseInt(c[1]), c[2]));
//            }
//            return result;
//        } catch (IOException e) {
//            throw new StorageException("Gagal membaca", e);
//        }
//    }

    /** Ekspor riwayat chat (nama pengirim, isi, tanggal dan waktu) ke file teks. */
    public static void saveChatHistory(List<ChatMessage> history, Path file) throws StorageException {
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (ChatMessage c : history) {
                w.write(c.toString());
                w.newLine();
            }
        } catch (IOException e) {
            throw new StorageException("Gagal menyimpan riwayat chat ke " + file, e);
        }
    }

    /** Tulis laporan: satu baris ringkasan per pemesanan, diikuti rincian barangnya. */
    public static void saveReport(List<Order> orders, Path file) throws StorageException {
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (Order o : orders) {
                w.write(o.describe());
                w.newLine();
                for (OrderItem oi : o.getItems()) {
                    w.write("  - barang #" + oi.getGoods().getId() + " " + oi.getGoods().getItem().getName()
                            + " | " + oi.getRentalWeeks() + " pekan | " + ToysRentSystem.rp(oi.getRentPrice())
                            + " | " + oi.getStatus());
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new StorageException("Gagal menyimpan laporan ke " + file, e);
        }
    }
}
